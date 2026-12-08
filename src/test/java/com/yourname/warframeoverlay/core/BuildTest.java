package com.yourname.warframeoverlay.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import java.util.Map;

class BuildTest {

    @Test
    void damageModsStackAdditively() {
        Weapon w = new Weapon(100, 1.0, 0.2, 2.0, 1.0);
        List<Mod> mods = List.of(
            new Mod("Serration", Stat.DAMAGE, 1.0),
            new Mod("Hornet Strike", Stat.DAMAGE, 1.0));

        Weapon result = new Build(w, mods).applyMods();

        assertEquals(300.0, result.totalBaseDamage(), 1e-9);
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

    @Test
    void elementalBonusUsesBaseDamageThenGetsDamageMultiplier() {
        Weapon w = new Weapon(100, 1.0, 0.2, 2.0, 1.0);
        Build build = new Build(w,
            List.of(new Mod("Serration", Stat.DAMAGE, 1.0)),
            List.of(new ElementalMod("Hellfire", DamageType.HEAT, 0.5)));

        Weapon result = build.applyMods();

        assertEquals(200.0, result.damage().get(DamageType.IMPACT), 1e-9);
        assertEquals(100.0, result.damage().get(DamageType.HEAT), 1e-9);
        assertEquals(300.0, result.totalBaseDamage(), 1e-9);
    }

    @Test
    void combinedElementAppearsAsItsOwnDamageType() {
        Weapon w = new Weapon(100, 1.0, 0.2, 2.0, 1.0);
        Build build = new Build(w, List.of(), List.of(
            new ElementalMod("Hellfire", DamageType.HEAT, 0.5),
            new ElementalMod("Cryo Rounds", DamageType.COLD, 0.25)));

        Weapon result = build.applyMods();

        assertEquals(75.0, result.damage().get(DamageType.BLAST), 1e-9);
        assertEquals(175.0, result.totalBaseDamage(), 1e-9);
    }
}