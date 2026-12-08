package com.yourname.warframeoverlay.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DamageCalculatorTest {

    @Test
    void expectedDamagePerShotIncludesCrits() {
        Weapon w = new Weapon(100, 1.0, 0.2, 2.0, 1.0);
        assertEquals(120.0, DamageCalculator.expectedDamagePerShot(w), 1e-9);
    }

    @Test
    void dpsScalesWithFireRate() {
        Weapon w = new Weapon(100, 2.0, 0.2, 2.0, 1.0);
        assertEquals(240.0, DamageCalculator.dps(w), 1e-9);
    }
}