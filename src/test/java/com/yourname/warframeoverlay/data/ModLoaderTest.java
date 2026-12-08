package com.yourname.warframeoverlay.data;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yourname.warframeoverlay.core.Mod;
import com.yourname.warframeoverlay.core.Stat;
import com.yourname.warframeoverlay.data.ModLoader.ModData;

class ModLoaderTest {

    // Trimmed from the real Mods.json entry you pasted (the starter mod).
    private static final String STARTER_SERRATION = """
        [{
          "uniqueName": "/Lotus/Upgrades/Mods/Rifle/Beginner/WeaponDamageAmountModBeginner",
          "name": "Serration", "compatName": "Rifle", "type": "Primary Mod",
          "levelStats": [
            { "stats": ["+10% Damage"] }, { "stats": ["+20% Damage"] },
            { "stats": ["+30% Damage"] }, { "stats": ["+40% Damage"] }
          ]
        }]
        """;

    @Test
    void usesTheMaxRankLine() throws Exception {
        List<ModData> mods = ModLoader.parse(new ObjectMapper().readTree(STARTER_SERRATION));
        Mod mod = mods.get(0).statMods().get(0);

        assertEquals(Stat.DAMAGE, mod.stat());
        assertEquals(0.4, mod.bonus(), 1e-9);
    }

    @Test
    void parsesSignsAndElementLines() {
        assertEquals(0.9, ModLoader.parseLine("+90% Heat").orElseThrow().bonus(), 1e-9);
        assertEquals(-0.15, ModLoader.parseLine("-15% Fire Rate").orElseThrow().bonus(), 1e-9);
        assertTrue(ModLoader.parseLine("no percentage here").isEmpty());
    }

    @Test
    void findSkipsStarterVersions() throws Exception {
        List<ModData> mods = ModLoader.parse(new ObjectMapper().readTree(STARTER_SERRATION));
        assertTrue(ModLoader.find(mods, "Serration").isEmpty());
    }

    @Test
    void loadsTheRealModsFile() throws Exception {
        List<ModData> mods = ModLoader.loadFromResource("/data/Mods.json");
        assertTrue(mods.size() > 100);
        assertTrue(mods.stream().flatMap(m -> m.statMods().stream())
            .anyMatch(m -> m.stat() == Stat.DAMAGE && m.bonus() >= 1.0));
    }

    @Test
    void ignoresMarkupTagsAroundElementNames() {
        var parsed = ModLoader.parseLine("+90% <DT_FIRE_COLOR>Heat").orElseThrow();
        assertEquals("heat", parsed.label());
        assertEquals(0.9, parsed.bonus(), 1e-9);
    }
}