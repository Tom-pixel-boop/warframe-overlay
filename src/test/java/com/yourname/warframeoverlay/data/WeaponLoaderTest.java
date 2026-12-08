package com.yourname.warframeoverlay.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yourname.warframeoverlay.core.Weapon;
import java.util.Map;
import org.junit.jupiter.api.Test;

class WeaponLoaderTest {

    private static final String BRATON = """
        [{
          "name": "Braton",
          "criticalChance": 0.12,
          "criticalMultiplier": 1.6,
          "fireRate": 8.75,
          "multishot": 1,
          "damage": { "total": 24, "impact": 7.92, "puncture": 7.92,
                      "slash": 8.16, "heat": 0, "void": 0 }
        }]
        """;

    @Test
    void parsesBratonStats() throws Exception {
        Map<String, Weapon> weapons = WeaponLoader.parse(new ObjectMapper().readTree(BRATON));
        Weapon braton = weapons.get("Braton");

        assertEquals(8.75, braton.fireRate(), 1e-9);
        assertEquals(0.12, braton.critChance(), 1e-9);
        assertEquals(1.6, braton.critMultiplier(), 1e-9);
        assertEquals(24.0, braton.totalBaseDamage(), 1e-9);
        assertEquals(3, braton.damage().size()); // zero and unsupported types skipped
    }

    @Test
    void loadsTheRealPrimaryFile() throws Exception {
        Map<String, Weapon> weapons = WeaponLoader.loadFromResource("/data/Primary.json");
        assertTrue(weapons.containsKey("Braton"));
        assertTrue(weapons.size() > 50);
    }
}