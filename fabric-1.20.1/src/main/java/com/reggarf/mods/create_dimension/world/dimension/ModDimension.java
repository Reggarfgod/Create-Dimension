package com.reggarf.mods.create_dimension.world.dimension;

import com.reggarf.mods.create_dimension.CreateDimensionMod;
import com.reggarf.mods.create_dimension.mixins.DimensionSpecialEffectsAccessor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.phys.Vec3;

public class ModDimension {
    public static final ResourceKey<LevelStem> STEAMWORKS_REALM_KEY =
            ResourceKey.create(Registries.LEVEL_STEM, CreateDimensionMod.asResource("steamworks_realm"));

    public static final ResourceKey<Level> STEAMWORKS_REALM_LEVEL_KEY =
            ResourceKey.create(Registries.DIMENSION, CreateDimensionMod.asResource("steamworks_realm"));

    public static final ResourceKey<DimensionType> STEAMWORKS_REALM_DIM_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, CreateDimensionMod.asResource("steamworks_realm"));

    @Environment(EnvType.CLIENT)
    public static void registerSpecialEffects() {
        DimensionSpecialEffects customEffect = new DimensionSpecialEffects(300f, true, DimensionSpecialEffects.SkyType.NORMAL, false, false) {
            @Override
            public Vec3 getBrightnessDependentFogColor(Vec3 color, float sunHeight) {
                return color.multiply(sunHeight * 0.94 + 0.06, sunHeight * 0.94 + 0.06, sunHeight * 0.91 + 0.09);
            }

            @Override
            public boolean isFoggyAt(int x, int y) {
                return false;
            }
        };
        DimensionSpecialEffectsAccessor.create_dimension$getEffects()
                .put(CreateDimensionMod.asResource("steamworks_realm"), customEffect);
    }
}
