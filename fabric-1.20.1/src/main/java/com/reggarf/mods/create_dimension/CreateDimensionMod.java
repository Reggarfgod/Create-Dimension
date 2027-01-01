package com.reggarf.mods.create_dimension;

import com.reggarf.mods.create_dimension.api.WelcomePlugin;
import com.reggarf.mods.create_dimension.config.ModConfig;
import com.reggarf.mods.create_dimension.registry.ModBlocks;
import com.reggarf.mods.create_dimension.registry.ModItems;
import com.reggarf.mods.create_dimension.registry.ModTabs;
import com.reggarf.mods.create_dimension.world.feature.ModFeatures;
import com.reggarf.mods.create_dimension.world.teleporter.ModTeleporter;
import com.simibubi.create.foundation.data.CreateRegistrate;
import fuzs.forgeconfigapiport.api.config.v2.ForgeConfigRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.CreativeModeTab;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

public class CreateDimensionMod implements ModInitializer {
    public static final Logger LOGGER = LogManager.getLogger(CreateDimensionMod.class);
    public static final String MODID = "create_dimension";
    public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MODID)
            .setCreativeTab((ResourceKey<CreativeModeTab>) null);

    private static final Collection<AbstractMap.SimpleEntry<Runnable, Integer>> workQueue = new ConcurrentLinkedQueue<>();

    @Override
    public void onInitialize() {
        ForgeConfigRegistry.INSTANCE.register(
                MODID,
                net.minecraftforge.fml.config.ModConfig.Type.COMMON,
                ModConfig.SPEC,
                "create_dimension/common.toml"
        );

        ModBlocks.register();
        ModFeatures.register();
        ModItems.register();
        REGISTRATE.register();
        ModTabs.register();
        ModTeleporter.registerPoi();
        WelcomePlugin.register();

        ServerTickEvents.END_SERVER_TICK.register(CreateDimensionMod::tick);
    }

    public static ResourceLocation asResource(String path) {
        return new ResourceLocation(MODID, path);
    }

    public static void queueServerWork(int tick, Runnable action) {
        workQueue.add(new AbstractMap.SimpleEntry<>(action, tick));
    }

    private static void tick(MinecraftServer server) {
        if (workQueue.isEmpty()) return;
        List<AbstractMap.SimpleEntry<Runnable, Integer>> actions = new ArrayList<>();
        workQueue.forEach(work -> {
            work.setValue(work.getValue() - 1);
            if (work.getValue() == 0)
                actions.add(work);
        });
        actions.forEach(e -> e.getKey().run());
        workQueue.removeAll(actions);
    }
}
