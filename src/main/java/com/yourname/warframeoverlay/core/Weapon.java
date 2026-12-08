package com.yourname.warframeoverlay.core;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public record Weapon(Map<DamageType, Double> damage, double fireRate,
                     double critChance, double critMultiplier, double multishot) {

    public Weapon {
        Map<DamageType, Double> copy = new EnumMap<>(DamageType.class);
        copy.putAll(damage);
        damage = Collections.unmodifiableMap(copy);
    }

    /** Convenience for simple cases and tests: all damage is treated as impact. */
    public Weapon(double totalDamage, double fireRate,
                  double critChance, double critMultiplier, double multishot) {
        this(Map.of(DamageType.IMPACT, totalDamage), fireRate, critChance, critMultiplier, multishot);
    }

    public double totalBaseDamage() {
        return damage.values().stream().mapToDouble(Double::doubleValue).sum();
    }
}