package com.yourname.warframeoverlay;

import java.util.List;
import java.util.Map;

import com.yourname.warframeoverlay.core.Build;
import com.yourname.warframeoverlay.core.DamageCalculator;
import com.yourname.warframeoverlay.core.Weapon;
import com.yourname.warframeoverlay.data.ModLoader;
import com.yourname.warframeoverlay.data.ModLoader.ModData;
import com.yourname.warframeoverlay.data.WeaponLoader;

public class Demo {
    public static void main(String[] args) throws Exception {
        Map<String, Weapon> weapons = WeaponLoader.loadFromResource("/data/Primary.json");
        List<ModData> mods = ModLoader.loadFromResource("/data/Mods.json");

        Weapon braton = weapons.get("Braton");
        ModData serration = need(mods, "Serration");
        ModData hellfire = need(mods, "Hellfire");
        ModData cryo = need(mods, "Cryo Rounds");

        // Check that the right mods were picked up
        System.out.println(serration.statMods());
        System.out.println(hellfire.elementalMods());
        System.out.println(cryo.elementalMods());

        Build build = new Build(braton, serration.statMods(),
            List.of(hellfire.elementalMods().get(0), cryo.elementalMods().get(0)));

        Weapon modded = build.applyMods();
        System.out.println(modded.damage());
        System.out.printf("Per shot: %.1f   DPS: %.1f%n",
            DamageCalculator.expectedDamagePerShot(modded),
            DamageCalculator.dps(modded));
    }

    private static ModData need(List<ModData> mods, String name) {
        return ModLoader.find(mods, name).orElseThrow(
            () -> new IllegalStateException("Mod not found or not understood: " + name));
    }
}