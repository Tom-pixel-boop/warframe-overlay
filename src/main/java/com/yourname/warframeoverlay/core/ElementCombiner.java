package com.yourname.warframeoverlay.core;

import static com.yourname.warframeoverlay.core.DamageType.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ElementCombiner {
    private ElementCombiner() {}

    private static final Map<Set<DamageType>, DamageType> COMBOS = Map.of(
        Set.of(HEAT, COLD), BLAST,
        Set.of(ELECTRICITY, TOXIN), CORROSIVE,
        Set.of(HEAT, TOXIN), GAS,
        Set.of(COLD, ELECTRICITY), MAGNETIC,
        Set.of(HEAT, ELECTRICITY), RADIATION,
        Set.of(COLD, TOXIN), VIRAL
    );

    /** Mods must be given in slot order. Returns total bonus per resulting element. */
    public static Map<DamageType, Double> combine(List<ElementalMod> mods) {
        
        // Sum bonuses per element, remembering where each element first appeared.
        Map<DamageType, Double> perElement = new LinkedHashMap<>();
        for (ElementalMod mod : mods) {
            perElement.merge(mod.element(), mod.bonus(), Double::sum);
        }

        // Pair elements up two at a time, in order of first appearance.
        List<DamageType> order = new ArrayList<>(perElement.keySet());
        Map<DamageType, Double> result = new LinkedHashMap<>();
        for (int i = 0; i < order.size(); i += 2) {
            DamageType a = order.get(i);
            if (i + 1 < order.size()) {
                DamageType b = order.get(i + 1);
                result.put(COMBOS.get(Set.of(a, b)), perElement.get(a) + perElement.get(b));
            } else {
                result.put(a, perElement.get(a));
            }
        }
        return result;
    }
}