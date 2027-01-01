package com.reggarf.mods.create_dimension.world.feature;

import com.mojang.serialization.Codec;
import com.reggarf.mods.create_dimension.CreateDimensionMod;
import com.reggarf.mods.create_dimension.config.ModConfig;
import com.simibubi.create.AllBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

public class LayeredOreFeature extends Feature<NoneFeatureConfiguration> {

    private static final Set<Block> WARNED_BLOCKS = ConcurrentHashMap.newKeySet();
    private static final Set<String> DEFAULT_BLACKLISTED_ORES = Set.of("justdirethings");

    // Common (c:) standard ground tags for 1.21+
    private static final TagKey<Block> C_ORES_STONE = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores_in_ground/stone"));
    private static final TagKey<Block> C_ORES_DEEPSLATE = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores_in_ground/deepslate"));
    private static final TagKey<Block> C_ORES_NETHERRACK = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores_in_ground/netherrack"));
    private static final TagKey<Block> C_ORES_END_STONE = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores_in_ground/end_stone"));

    // NeoForge specific ground tags
    private static final TagKey<Block> NEOFORGE_ORES_STONE = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("neoforge", "ores_in_ground/stone"));
    private static final TagKey<Block> NEOFORGE_ORES_DEEPSLATE = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("neoforge", "ores_in_ground/deepslate"));
    private static final TagKey<Block> NEOFORGE_ORES_NETHERRACK = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("neoforge", "ores_in_ground/netherrack"));
    private static final TagKey<Block> NEOFORGE_ORES_END_STONE = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("neoforge", "ores_in_ground/end_stone"));

    // Legacy Forge ground tags (for mods that still ship forge: tags)
    private static final TagKey<Block> FORGE_ORES_STONE = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("forge", "ores_in_ground/stone"));
    private static final TagKey<Block> FORGE_ORES_DEEPSLATE = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("forge", "ores_in_ground/deepslate"));
    private static final TagKey<Block> FORGE_ORES_NETHERRACK = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("forge", "ores_in_ground/netherrack"));
    private static final TagKey<Block> FORGE_ORES_END_STONE = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("forge", "ores_in_ground/end_stone"));

    // Universal ore tags
    private static final TagKey<Block> C_ORES_ALL = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores"));
    private static final TagKey<Block> NEOFORGE_ORES_ALL = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("neoforge", "ores"));
    private static final TagKey<Block> FORGE_ORES_ALL = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("forge", "ores"));

    public LayeredOreFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();

        boolean configLoaded = ModConfig.SPEC.isLoaded();

        // Distance / Gap check between chunks
        float chunkSpawnChance = configLoaded ? ModConfig.COMMON.CHUNK_SPAWN_CHANCE.get().floatValue() : 0.75f;
        if (chunkSpawnChance <= 0.0f) {
            return false;
        }
        if (chunkSpawnChance < 1.0f && random.nextFloat() > chunkSpawnChance) {
            return false;
        }

        int chunkBaseX = origin.getX() & ~15;
        int chunkBaseZ = origin.getZ() & ~15;
        int buildMinY = level.getMinBuildHeight();
        int buildMaxY = level.getMaxBuildHeight() - 1;

        float globalOreMultiplier = configLoaded ? ModConfig.COMMON.GLOBAL_ORE_MULTIPLIER.get().floatValue() : 0.8f;
        float globalVeinSizeMultiplier = configLoaded ? ModConfig.COMMON.GLOBAL_VEIN_SIZE_MULTIPLIER.get().floatValue() : 0.9f;

        if (globalOreMultiplier <= 0.0f || globalVeinSizeMultiplier <= 0.0f) {
            return false;
        }

        int endMinY = Math.max(buildMinY, configLoaded ? ModConfig.COMMON.END_MIN_Y.get() : -63);
        int endMaxY = Math.min(buildMaxY, configLoaded ? ModConfig.COMMON.END_MAX_Y.get() : 0);
        int netherMinY = Math.max(buildMinY, configLoaded ? ModConfig.COMMON.NETHER_MIN_Y.get() : 1);
        int netherMaxY = Math.min(buildMaxY, configLoaded ? ModConfig.COMMON.NETHER_MAX_Y.get() : 64);
        int deepslateMinY = Math.max(buildMinY, configLoaded ? ModConfig.COMMON.DEEPSLATE_MIN_Y.get() : 65);
        int deepslateMaxY = Math.min(buildMaxY, configLoaded ? ModConfig.COMMON.DEEPSLATE_MAX_Y.get() : 128);
        int stoneMinY = Math.max(buildMinY, configLoaded ? ModConfig.COMMON.STONE_MIN_Y.get() : 129);
        int stoneMaxY = Math.min(buildMaxY, configLoaded ? ModConfig.COMMON.STONE_MAX_Y.get() : 287);

        boolean includeUntagged = configLoaded && ModConfig.COMMON.INCLUDE_UNTAGGED_ORES.get();
        Set<String> blacklist = loadBlacklist(configLoaded);
        Set<Block> groundTagged = new HashSet<>();

        List<OreConfig> endOres = collectGroundLayerOres(List.of(C_ORES_END_STONE, NEOFORGE_ORES_END_STONE, FORGE_ORES_END_STONE), groundTagged, blacklist);
        List<OreConfig> netherOres = collectGroundLayerOres(List.of(C_ORES_NETHERRACK, NEOFORGE_ORES_NETHERRACK, FORGE_ORES_NETHERRACK), groundTagged, blacklist);
        List<OreConfig> deepslateOres = collectGroundLayerOres(List.of(C_ORES_DEEPSLATE, NEOFORGE_ORES_DEEPSLATE, FORGE_ORES_DEEPSLATE), groundTagged, blacklist);
        List<OreConfig> stoneOres = collectGroundLayerOres(List.of(C_ORES_STONE, NEOFORGE_ORES_STONE, FORGE_ORES_STONE), groundTagged, blacklist);

        if (includeUntagged) {
            appendUntaggedOres(endOres, groundTagged, blacklist, "end");
            appendUntaggedOres(netherOres, groundTagged, blacklist, "nether");
            appendUntaggedOres(deepslateOres, groundTagged, blacklist, "deepslate");
            appendUntaggedOres(stoneOres, groundTagged, blacklist, "stone");
        }

        addNetherFallbacks(netherOres, groundTagged);
        addDeepslateFallbacks(deepslateOres, groundTagged);
        addStoneFallbacks(stoneOres, groundTagged, blacklist);

        // 1. END STONE LAYER
        generateLayerOres(
                level, random, chunkBaseX, chunkBaseZ,
                endMinY, endMaxY,
                globalOreMultiplier, globalVeinSizeMultiplier,
                state -> state.is(Blocks.END_STONE),
                endOres
        );

        // 2. NETHERRACK LAYER
        generateLayerOres(
                level, random, chunkBaseX, chunkBaseZ,
                netherMinY, netherMaxY,
                globalOreMultiplier, globalVeinSizeMultiplier,
                state -> state.is(Blocks.NETHERRACK),
                netherOres
        );

        // 3. DEEPSLATE LAYER
        generateLayerOres(
                level, random, chunkBaseX, chunkBaseZ,
                deepslateMinY, deepslateMaxY,
                globalOreMultiplier, globalVeinSizeMultiplier,
                state -> state.is(Blocks.DEEPSLATE),
                deepslateOres
        );

        // 4. STONE & ANDESITE LAYER
        generateLayerOres(
                level, random, chunkBaseX, chunkBaseZ,
                stoneMinY, stoneMaxY,
                globalOreMultiplier, globalVeinSizeMultiplier,
                state -> state.is(Blocks.STONE) || state.is(Blocks.ANDESITE),
                stoneOres
        );

        return true;
    }

    private void generateLayerOres(
            WorldGenLevel level,
            RandomSource random,
            int chunkBaseX,
            int chunkBaseZ,
            int minY,
            int maxY,
            float globalOreMultiplier,
            float globalVeinSizeMultiplier,
            Predicate<BlockState> targetFilter,
            List<OreConfig> ores
    ) {
        if (ores.isEmpty() || maxY < minY) return;

        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

        for (OreConfig ore : ores) {
            float totalRate = ore.veinsPerChunk * globalOreMultiplier;
            int attempts = (int) Math.floor(totalRate);
            float remainder = totalRate - attempts;
            if (remainder > 0 && random.nextFloat() < remainder) {
                attempts++;
            }

            int finalVeinSize = Math.max(1, Math.round(ore.veinSize * globalVeinSizeMultiplier));

            for (int count = 0; count < attempts; count++) {
                int centerX = chunkBaseX + random.nextInt(16);
                int centerY = minY + random.nextInt(maxY - minY + 1);
                int centerZ = chunkBaseZ + random.nextInt(16);

                placeVein(level, random, targetFilter, ore.state, centerX, centerY, centerZ, finalVeinSize, chunkBaseX, chunkBaseZ, minY, maxY, mutablePos);
            }
        }
    }

    private void placeVein(
            WorldGenLevel level,
            RandomSource random,
            Predicate<BlockState> targetFilter,
            BlockState oreState,
            int centerX,
            int centerY,
            int centerZ,
            int veinSize,
            int chunkBaseX,
            int chunkBaseZ,
            int minY,
            int maxY,
            BlockPos.MutableBlockPos mutablePos
    ) {
        float radiusX = (veinSize / 2.8f) * (0.75f + random.nextFloat() * 0.35f);
        float radiusY = (veinSize / 3.2f) * (0.75f + random.nextFloat() * 0.35f);
        float radiusZ = (veinSize / 2.8f) * (0.75f + random.nextFloat() * 0.35f);

        int rX = Math.max(1, (int) Math.ceil(radiusX));
        int rY = Math.max(1, (int) Math.ceil(radiusY));
        int rZ = Math.max(1, (int) Math.ceil(radiusZ));

        Block block = oreState.getBlock();
        for (int dx = -rX; dx <= rX; dx++) {
            int x = centerX + dx;
            if (x < chunkBaseX || x >= chunkBaseX + 16) continue;

            for (int dz = -rZ; dz <= rZ; dz++) {
                int z = centerZ + dz;
                if (z < chunkBaseZ || z >= chunkBaseZ + 16) continue;

                for (int dy = -rY; dy <= rY; dy++) {
                    int y = centerY + dy;
                    if (y < minY || y > maxY) continue;

                    double distSq = ((double) (dx * dx) / (radiusX * radiusX))
                            + ((double) (dy * dy) / (radiusY * radiusY))
                            + ((double) (dz * dz) / (radiusZ * radiusZ));

                    if (distSq <= 1.0) {
                        mutablePos.set(x, y, z);
                        if (targetFilter.test(level.getBlockState(mutablePos))) {
                            try {
                                level.setBlock(mutablePos, oreState, 2);
                            } catch (RuntimeException e) {
                                if (WARNED_BLOCKS.add(block)) {
                                    CreateDimensionMod.LOGGER.warn("Skipping ore block {} due to placement error: {}",
                                            BuiltInRegistries.BLOCK.getKey(block), e.getMessage());
                                }
                                return;
                            }
                        }
                    }
                }
            }
        }
    }

    private Set<String> loadBlacklist(boolean configLoaded) {
        if (!configLoaded) return DEFAULT_BLACKLISTED_ORES;
        Set<String> result = new HashSet<>();
        for (String entry : ModConfig.COMMON.BLACKLISTED_ORES.get()) {
            if (entry != null && !entry.isBlank()) {
                result.add(entry.trim().toLowerCase(Locale.ROOT));
            }
        }
        return result;
    }

    private boolean isBlacklisted(Block block, Set<String> blacklist) {
        if (blacklist.isEmpty()) return false;
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        return blacklist.contains(id.getNamespace().toLowerCase(Locale.ROOT))
                || blacklist.contains(id.toString().toLowerCase(Locale.ROOT));
    }

    private List<OreConfig> collectGroundLayerOres(List<TagKey<Block>> tags, Set<Block> seenAcrossLayers, Set<String> blacklist) {
        Set<Block> layerSeen = new HashSet<>();
        List<OreConfig> configs = new ArrayList<>();
        for (TagKey<Block> tagKey : tags) {
            collectOresFromTag(tagKey, layerSeen, seenAcrossLayers, blacklist, configs);
        }
        return configs;
    }

    private void appendUntaggedOres(List<OreConfig> configs, Set<Block> seenAcrossLayers, Set<String> blacklist, String layerType) {
        collectOresFromGeneralTag(C_ORES_ALL, seenAcrossLayers, blacklist, configs, layerType);
        collectOresFromGeneralTag(NEOFORGE_ORES_ALL, seenAcrossLayers, blacklist, configs, layerType);
        collectOresFromGeneralTag(FORGE_ORES_ALL, seenAcrossLayers, blacklist, configs, layerType);
    }

    private void addNetherFallbacks(List<OreConfig> configs, Set<Block> seen) {
        addFallbackOre(Blocks.NETHER_QUARTZ_ORE, 7, 2.5f, seen, configs);
        addFallbackOre(Blocks.NETHER_GOLD_ORE, 5, 1.5f, seen, configs);
        addFallbackOre(Blocks.ANCIENT_DEBRIS, 3, 0.3f, seen, configs);
    }

    private void addDeepslateFallbacks(List<OreConfig> configs, Set<Block> seen) {
        addFallbackOre(Blocks.DEEPSLATE_COAL_ORE, 8, 2.0f, seen, configs);
        addFallbackOre(Blocks.DEEPSLATE_IRON_ORE, 6, 2.0f, seen, configs);
        addFallbackOre(Blocks.DEEPSLATE_COPPER_ORE, 7, 1.8f, seen, configs);
        addFallbackOre(Blocks.DEEPSLATE_GOLD_ORE, 5, 1.0f, seen, configs);
        addFallbackOre(Blocks.DEEPSLATE_REDSTONE_ORE, 5, 1.0f, seen, configs);
        addFallbackOre(Blocks.DEEPSLATE_LAPIS_ORE, 4, 0.7f, seen, configs);
        addFallbackOre(Blocks.DEEPSLATE_DIAMOND_ORE, 4, 0.6f, seen, configs);
        addFallbackOre(Blocks.DEEPSLATE_EMERALD_ORE, 3, 0.2f, seen, configs);

        // Create Mod Zinc
        if (AllBlocks.DEEPSLATE_ZINC_ORE != null && AllBlocks.DEEPSLATE_ZINC_ORE.get() != null) {
            addFallbackOre(AllBlocks.DEEPSLATE_ZINC_ORE.get(), 6, 1.8f, seen, configs);
        }
    }

    private void addStoneFallbacks(List<OreConfig> configs, Set<Block> seen, Set<String> blacklist) {
        addFallbackOre(Blocks.COAL_ORE, 8, 2.5f, seen, configs);
        addFallbackOre(Blocks.IRON_ORE, 6, 2.2f, seen, configs);
        addFallbackOre(Blocks.COPPER_ORE, 7, 2.0f, seen, configs);
        addFallbackOre(Blocks.GOLD_ORE, 5, 1.0f, seen, configs);
        addFallbackOre(Blocks.REDSTONE_ORE, 5, 1.0f, seen, configs);
        addFallbackOre(Blocks.LAPIS_ORE, 4, 0.7f, seen, configs);
        addFallbackOre(Blocks.DIAMOND_ORE, 3, 0.4f, seen, configs);
        addFallbackOre(Blocks.EMERALD_ORE, 3, 0.2f, seen, configs);

        // Create Mod Zinc
        if (AllBlocks.ZINC_ORE != null && AllBlocks.ZINC_ORE.get() != null) {
            addFallbackOre(AllBlocks.ZINC_ORE.get(), 6, 2.0f, seen, configs);
        }

        // Create: New Age (does not tag thorium_ore or magnetite_block in #c:ores / ores_in_ground)
        addOptionalModOre(ResourceLocation.fromNamespaceAndPath("create_new_age", "thorium_ore"), 6, 1.0f, seen, blacklist, configs);
        addOptionalModOre(ResourceLocation.fromNamespaceAndPath("create_new_age", "magnetite_block"), 4, 2.0f, seen, blacklist, configs);
    }

    private void addOptionalModOre(ResourceLocation id, int veinSize, float veinsPerChunk, Set<Block> seen, Set<String> blacklist, List<OreConfig> configs) {
        BuiltInRegistries.BLOCK.getOptional(id).ifPresent(block -> {
            if (block == Blocks.AIR || seen.contains(block) || isBlacklisted(block, blacklist)) return;
            try {
                BlockState state = block.defaultBlockState();
                if (state.isAir()) return;
                seen.add(block);
                configs.add(new OreConfig(state, veinSize, veinsPerChunk));
            } catch (RuntimeException e) {
                if (WARNED_BLOCKS.add(block)) {
                    CreateDimensionMod.LOGGER.warn("Skipping invalid optional ore block {}: {}", id, e.getMessage());
                }
            }
        });
    }

    private void collectOresFromTag(TagKey<Block> tagKey, Set<Block> layerSeen, Set<Block> seenAcrossLayers, Set<String> blacklist, List<OreConfig> configs) {
        Optional<HolderSet.Named<Block>> optionalHolderSet = BuiltInRegistries.BLOCK.getTag(tagKey);
        if (optionalHolderSet.isEmpty()) return;

        for (Holder<Block> holder : optionalHolderSet.get()) {
            if (!holder.isBound()) continue;
            Block block = holder.value();
            if (block == null || block == Blocks.AIR || layerSeen.contains(block) || isBlacklisted(block, blacklist)) continue;
            layerSeen.add(block);
            seenAcrossLayers.add(block);

            OreConfig config = safeCreateConfig(block);
            if (config != null) {
                configs.add(config);
            }
        }
    }

    private void collectOresFromGeneralTag(TagKey<Block> tagKey, Set<Block> seen, Set<String> blacklist, List<OreConfig> configs, String layerType) {
        Optional<HolderSet.Named<Block>> optionalHolderSet = BuiltInRegistries.BLOCK.getTag(tagKey);
        if (optionalHolderSet.isEmpty()) return;

        for (Holder<Block> holder : optionalHolderSet.get()) {
            if (!holder.isBound()) continue;
            Block block = holder.value();
            if (block == null || block == Blocks.AIR || seen.contains(block) || isBlacklisted(block, blacklist)) continue;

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
                OreConfig config = safeCreateConfig(block);
                if (config != null) {
                    configs.add(config);
                }
            }
        }
    }

    private OreConfig safeCreateConfig(Block block) {
        try {
            BlockState state = block.defaultBlockState();
            if (state.isAir()) return null;
            return createConfigForOre(block, state);
        } catch (RuntimeException e) {
            if (WARNED_BLOCKS.add(block)) {
                CreateDimensionMod.LOGGER.warn("Skipping invalid ore block {}: {}",
                        BuiltInRegistries.BLOCK.getKey(block), e.getMessage());
            }
            return null;
        }
    }

    private OreConfig createConfigForOre(Block block, BlockState state) {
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

        return new OreConfig(state, veinSize, veinsPerChunk);
    }

    private void addFallbackOre(Block block, int veinSize, float veinsPerChunk, Set<Block> seen, List<OreConfig> configs) {
        if (block != null && !seen.contains(block)) {
            seen.add(block);
            configs.add(new OreConfig(block.defaultBlockState(), veinSize, veinsPerChunk));
        }
    }

    private static class OreConfig {
        final BlockState state;
        final int veinSize;
        final float veinsPerChunk;

        OreConfig(BlockState state, int veinSize, float veinsPerChunk) {
            this.state = state;
            this.veinSize = veinSize;
            this.veinsPerChunk = veinsPerChunk;
        }
    }
}
