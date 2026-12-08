package com.yourname.warframeoverlay.core;

public final class DamageCalculator {
    private DamageCalculator() {}

    public static double expectedDamagePerShot(Weapon w) {
        double critFactor = 1 + w.critChance() * (w.critMultiplier() - 1);
        return w.totalBaseDamage() * w.multishot() * critFactor;
    }

    public static double dps(Weapon w) {
        return expectedDamagePerShot(w) * w.fireRate();
    }
}