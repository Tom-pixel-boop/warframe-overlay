package com.yourname.warframeoverlay.core;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public record Build(Weapon weapon, List<Mod> mods) {

    public Build {
        mods = List.copyOf(mods); // defensive copy, so the list can't change later
    }

    public Weapon applyMods() {
        Map<Stat, Double> totals = new EnumMap<>(Stat.class);
        for (Mod mod : mods) {
            totals.merge(mod.stat(), mod.bonus(), Double::sum);
        }

        return new Weapon(
            scale(weapon.baseDamage(), totals, Stat.DAMAGE),
            scale(weapon.fireRate(), totals, Stat.FIRE_RATE),
            scale(weapon.critChance(), totals, Stat.CRIT_CHANCE),
            scale(weapon.critMultiplier(), totals, Stat.CRIT_MULTIPLIER),
            scale(weapon.multishot(), totals, Stat.MULTISHOT)
        );
    }

    private static double scale(double base, Map<Stat, Double> totals, Stat stat) {
        return base * (1 + totals.getOrDefault(stat, 0.0));
    }
}