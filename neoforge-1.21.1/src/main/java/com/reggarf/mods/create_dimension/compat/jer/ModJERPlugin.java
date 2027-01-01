package com.reggarf.mods.create_dimension.compat.jer;

import com.reggarf.mods.create_dimension.CreateDimensionMod;
import com.reggarf.mods.create_dimension.config.ModConfig;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import jeresources.api.IJERAPI;
import jeresources.api.IJERPlugin;
import jeresources.api.IWorldGenRegistry;
import jeresources.api.JERPlugin;
import jeresources.api.conditionals.Conditional;
import jeresources.api.distributions.DistributionSquare;
import jeresources.api.drop.LootDrop;
import jeresources.api.restrictions.DimensionRestriction;
import jeresources.api.restrictions.Restriction;
import jeresources.entry.WorldGenEntry;
import jeresources.registry.WorldGenRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.*;

@JERPlugin
public class ModJERPlugin implements IJERPlugin {

    public static final ResourceKey<Level> STEAMWORKS_REALM = ResourceKey.create(
            Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath("create_dimension", "steamworks_realm")
    );
    public static final String STEAMWORKS_DIMENSION_NAME = STEAMWORKS_REALM.location().toString();

    // Tags matching LayeredOreFeature
    private static final TagKey<Block> C_ORES_STONE = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores_in_ground/stone"));
    private static final TagKey<Block> C_ORES_DEEPSLATE = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores_in_ground/deepslate"));
    private static final TagKey<Block> C_ORES_NETHERRACK = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores_in_ground/netherrack"));
    private static final TagKey<Block> C_ORES_END_STONE = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores_in_ground/end_stone"));

    private static final TagKey<Block> NEOFORGE_ORES_STONE = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("neoforge", "ores_in_ground/stone"));
    private static final TagKey<Block> NEOFORGE_ORES_DEEPSLATE = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("neoforge", "ores_in_ground/deepslate"));
    private static final TagKey<Block> NEOFORGE_ORES_NETHERRACK = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("neoforge", "ores_in_ground/netherrack"));
    private static final TagKey<Block> NEOFORGE_ORES_END_STONE = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("neoforge", "ores_in_ground/end_stone"));

    private static final TagKey<Block> FORGE_ORES_STONE = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("forge", "ores_in_ground/stone"));
    private static final TagKey<Block> FORGE_ORES_DEEPSLATE = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("forge", "ores_in_ground/deepslate"));
    private static final TagKey<Block> FORGE_ORES_NETHERRACK = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("forge", "ores_in_ground/netherrack"));
    private static final TagKey<Block> FORGE_ORES_END_STONE = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("forge", "ores_in_ground/end_stone"));

    private static final TagKey<Block> C_ORES_ALL = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores"));
    private static final TagKey<Block> NEOFORGE_ORES_ALL = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("neoforge", "ores"));
    private static final TagKey<Block> FORGE_ORES_ALL = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("forge", "ores"));
    private static final Set<String> DEFAULT_BLACKLISTED_ORES = Set.of("justdirethings");

    @Override
    public void receive(IJERAPI jerApi) {
        registerOres(jerApi.getWorldGenRegistry());
    }

    public static boolean hasRegisteredEntries() {
        List<WorldGenEntry> existing = WorldGenRegistry.getInstance().getWorldGen();
        if (existing == null || existing.isEmpty()) return false;
        for (WorldGenEntry entry : existing) {
            if (entry != null && entry.getRestriction() != null
                    && STEAMWORKS_DIMENSION_NAME.equals(entry.getRestriction().getDimensionRestriction())) {
                return true;
            }
        }
        return false;
    }

    public static synchronized void registerOres(IWorldGenRegistry iRegistry) {
        if (hasRegisteredEntries()) return;

        List<WorldGenEntry> entries = buildEntries();
        for (WorldGenEntry entry : entries) {
            WorldGenRegistry.getInstance().registerEntry(entry);
        }
        CreateDimensionMod.LOGGER.info("Registered {} Steamworks Realm ore distributions to JER", entries.size());
    }

    public static List<WorldGenEntry> buildEntries() {
        List<WorldGenEntry> entries = new ArrayList<>();
        boolean configLoaded = ModConfig.SPEC.isLoaded();

        float globalOreMultiplier = configLoaded ? ModConfig.COMMON.GLOBAL_ORE_MULTIPLIER.get().floatValue() : 0.8f;
        float globalVeinSizeMultiplier = configLoaded ? ModConfig.COMMON.GLOBAL_VEIN_SIZE_MULTIPLIER.get().floatValue() : 0.9f;
        float chunkSpawnChance = configLoaded ? ModConfig.COMMON.CHUNK_SPAWN_CHANCE.get().floatValue() : 0.75f;
        if (chunkSpawnChance <= 0.0f || globalOreMultiplier <= 0.0f || globalVeinSizeMultiplier <= 0.0f) {
            return entries;
        }

        Restriction dimRestriction = new Restriction(new DimensionRestriction(STEAMWORKS_REALM));

        int endMin = Math.max(-64, configLoaded ? ModConfig.COMMON.END_MIN_Y.get() : -63);
        int endMax = Math.min(255, configLoaded ? ModConfig.COMMON.END_MAX_Y.get() : 0);
        int netherMin = Math.max(-64, configLoaded ? ModConfig.COMMON.NETHER_MIN_Y.get() : 1);
        int netherMax = Math.min(255, configLoaded ? ModConfig.COMMON.NETHER_MAX_Y.get() : 64);
        int deepslateMin = Math.max(-64, configLoaded ? ModConfig.COMMON.DEEPSLATE_MIN_Y.get() : 65);
        int deepslateMax = Math.min(255, configLoaded ? ModConfig.COMMON.DEEPSLATE_MAX_Y.get() : 128);
        int stoneMin = Math.max(-64, configLoaded ? ModConfig.COMMON.STONE_MIN_Y.get() : 129);
        int stoneMax = Math.min(255, configLoaded ? ModConfig.COMMON.STONE_MAX_Y.get() : 287);

        boolean includeUntagged = configLoaded && ModConfig.COMMON.INCLUDE_UNTAGGED_ORES.get();
        Set<String> blacklist = loadBlacklist(configLoaded);
        Set<Block> groundTagged = new HashSet<>();

        List<OreInfo> endOres = collectGroundLayerOres(List.of(C_ORES_END_STONE, NEOFORGE_ORES_END_STONE, FORGE_ORES_END_STONE), groundTagged, blacklist);
        List<OreInfo> netherOres = collectGroundLayerOres(List.of(C_ORES_NETHERRACK, NEOFORGE_ORES_NETHERRACK, FORGE_ORES_NETHERRACK), groundTagged, blacklist);
        List<OreInfo> deepslateOres = collectGroundLayerOres(List.of(C_ORES_DEEPSLATE, NEOFORGE_ORES_DEEPSLATE, FORGE_ORES_DEEPSLATE), groundTagged, blacklist);
        List<OreInfo> stoneOres = collectGroundLayerOres(List.of(C_ORES_STONE, NEOFORGE_ORES_STONE, FORGE_ORES_STONE), groundTagged, blacklist);

        if (includeUntagged) {
            appendUntaggedOres(endOres, groundTagged, blacklist, "end");
            appendUntaggedOres(netherOres, groundTagged, blacklist, "nether");
            appendUntaggedOres(deepslateOres, groundTagged, blacklist, "deepslate");
            appendUntaggedOres(stoneOres, groundTagged, blacklist, "stone");
        }

        addNetherFallbacks(netherOres, groundTagged);
        addDeepslateFallbacks(deepslateOres, groundTagged);
        addStoneFallbacks(stoneOres, groundTagged, blacklist);

        addLayerEntries(entries, dimRestriction, endOres, endMin, endMax, globalVeinSizeMultiplier, globalOreMultiplier);
        addLayerEntries(entries, dimRestriction, netherOres, netherMin, netherMax, globalVeinSizeMultiplier, globalOreMultiplier);
        addLayerEntries(entries, dimRestriction, deepslateOres, deepslateMin, deepslateMax, globalVeinSizeMultiplier, globalOreMultiplier);
        addLayerEntries(entries, dimRestriction, stoneOres, stoneMin, stoneMax, globalVeinSizeMultiplier, globalOreMultiplier);

        CreateDimensionMod.LOGGER.info("Built {} Steamworks Realm ore distributions for JEI/JER", entries.size());
        return entries;
    }

    private static void addLayerEntries(
            List<WorldGenEntry> out,
            Restriction restriction,
            List<OreInfo> ores,
            int minY,
            int maxY,
            float veinSizeMultiplier,
            float oreMultiplier
    ) {
        if (maxY < minY) return;
        for (OreInfo ore : ores) {
            WorldGenEntry entry = createEntry(restriction, ore, minY, maxY, veinSizeMultiplier, oreMultiplier);
            if (entry != null) {
                out.add(entry);
            }
        }
    }

    private static WorldGenEntry createEntry(
            Restriction restriction,
            OreInfo ore,
            int minY,
            int maxY,
            float veinSizeMultiplier,
            float oreMultiplier
    ) {
        if (ore.block == null) return null;
        ItemStack oreStack = new ItemStack(ore.block);
        if (oreStack.isEmpty()) return null;

        int finalVeinSize = Math.max(1, Math.round(ore.veinSize * veinSizeMultiplier));
        int finalVeinsPerChunk = Math.max(1, Math.round(ore.veinsPerChunk * oreMultiplier));
        LootDrop drop = ore.drop != null ? ore.drop : getDefaultDrop(ore.block);
        DistributionSquare dist = new DistributionSquare(finalVeinSize, finalVeinsPerChunk, minY, maxY);

        return new WorldGenEntry(oreStack, dist, restriction, false, new LootDrop[]{drop});
    }

    private static Set<String> loadBlacklist(boolean configLoaded) {
        if (!configLoaded) return DEFAULT_BLACKLISTED_ORES;
        Set<String> result = new HashSet<>();
        for (String entry : ModConfig.COMMON.BLACKLISTED_ORES.get()) {
            if (entry != null && !entry.isBlank()) {
                result.add(entry.trim().toLowerCase(Locale.ROOT));
            }
        }
        return result;
    }

    private static boolean isBlacklisted(Block block, Set<String> blacklist) {
        if (blacklist.isEmpty()) return false;
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        return blacklist.contains(id.getNamespace().toLowerCase(Locale.ROOT))
                || blacklist.contains(id.toString().toLowerCase(Locale.ROOT));
    }

    private static List<OreInfo> collectGroundLayerOres(List<TagKey<Block>> tags, Set<Block> seenAcrossLayers, Set<String> blacklist) {
        Set<Block> layerSeen = new HashSet<>();
        List<OreInfo> configs = new ArrayList<>();
        for (TagKey<Block> tagKey : tags) {
            collectOresFromTag(tagKey, layerSeen, seenAcrossLayers, blacklist, configs);
        }
        return configs;
    }

    private static void appendUntaggedOres(List<OreInfo> configs, Set<Block> seenAcrossLayers, Set<String> blacklist, String layerType) {
        collectOresFromGeneralTag(C_ORES_ALL, seenAcrossLayers, blacklist, configs, layerType);
        collectOresFromGeneralTag(NEOFORGE_ORES_ALL, seenAcrossLayers, blacklist, configs, layerType);
        collectOresFromGeneralTag(FORGE_ORES_ALL, seenAcrossLayers, blacklist, configs, layerType);
    }

    private static void addNetherFallbacks(List<OreInfo> configs, Set<Block> seen) {
        addFallbackOre(Blocks.NETHER_QUARTZ_ORE, 7, 2.5f, new LootDrop(new ItemStack(Items.QUARTZ), 1, 1, Conditional.affectedByFortune), seen, configs);
        addFallbackOre(Blocks.NETHER_GOLD_ORE, 5, 1.5f, new LootDrop(new ItemStack(Items.GOLD_NUGGET), 2, 6, Conditional.affectedByFortune), seen, configs);
        addFallbackOre(Blocks.ANCIENT_DEBRIS, 3, 0.3f, new LootDrop(new ItemStack(Items.ANCIENT_DEBRIS), 1, 1), seen, configs);
    }

    private static void addDeepslateFallbacks(List<OreInfo> configs, Set<Block> seen) {
        addFallbackOre(Blocks.DEEPSLATE_COAL_ORE, 8, 2.0f, new LootDrop(new ItemStack(Items.COAL), 1, 1, Conditional.affectedByFortune), seen, configs);
        addFallbackOre(Blocks.DEEPSLATE_IRON_ORE, 6, 2.0f, new LootDrop(new ItemStack(Items.RAW_IRON), 1, 1, Conditional.affectedByFortune), seen, configs);
        addFallbackOre(Blocks.DEEPSLATE_COPPER_ORE, 7, 1.8f, new LootDrop(new ItemStack(Items.RAW_COPPER), 2, 5, Conditional.affectedByFortune), seen, configs);
        addFallbackOre(Blocks.DEEPSLATE_GOLD_ORE, 5, 1.0f, new LootDrop(new ItemStack(Items.RAW_GOLD), 1, 1, Conditional.affectedByFortune), seen, configs);
        addFallbackOre(Blocks.DEEPSLATE_REDSTONE_ORE, 5, 1.0f, new LootDrop(new ItemStack(Items.REDSTONE), 4, 5, Conditional.affectedByFortune), seen, configs);
        addFallbackOre(Blocks.DEEPSLATE_LAPIS_ORE, 4, 0.7f, new LootDrop(new ItemStack(Items.LAPIS_LAZULI), 4, 9, Conditional.affectedByFortune), seen, configs);
        addFallbackOre(Blocks.DEEPSLATE_DIAMOND_ORE, 4, 0.6f, new LootDrop(new ItemStack(Items.DIAMOND), 1, 1, Conditional.affectedByFortune), seen, configs);
        addFallbackOre(Blocks.DEEPSLATE_EMERALD_ORE, 3, 0.2f, new LootDrop(new ItemStack(Items.EMERALD), 1, 1, Conditional.affectedByFortune), seen, configs);

        if (AllBlocks.DEEPSLATE_ZINC_ORE != null && AllBlocks.DEEPSLATE_ZINC_ORE.get() != null) {
            addFallbackOre(AllBlocks.DEEPSLATE_ZINC_ORE.get(), 6, 1.8f, new LootDrop(AllItems.RAW_ZINC.asStack(), 1, 1, Conditional.affectedByFortune), seen, configs);
        }
    }

    private static void addStoneFallbacks(List<OreInfo> configs, Set<Block> seen, Set<String> blacklist) {
        addFallbackOre(Blocks.COAL_ORE, 8, 2.5f, new LootDrop(new ItemStack(Items.COAL), 1, 1, Conditional.affectedByFortune), seen, configs);
        addFallbackOre(Blocks.IRON_ORE, 6, 2.2f, new LootDrop(new ItemStack(Items.RAW_IRON), 1, 1, Conditional.affectedByFortune), seen, configs);
        addFallbackOre(Blocks.COPPER_ORE, 7, 2.0f, new LootDrop(new ItemStack(Items.RAW_COPPER), 2, 5, Conditional.affectedByFortune), seen, configs);
        addFallbackOre(Blocks.GOLD_ORE, 5, 1.0f, new LootDrop(new ItemStack(Items.RAW_GOLD), 1, 1, Conditional.affectedByFortune), seen, configs);
        addFallbackOre(Blocks.REDSTONE_ORE, 5, 1.0f, new LootDrop(new ItemStack(Items.REDSTONE), 4, 5, Conditional.affectedByFortune), seen, configs);
        addFallbackOre(Blocks.LAPIS_ORE, 4, 0.7f, new LootDrop(new ItemStack(Items.LAPIS_LAZULI), 4, 9, Conditional.affectedByFortune), seen, configs);
        addFallbackOre(Blocks.DIAMOND_ORE, 3, 0.4f, new LootDrop(new ItemStack(Items.DIAMOND), 1, 1, Conditional.affectedByFortune), seen, configs);
        addFallbackOre(Blocks.EMERALD_ORE, 3, 0.2f, new LootDrop(new ItemStack(Items.EMERALD), 1, 1, Conditional.affectedByFortune), seen, configs);

        if (AllBlocks.ZINC_ORE != null && AllBlocks.ZINC_ORE.get() != null) {
            addFallbackOre(AllBlocks.ZINC_ORE.get(), 6, 2.0f, new LootDrop(AllItems.RAW_ZINC.asStack(), 1, 1, Conditional.affectedByFortune), seen, configs);
        }

        // Create: New Age (does not tag thorium_ore or magnetite_block in #c:ores / ores_in_ground)
        addOptionalModOre(
                ResourceLocation.fromNamespaceAndPath("create_new_age", "thorium_ore"),
                ResourceLocation.fromNamespaceAndPath("create_new_age", "thorium"),
                6, 1.0f, Conditional.affectedByFortune, seen, blacklist, configs
        );
        addOptionalModOre(
                ResourceLocation.fromNamespaceAndPath("create_new_age", "magnetite_block"),
                ResourceLocation.fromNamespaceAndPath("create_new_age", "magnetite_block"),
                4, 2.0f, null, seen, blacklist, configs
        );
    }

    private static void addOptionalModOre(
            ResourceLocation blockId,
            ResourceLocation dropItemId,
            int veinSize,
            float veinsPerChunk,
            Conditional conditional,
            Set<Block> seen,
            Set<String> blacklist,
            List<OreInfo> configs
    ) {
        BuiltInRegistries.BLOCK.getOptional(blockId).ifPresent(block -> {
            if (block == Blocks.AIR || block.defaultBlockState().isAir() || seen.contains(block) || isBlacklisted(block, blacklist)) return;
            ItemStack dropStack = BuiltInRegistries.ITEM.getOptional(dropItemId)
                    .map(ItemStack::new)
                    .filter(s -> !s.isEmpty())
                    .orElseGet(() -> new ItemStack(block.asItem()));
            LootDrop drop = conditional != null
                    ? new LootDrop(dropStack, 1, 1, conditional)
                    : new LootDrop(dropStack, 1, 1);
            seen.add(block);
            configs.add(new OreInfo(block, veinSize, veinsPerChunk, drop));
        });
    }

    private static void collectOresFromTag(TagKey<Block> tagKey, Set<Block> layerSeen, Set<Block> seenAcrossLayers, Set<String> blacklist, List<OreInfo> configs) {
        Optional<HolderSet.Named<Block>> optionalHolderSet = BuiltInRegistries.BLOCK.getTag(tagKey);
        if (optionalHolderSet.isEmpty()) return;

        for (Holder<Block> holder : optionalHolderSet.get()) {
            if (!holder.isBound()) continue;
            Block block = holder.value();
            if (block == null || block == Blocks.AIR || block.defaultBlockState().isAir() || layerSeen.contains(block) || isBlacklisted(block, blacklist)) continue;
            layerSeen.add(block);
            seenAcrossLayers.add(block);
            configs.add(createOreInfo(block));
        }
    }

    private static void collectOresFromGeneralTag(TagKey<Block> tagKey, Set<Block> seen, Set<String> blacklist, List<OreInfo> configs, String layerType) {
        Optional<HolderSet.Named<Block>> optionalHolderSet = BuiltInRegistries.BLOCK.getTag(tagKey);
        if (optionalHolderSet.isEmpty()) return;

        for (Holder<Block> holder : optionalHolderSet.get()) {
            if (!holder.isBound()) continue;
            Block block = holder.value();
            if (block == null || block == Blocks.AIR || block.defaultBlockState().isAir() || seen.contains(block) || isBlacklisted(block, blacklist)) continue;

            String path = BuiltInRegistries.BLOCK.getKey(block).getPath().toLowerCase(Locale.ROOT);

            boolean matches = false;
            switch (layerType) {
                case "end":
                    matches = path.contains("end");
                    break;
                case "nether":
                    matches = path.contains("nether") || path.contains("debris");
                    break;
                case "deepslate":
                    matches = path.contains("deepslate") || path.contains("grimstone");
                    break;
                case "stone":
                    matches = !path.contains("end") && !path.contains("nether") && !path.contains("debris") && !path.contains("deepslate") && !path.contains("grimstone");
                    break;
            }

            if (matches) {
                seen.add(block);
                configs.add(createOreInfo(block));
            }
        }
    }

    private static OreInfo createOreInfo(Block block) {
        String name = BuiltInRegistries.BLOCK.getKey(block).getPath().toLowerCase(Locale.ROOT);
        int veinSize;
        float veinsPerChunk;

        if (name.contains("debris") || name.contains("netherite")) {
            veinSize = 3;
            veinsPerChunk = 0.3f;
        } else if (name.contains("emerald")) {
            veinSize = 3;
            veinsPerChunk = 0.2f;
        } else if (name.contains("diamond")) {
            veinSize = 3;
            veinsPerChunk = 0.5f;
        } else if (name.contains("lapis")) {
            veinSize = 4;
            veinsPerChunk = 0.7f;
        } else if (name.contains("gold") || name.contains("redstone")) {
            veinSize = 5;
            veinsPerChunk = 1.0f;
        } else if (name.contains("iron") || name.contains("zinc")) {
            veinSize = 6;
            veinsPerChunk = 2.0f;
        } else if (name.contains("copper")) {
            veinSize = 7;
            veinsPerChunk = 2.0f;
        } else if (name.contains("coal") || name.contains("quartz")) {
            veinSize = 8;
            veinsPerChunk = 2.5f;
        } else {
            veinSize = 5;
            veinsPerChunk = 1.2f;
        }

        return new OreInfo(block, veinSize, veinsPerChunk, getDefaultDrop(block));
    }

    private static LootDrop getDefaultDrop(Block block) {
        if (block == Blocks.COAL_ORE || block == Blocks.DEEPSLATE_COAL_ORE) {
            return new LootDrop(new ItemStack(Items.COAL), 1, 1, Conditional.affectedByFortune);
        } else if (block == Blocks.IRON_ORE || block == Blocks.DEEPSLATE_IRON_ORE) {
            return new LootDrop(new ItemStack(Items.RAW_IRON), 1, 1, Conditional.affectedByFortune);
        } else if (block == Blocks.COPPER_ORE || block == Blocks.DEEPSLATE_COPPER_ORE) {
            return new LootDrop(new ItemStack(Items.RAW_COPPER), 2, 5, Conditional.affectedByFortune);
        } else if (block == Blocks.GOLD_ORE || block == Blocks.DEEPSLATE_GOLD_ORE) {
            return new LootDrop(new ItemStack(Items.RAW_GOLD), 1, 1, Conditional.affectedByFortune);
        } else if (block == Blocks.REDSTONE_ORE || block == Blocks.DEEPSLATE_REDSTONE_ORE) {
            return new LootDrop(new ItemStack(Items.REDSTONE), 4, 5, Conditional.affectedByFortune);
        } else if (block == Blocks.LAPIS_ORE || block == Blocks.DEEPSLATE_LAPIS_ORE) {
            return new LootDrop(new ItemStack(Items.LAPIS_LAZULI), 4, 9, Conditional.affectedByFortune);
        } else if (block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE) {
            return new LootDrop(new ItemStack(Items.DIAMOND), 1, 1, Conditional.affectedByFortune);
        } else if (block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE) {
            return new LootDrop(new ItemStack(Items.EMERALD), 1, 1, Conditional.affectedByFortune);
        } else if (block == Blocks.NETHER_QUARTZ_ORE) {
            return new LootDrop(new ItemStack(Items.QUARTZ), 1, 1, Conditional.affectedByFortune);
        } else if (block == Blocks.NETHER_GOLD_ORE) {
            return new LootDrop(new ItemStack(Items.GOLD_NUGGET), 2, 6, Conditional.affectedByFortune);
        } else if (block == Blocks.ANCIENT_DEBRIS) {
            return new LootDrop(new ItemStack(Items.ANCIENT_DEBRIS), 1, 1);
        }
        return new LootDrop(new ItemStack(block.asItem()), 1, 1);
    }

    private static void addFallbackOre(Block block, int veinSize, float veinsPerChunk, LootDrop drop, Set<Block> seen, List<OreInfo> configs) {
        if (block != null && !seen.contains(block)) {
            seen.add(block);
            configs.add(new OreInfo(block, veinSize, veinsPerChunk, drop));
        }
    }

    private static class OreInfo {
        final Block block;
        final int veinSize;
        final float veinsPerChunk;
        final LootDrop drop;

        OreInfo(Block block, int veinSize, float veinsPerChunk, LootDrop drop) {
            this.block = block;
            this.veinSize = veinSize;
            this.veinsPerChunk = veinsPerChunk;
            this.drop = drop;
        }
    }
}
