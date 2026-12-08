package com.yourname.warframeoverlay.core;

public record ElementalMod(String name, DamageType element, double bonus) {
    public ElementalMod {
        if (!element.isPrimaryElement()) {
            throw new IllegalArgumentException("Mods grant primary elements only: " + element);
        }
    }
}