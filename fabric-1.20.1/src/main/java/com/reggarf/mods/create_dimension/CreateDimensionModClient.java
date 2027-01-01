package com.reggarf.mods.create_dimension;

import com.reggarf.mods.create_dimension.ponder.ModPonderPlugin;
import com.reggarf.mods.create_dimension.registry.ModBlocks;
import com.reggarf.mods.create_dimension.world.dimension.ModDimension;
import net.createmod.ponder.foundation.PonderIndex;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;

public class CreateDimensionModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        PonderIndex.addPlugin(new ModPonderPlugin());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.STEAMWORKS_REALM_PORTAL, RenderType.translucent());
        ModDimension.registerSpecialEffects();
    }
}
