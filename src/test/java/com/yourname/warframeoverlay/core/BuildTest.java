package com.yourname.warframeoverlay.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class BuildTest {

    @Test
    void damageModsStackAdditively() {
        Weapon w = new Weapon(100, 1.0, 0.2, 2.0, 1.0);
        List<Mod> mods = List.of(
            new Mod("Serration", Stat.DAMAGE, 1.0),
            new Mod("Hornet Strike", Stat.DAMAGE, 1.0));

        Weapon result = new Build(w, mods).applyMods();

        assertEquals(300.0, result.baseDamage(), 1e-9);
    }

    @Test
    void critChanceScalesFromBaseValue() {
        Weapon w = new Weapon(100, 1.0, 0.2, 2.0, 1.0);
        List<Mod> mods = List.of(new Mod("Point Strike", Stat.CRIT_CHANCE, 1.5));

        Weapon result = new Build(w, mods).applyMods();

        assertEquals(0.5, result.critChance(), 1e-9);
    }

    @Test
    void noModsLeavesWeaponUnchanged() {
        Weapon w = new Weapon(100, 1.0, 0.2, 2.0, 1.0);
        assertEquals(w, new Build(w, List.of()).applyMods());
    }
}