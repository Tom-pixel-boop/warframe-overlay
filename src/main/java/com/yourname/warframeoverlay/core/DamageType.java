package com.yourname.warframeoverlay.core;

public enum DamageType {
    IMPACT, PUNCTURE, SLASH,
    HEAT, COLD, ELECTRICITY, TOXIN,
    BLAST, CORROSIVE, GAS, MAGNETIC, RADIATION, VIRAL;

    public boolean isPrimaryElement() {
        return this == HEAT || this == COLD || this == ELECTRICITY || this == TOXIN;
    }
}