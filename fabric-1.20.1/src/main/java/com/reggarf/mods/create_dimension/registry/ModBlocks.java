package com.reggarf.mods.create_dimension.registry;

import com.reggarf.mods.create_dimension.CreateDimensionMod;
import com.reggarf.mods.create_dimension.block.ModPortalBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

public class ModBlocks {
    public static final Block STEAMWORKS_REALM_PORTAL = Registry.register(
            BuiltInRegistries.BLOCK,
            CreateDimensionMod.asResource("steamworks_realm_portal"),
            new ModPortalBlock()
    );

    public static void register() {
    }
}
