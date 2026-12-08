package com.yourname.warframeoverlay.core;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public record Build(Weapon weapon, List<Mod> mods, List<ElementalMod> elementalMods) {

    public Build {
        mods = List.copyOf(mods);
        elementalMods = List.copyOf(elementalMods);
    }

    public Build(Weapon weapon, List<Mod> mods) {
        this(weapon, mods, List.of());
    }

    public Weapon applyMods() {
        Map<Stat, Double> totals = new EnumMap<>(Stat.class);
        for (Mod mod : mods) {
            totals.merge(mod.stat(), mod.bonus(), Double::sum);
        }

        double baseTotal = weapon.totalBaseDamage();
        double damageMultiplier = 1 + totals.getOrDefault(Stat.DAMAGE, 0.0);

        Map<DamageType, Double> damage = new EnumMap<>(DamageType.class);
        damage.putAll(weapon.damage());
        ElementCombiner.combine(elementalMods)
            .forEach((type, bonus) -> damage.merge(type, baseTotal * bonus, Double::sum));
        damage.replaceAll((type, value) -> value * damageMultiplier);

        return new Weapon(
            damage,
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