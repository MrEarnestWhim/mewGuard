package com.mew.mewguard;

import net.neoforged.neoforge.common.ModConfigSpec;

public class MewGuardConfig {
    public static final ModConfigSpec SPEC;
    
    public static final ModConfigSpec.IntValue MAX_REGIONS_PER_PLAYER;
    public static final ModConfigSpec.IntValue MAX_REGION_VOLUME;
    public static final ModConfigSpec.ConfigValue<String> DEFAULT_LANGUAGE;
    
    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        
        builder.comment("MewGuard Configuration").push("general");
        
        MAX_REGIONS_PER_PLAYER = builder
            .comment("Maximum number of regions a player can own (OPs ignore this)")
            .defineInRange("maxRegionsPerPlayer", 5, 1, 100);
            
        MAX_REGION_VOLUME = builder
            .comment("Maximum volume (in blocks) of a single region (OPs ignore this)")
            .defineInRange("maxRegionVolume", 1000000, 1000, 100000000);
            
        DEFAULT_LANGUAGE = builder
            .comment("Default language for messages: 'en' or 'ru'")
            .define("defaultLanguage", "en");
        
        builder.pop();
        SPEC = builder.build();
    }
}
