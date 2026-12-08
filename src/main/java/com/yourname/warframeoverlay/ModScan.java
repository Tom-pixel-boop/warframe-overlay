package com.yourname.warframeoverlay;

import java.io.InputStream;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yourname.warframeoverlay.data.ModLoader;

public class ModScan {
    public static void main(String[] args) throws Exception {
        JsonNode root;
        try (InputStream in = ModScan.class.getResourceAsStream("/data/Mods.json")) {
            root = new ObjectMapper().readTree(in);
        }
        System.out.println("Mods parsed: " + ModLoader.parse(root).size());
        System.out.println("Most common unrecognized wordings:");
        ModLoader.unrecognizedLabels(root).entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(40)
            .forEach(e -> System.out.println("  " + e.getValue() + " x  " + e.getKey()));
    }
}