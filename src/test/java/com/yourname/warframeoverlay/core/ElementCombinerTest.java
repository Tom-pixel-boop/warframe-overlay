package com.yourname.warframeoverlay.core;

import static com.yourname.warframeoverlay.core.DamageType.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ElementCombinerTest {

    private static ElementalMod mod(DamageType e, double bonus) {
        return new ElementalMod(e.name(), e, bonus);
    }

    @Test
    void heatAndColdMakeBlast() {
        var result = ElementCombiner.combine(List.of(mod(HEAT, 0.5), mod(COLD, 0.25)));
        assertEquals(Map.of(BLAST, 0.75), result);
    }

    @Test
    void thirdElementStaysPrimary() {
        var result = ElementCombiner.combine(
            List.of(mod(HEAT, 0.5), mod(COLD, 0.25), mod(TOXIN, 0.5)));
        assertEquals(Map.of(BLAST, 0.75, TOXIN, 0.5), result);
    }

    @Test
    void modOrderChangesTheCombination() {
        var result = ElementCombiner.combine(
            List.of(mod(HEAT, 0.5), mod(TOXIN, 0.5), mod(COLD, 0.25)));
        assertEquals(Map.of(GAS, 1.0, COLD, 0.25), result);
    }

    @Test
    void repeatedElementUsesItsFirstPosition() {
        var result = ElementCombiner.combine(
            List.of(mod(HEAT, 0.5), mod(COLD, 0.25), mod(HEAT, 0.25)));
        assertEquals(Map.of(BLAST, 1.0), result);
    }

    @Test
    void fourElementsMakeTwoCombos() {
        var result = ElementCombiner.combine(List.of(
            mod(HEAT, 0.5), mod(COLD, 0.5), mod(ELECTRICITY, 0.25), mod(TOXIN, 0.25)));
        assertEquals(Map.of(BLAST, 1.0, CORROSIVE, 0.5), result);
    }
}