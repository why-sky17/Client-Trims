package com.corne.trims;
import java.util.*;
public final class Catalog {
    public static final String[] patterns = "sentry dune coast wild ward eye vex tide snout rib spire wayfinder shaper silence raiser host flow bolt".split(" ");
    public static final String[] metals = "iron_ingot copper_ingot gold_ingot diamond netherite_ingot redstone emerald lapis_lazuli amethyst_shard quartz resin_brick".split(" ");
    public static final int[] colors = {0xd4d8df,0xe68b63,0xffd640,0x52f5e1,0x856e80,0xfa4143,0x36eb87,0x4888fd,0xc296ff,0xfff5df,0xff8927};
    public static final Set<String> supported = new HashSet<>(List.of("elytra","mace"));
    static {
        for(String tier : "wooden stone copper iron golden diamond netherite".split(" "))
            for(String tool : "sword axe pickaxe shovel hoe spear".split(" ")) supported.add(tier+"_"+tool);
    }
}
