package com.yourname.warframeoverlay.data;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yourname.warframeoverlay.core.DamageType;
import static com.yourname.warframeoverlay.core.DamageType.COLD;
import static com.yourname.warframeoverlay.core.DamageType.ELECTRICITY;
import static com.yourname.warframeoverlay.core.DamageType.HEAT;
import static com.yourname.warframeoverlay.core.DamageType.TOXIN;
import com.yourname.warframeoverlay.core.ElementalMod;
import com.yourname.warframeoverlay.core.Mod;
import com.yourname.warframeoverlay.core.Stat;

public final class ModLoader {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Pattern LINE = Pattern.compile("^([+-])?\\s*(\\d+(?:\\.\\d+)?)%\\s+(.+)$");

    private static final Map<String, Stat> STAT_LABELS = Map.of(
        "damage", Stat.DAMAGE,
        "critical chance", Stat.CRIT_CHANCE,
        "critical damage", Stat.CRIT_MULTIPLIER,
        "multishot", Stat.MULTISHOT,
        "fire rate", Stat.FIRE_RATE,
        "attack speed", Stat.FIRE_RATE);

    private static final Map<String, DamageType> ELEMENT_LABELS = Map.of(
        "heat", HEAT, "cold", COLD, "electricity", ELECTRICITY, "toxin", TOXIN);

    private ModLoader() {}

    public record ModData(String name, String uniqueName, String compatName, String type,
                          List<Mod> statMods, List<ElementalMod> elementalMods) {}

    record ParsedLine(String label, double bonus) {}

    public static List<ModData> loadFromResource(String resourcePath) throws IOException {
        try (InputStream in = ModLoader.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IOException("Resource not found: " + resourcePath);
            }
            return parse(MAPPER.readTree(in));
        }
    }

    /** Reads each mod's max-rank lines; keeps only lines we understand. */
    public static List<ModData> parse(JsonNode root) {
        List<ModData> result = new ArrayList<>();
        for (JsonNode node : root) {
            JsonNode lines = maxRankLines(node);
            if (!node.hasNonNull("name") || lines == null) {
                continue;
            }
            String name = node.get("name").asText();
            List<Mod> statMods = new ArrayList<>();
            List<ElementalMod> elementalMods = new ArrayList<>();

            for (JsonNode line : lines) {
                Optional<ParsedLine> parsed = parseLine(line.asText());
                if (parsed.isEmpty()) {
                    continue;
                }
                String label = parsed.get().label();
                double bonus = parsed.get().bonus();
                Stat stat = STAT_LABELS.get(label);
                DamageType element = ELEMENT_LABELS.get(stripDamageSuffix(label));
                if (stat != null) {
                    statMods.add(new Mod(name, stat, bonus));
                } else if (element != null) {
                    elementalMods.add(new ElementalMod(name, element, bonus));
                }
            }

            if (!statMods.isEmpty() || !elementalMods.isEmpty()) {
                result.add(new ModData(name, node.path("uniqueName").asText(),
                    node.path("compatName").asText(""), node.path("type").asText(""),
                    statMods, elementalMods));
            }
        }
        return result;
    }

    /** Stat wordings in the data that we don't map yet, with how often they appear. */
    public static Map<String, Integer> unrecognizedLabels(JsonNode root) {
        Map<String, Integer> counts = new TreeMap<>();
        for (JsonNode node : root) {
            JsonNode lines = maxRankLines(node);
            if (lines == null) {
                continue;
            }
            for (JsonNode line : lines) {
                parseLine(line.asText())
                    .map(ParsedLine::label)
                    .filter(label -> !isRecognized(label))
                    .ifPresent(label -> counts.merge(label, 1, Integer::sum));
            }
        }
        return counts;
    }

    /** Finds a mod by name, ignoring the "Flawed"/starter versions in the data. */
    public static Optional<ModData> find(List<ModData> mods, String name) {
        return mods.stream()
            .filter(m -> m.name().equalsIgnoreCase(name))
            .filter(m -> !m.uniqueName().contains("/Beginner/"))
            .findFirst();
    }

    static Optional<ParsedLine> parseLine(String text) {
        String clean = text.replaceAll("<[^>]*>", "").trim();
        Matcher m = LINE.matcher(clean);
        if (!m.matches()) {
            return Optional.empty();
        }
        double value = Double.parseDouble(m.group(2)) / 100.0;
        if ("-".equals(m.group(1))) {
            value = -value;
        }
        return Optional.of(new ParsedLine(m.group(3).trim().toLowerCase(Locale.ROOT), value));
    }

    private static JsonNode maxRankLines(JsonNode node) {
        JsonNode levels = node.path("levelStats");
        if (!levels.isArray() || levels.isEmpty()) {
            return null;
        }
        JsonNode stats = levels.get(levels.size() - 1).path("stats");
        return stats.isArray() ? stats : null;
    }

    private static boolean isRecognized(String label) {
        return STAT_LABELS.containsKey(label) || ELEMENT_LABELS.containsKey(stripDamageSuffix(label));
    }

    private static String stripDamageSuffix(String label) {
        return label.endsWith(" damage") ? label.substring(0, label.length() - 7) : label;
    }
}