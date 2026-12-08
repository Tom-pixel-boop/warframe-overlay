package com.yourname.warframeoverlay.data;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yourname.warframeoverlay.core.DamageType;
import com.yourname.warframeoverlay.core.Weapon;

import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public final class WeaponLoader {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private WeaponLoader() {}

    /** Loads a warframe-items JSON array from the classpath, keyed by weapon name. */
    public static Map<String, Weapon> loadFromResource(String resourcePath) throws IOException {
        try (InputStream in = WeaponLoader.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IOException("Resource not found: " + resourcePath);
            }
            return parse(MAPPER.readTree(in));
        }
    }

    static Map<String, Weapon> parse(JsonNode root) {
        Map<String, Weapon> weapons = new TreeMap<>();
        for (JsonNode node : root) {
            if (!node.hasNonNull("name") || !node.path("damage").isObject()) {
                continue;
            }
            Weapon weapon = toWeapon(node);
            if (weapon.totalBaseDamage() > 0) {
                weapons.putIfAbsent(node.get("name").asText(), weapon);
            }
        }
        return weapons;
    }

    private static Weapon toWeapon(JsonNode node) {
        Map<DamageType, Double> damage = new EnumMap<>(DamageType.class);
        for (Map.Entry<String, JsonNode> entry : node.get("damage").properties()) {
            double value = entry.getValue().asDouble();
            if (value > 0) {
                toDamageType(entry.getKey()).ifPresent(type -> damage.put(type, value));
            }
        }
        return new Weapon(
            damage,
            node.path("fireRate").asDouble(1.0),
            node.path("criticalChance").asDouble(0.0),
            node.path("criticalMultiplier").asDouble(1.0),
            node.path("multishot").asDouble(1.0)
        );
    }

    private static Optional<DamageType> toDamageType(String key) {
        try {
            return Optional.of(DamageType.valueOf(key.toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException e) {
            return Optional.empty(); // "total", "void", "tau", etc.
        }
    }
}