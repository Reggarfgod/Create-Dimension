package com.reggarf.mods.create_dimension.block;

import com.reggarf.mods.create_dimension.world.dimension.ModDimension;
import com.reggarf.mods.create_dimension.world.teleporter.ModPortalShape;
import com.reggarf.mods.create_dimension.world.teleporter.ModTeleporter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.dimension.v1.FabricDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.portal.PortalInfo;

import java.util.Optional;

public class ModPortalBlock extends NetherPortalBlock {
    public ModPortalBlock() {
        super(Properties.of().noCollission().randomTicks().pushReaction(PushReaction.BLOCK).strength(-1.0F).sound(SoundType.GLASS).lightLevel(s -> 9).noLootTable());
    }

    @Override
    public void randomTick(BlockState blockstate, ServerLevel world, BlockPos pos, RandomSource random) {
    }

    public static void portalSpawn(Level world, BlockPos pos) {
        Optional<ModPortalShape> optional = ModPortalShape.findEmptyPortalShape(world, pos, Direction.Axis.X);
        if (optional.isPresent()) {
            optional.get().createPortalBlocks();
        }
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        Direction.Axis directionAxis = direction.getAxis();
        Direction.Axis portalAxis = state.getValue(AXIS);
        boolean flag = portalAxis != directionAxis && directionAxis.isHorizontal();
        return !flag && !neighborState.is(this) && !(new ModPortalShape(level, pos, portalAxis)).isComplete()
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
        for (int i = 0; i < 4; i++) {
            double px = pos.getX() + random.nextFloat();
            double py = pos.getY() + random.nextFloat();
            double pz = pos.getZ() + random.nextFloat();
            double vx = (random.nextFloat() - 0.5) / 2.;
            double vy = (random.nextFloat() - 0.5) / 2.;
            double vz = (random.nextFloat() - 0.5) / 2.;
            int j = random.nextInt(4) - 1;
            if (world.getBlockState(pos.west()).getBlock() != this && world.getBlockState(pos.east()).getBlock() != this) {
                px = pos.getX() + 0.5 + 0.25 * j;
                vx = random.nextFloat() * 2 * j;
            } else {
                pz = pos.getZ() + 0.5 + 0.25 * j;
                vz = random.nextFloat() * 2 * j;
            }
            world.addParticle(ParticleTypes.PORTAL, px, py, pz, vx, vy, vz);
        }
        if (random.nextInt(110) == 0) {
            SoundEvent ambient = BuiltInRegistries.SOUND_EVENT.get(new ResourceLocation("block.portal.ambient"));
            if (ambient != null) {
                world.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, ambient, SoundSource.BLOCKS, 0.5f, random.nextFloat() * 0.4f + 0.8f);
            }
        }
    }

    @Override
    public void entityInside(BlockState state, Level world, BlockPos pos, Entity entity) {
        if (entity.canChangeDimensions() && !world.isClientSide()) {
            if (entity.isOnPortalCooldown()) {
                entity.setPortalCooldown();
                return;
            }

            entity.setPortalCooldown();
            ResourceKey<Level> destination =
                    world.dimension() == ModDimension.STEAMWORKS_REALM_LEVEL_KEY
                            ? Level.OVERWORLD
                            : ModDimension.STEAMWORKS_REALM_LEVEL_KEY;

            teleportToDimension(entity, pos, destination);
        }
    }

    private void teleportToDimension(Entity entity, BlockPos pos, ResourceKey<Level> destinationType) {
        if (entity.getServer() == null) return;
        ServerLevel destLevel = entity.getServer().getLevel(destinationType);
        if (destLevel == null) return;

        ModTeleporter teleporter = new ModTeleporter(destLevel, pos);
        PortalInfo portalInfo = teleporter.getPortalInfo(entity, destLevel);
        FabricDimensions.teleport(entity, destLevel, portalInfo);
    }
}
