package com.reggarf.mods.create_dimension.registry;

import com.reggarf.mods.create_dimension.CreateDimensionMod;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class ModTabs {
    public static final CreativeModeTab CREATE_DIMENSION_TAB = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            CreateDimensionMod.asResource("create_dimension_tab"),
            FabricItemGroup.builder()
                    .title(Component.translatable("item_group.create_dimension.create_dimension_tab"))
                    .icon(() -> new ItemStack(ModItems.STEAMWORKS_REALM.get()))
                    .displayItems((parameters, output) -> output.accept(ModItems.STEAMWORKS_REALM.get()))
                    .build()
    );

    public static void register() {
    }
}
