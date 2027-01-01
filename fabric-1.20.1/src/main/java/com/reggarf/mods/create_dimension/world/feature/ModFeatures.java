package com.reggarf.mods.create_dimension.world.feature;

import com.reggarf.mods.create_dimension.CreateDimensionMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class ModFeatures {
    public static final Feature<NoneFeatureConfiguration> LAYERED_ORES = Registry.register(
            BuiltInRegistries.FEATURE,
            CreateDimensionMod.asResource("layered_ores"),
            new LayeredOreFeature(NoneFeatureConfiguration.CODEC)
    );

    public static void register() {
    }
}
