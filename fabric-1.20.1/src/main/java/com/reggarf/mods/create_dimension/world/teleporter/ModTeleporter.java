package com.reggarf.mods.create_dimension.world.teleporter;

import com.google.common.collect.ImmutableSet;
import com.reggarf.mods.create_dimension.CreateDimensionMod;
import com.reggarf.mods.create_dimension.registry.ModBlocks;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper;
import net.minecraft.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.Optional;

public class ModTeleporter {
    public static final TicketType<BlockPos> CUSTOM_PORTAL = TicketType.create("steamworks_realm_portal", Vec3i::compareTo, 300);
    public static final ResourceKey<PoiType> POI_KEY = ResourceKey.create(
            Registries.POINT_OF_INTEREST_TYPE,
            CreateDimensionMod.asResource("steamworks_realm_portal")
    );
    public static Holder<PoiType> poi = null;

    public static void registerPoi() {
        PointOfInterestHelper.register(
                CreateDimensionMod.asResource("steamworks_realm_portal"),
                0,
                1,
                ImmutableSet.copyOf(ModBlocks.STEAMWORKS_REALM_PORTAL.getStateDefinition().getPossibleStates())
        );
        poi = BuiltInRegistries.POINT_OF_INTEREST_TYPE.getHolderOrThrow(POI_KEY);
    }

    private final ServerLevel level;
    private final BlockPos entityEnterPos;

    public ModTeleporter(ServerLevel worldServer, BlockPos entityEnterPos) {
        this.level = worldServer;
        this.entityEnterPos = entityEnterPos;
    }

    public Optional<BlockUtil.FoundRectangle> findPortalAround(BlockPos center, boolean isNether, WorldBorder worldBorder) {
        PoiManager poimanager = this.level.getPoiManager();
        int i = isNether ? 8 : 64;
        poimanager.ensureLoadedAndValid(this.level, center, i);
        Optional<PoiRecord> optional = poimanager.getInSquare(
                p -> p.is(POI_KEY),
                center,
                i,
                PoiManager.Occupancy.ANY
        ).filter(record -> worldBorder.isWithinBounds(record.getPos()))
                .sorted(Comparator.<PoiRecord>comparingDouble(record -> record.getPos().distSqr(center))
                        .thenComparingInt(record -> record.getPos().getY()))
                .filter(record -> this.level.getBlockState(record.getPos()).hasProperty(BlockStateProperties.HORIZONTAL_AXIS))
                .findFirst();
        return optional.map(record -> {
            BlockPos blockpos = record.getPos();
            this.level.getChunkSource().addRegionTicket(CUSTOM_PORTAL, new ChunkPos(blockpos), 3, blockpos);
            BlockState blockstate = this.level.getBlockState(blockpos);
            return BlockUtil.getLargestRectangleAround(blockpos, blockstate.getValue(BlockStateProperties.HORIZONTAL_AXIS), 21, Direction.Axis.Y, 21, p -> this.level.getBlockState(p) == blockstate);
        });
    }

    public Optional<BlockUtil.FoundRectangle> createPortal(BlockPos pos, Direction.Axis axis) {
        Direction direction = Direction.get(Direction.AxisDirection.POSITIVE, axis);
        double d0 = -1.0D;
        BlockPos blockpos = null;
        double d1 = -1.0D;
        BlockPos blockpos1 = null;
        WorldBorder worldborder = this.level.getWorldBorder();
        int i = Math.min(this.level.getMaxBuildHeight(), this.level.getMinBuildHeight() + this.level.getLogicalHeight()) - 1;
        BlockPos.MutableBlockPos mutable = pos.mutable();
        for (BlockPos.MutableBlockPos checkPos : BlockPos.spiralAround(pos, 16, Direction.EAST, Direction.SOUTH)) {
            int j = Math.min(i, this.level.getHeight(Heightmap.Types.MOTION_BLOCKING, checkPos.getX(), checkPos.getZ()));
            if (worldborder.isWithinBounds(checkPos) && worldborder.isWithinBounds(checkPos.move(direction, 1))) {
                checkPos.move(direction.getOpposite(), 1);
                for (int l = j; l >= this.level.getMinBuildHeight(); --l) {
                    checkPos.setY(l);
                    if (this.canPortalReplaceBlock(checkPos)) {
                        int i1;
                        for (i1 = l; l > this.level.getMinBuildHeight() && this.canPortalReplaceBlock(checkPos.move(Direction.DOWN)); --l) {
                        }
                        if (l + 4 <= i) {
                            int j1 = i1 - l;
                            if (j1 <= 0 || j1 >= 3) {
                                checkPos.setY(l);
                                if (this.canHostFrame(checkPos, mutable, direction, 0)) {
                                    double d2 = pos.distSqr(checkPos);
                                    if (this.canHostFrame(checkPos, mutable, direction, -1) && this.canHostFrame(checkPos, mutable, direction, 1) && (d0 == -1.0D || d0 > d2)) {
                                        d0 = d2;
                                        blockpos = checkPos.immutable();
                                    }
                                    if (d0 == -1.0D && (d1 == -1.0D || d1 > d2)) {
                                        d1 = d2;
                                        blockpos1 = checkPos.immutable();
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (d0 == -1.0D && d1 != -1.0D) {
            blockpos = blockpos1;
        }
        if (blockpos == null) {
            int k1 = Math.max(this.level.getMinBuildHeight() + 1, 70);
            int i2 = i - 9;
            if (i2 < k1) {
                return Optional.empty();
            }
            blockpos = new BlockPos(pos.getX(), Mth.clamp(pos.getY(), k1, i2), pos.getZ()).immutable();
            Direction direction1 = direction.getClockWise();
            if (!worldborder.isWithinBounds(blockpos)) {
                return Optional.empty();
            }
            for (int i3 = -1; i3 < 2; ++i3) {
                for (int j3 = 0; j3 < 2; ++j3) {
                    for (int k3 = -1; k3 < 3; ++k3) {
                        BlockState fill = k3 < 0 ? Blocks.ANDESITE.defaultBlockState() : Blocks.AIR.defaultBlockState();
                        mutable.setWithOffset(blockpos, j3 * direction.getStepX() + i3 * direction1.getStepX(), k3, j3 * direction.getStepZ() + i3 * direction1.getStepZ());
                        this.level.setBlockAndUpdate(mutable, fill);
                    }
                }
            }
        }
        for (int l1 = -1; l1 < 3; ++l1) {
            for (int j2 = -1; j2 < 4; ++j2) {
                if (l1 == -1 || l1 == 2 || j2 == -1 || j2 == 3) {
                    mutable.setWithOffset(blockpos, l1 * direction.getStepX(), j2, l1 * direction.getStepZ());
                    this.level.setBlock(mutable, Blocks.ANDESITE.defaultBlockState(), 3);
                }
            }
        }
        BlockState portalState = ModBlocks.STEAMWORKS_REALM_PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS, axis);
        for (int k2 = 0; k2 < 2; ++k2) {
            for (int l2 = 0; l2 < 3; ++l2) {
                mutable.setWithOffset(blockpos, k2 * direction.getStepX(), l2, k2 * direction.getStepZ());
                this.level.setBlock(mutable, portalState, 18);
                if (poi != null) {
                    this.level.getPoiManager().add(mutable, poi);
                }
            }
        }
        return Optional.of(new BlockUtil.FoundRectangle(blockpos.immutable(), 2, 3));
    }

    private boolean canHostFrame(BlockPos pos, BlockPos.MutableBlockPos mutable, Direction direction, int offset) {
        Direction clockwise = direction.getClockWise();
        for (int i = -1; i < 3; ++i) {
            for (int j = -1; j < 4; ++j) {
                mutable.setWithOffset(pos, direction.getStepX() * i + clockwise.getStepX() * offset, j, direction.getStepZ() * i + clockwise.getStepZ() * offset);
                if (j < 0 && !this.level.getBlockState(mutable).isSolid()) {
                    return false;
                }
                if (j >= 0 && !this.canPortalReplaceBlock(mutable)) {
                    return false;
                }
            }
        }
        return true;
    }

    public PortalInfo getPortalInfo(Entity entity, ServerLevel server) {
        WorldBorder worldborder = server.getWorldBorder();
        double scale = DimensionType.getTeleportationScale(entity.level().dimensionType(), server.dimensionType());
        BlockPos scaledPos = worldborder.clampToBounds(entity.getX() * scale, entity.getY(), entity.getZ() * scale);
        return this.getExitPortal(entity, scaledPos, worldborder).map(repositioner -> {
            BlockState blockstate = entity.level().getBlockState(this.entityEnterPos);
            Direction.Axis axis;
            Vec3 relPos;
            if (blockstate.hasProperty(BlockStateProperties.HORIZONTAL_AXIS)) {
                axis = blockstate.getValue(BlockStateProperties.HORIZONTAL_AXIS);
                BlockUtil.FoundRectangle rect = BlockUtil.getLargestRectangleAround(this.entityEnterPos, axis, 21, Direction.Axis.Y, 21, pos -> entity.level().getBlockState(pos) == blockstate);
                relPos = ModPortalShape.getRelativePosition(rect, axis, entity.position(), entity.getDimensions(entity.getPose()));
            } else {
                axis = Direction.Axis.X;
                relPos = new Vec3(0.5, 0, 0);
            }
            return ModPortalShape.createPortalInfo(server, repositioner, axis, relPos, entity, entity.getDeltaMovement(), entity.getYRot(), entity.getXRot());
        }).orElse(new PortalInfo(entity.position(), Vec3.ZERO, entity.getYRot(), entity.getXRot()));
    }

    protected Optional<BlockUtil.FoundRectangle> getExitPortal(Entity entity, BlockPos pos, WorldBorder worldBorder) {
        int searchY = pos.getY();
        int minY = Math.max(this.level.getMinBuildHeight(), searchY - 256);
        int maxY = Math.min(this.level.getMaxBuildHeight(), searchY + 256);

        Optional<BlockUtil.FoundRectangle> optional = Optional.empty();
        for (int y = minY; y <= maxY; y += 8) {
            BlockPos checkPos = new BlockPos(pos.getX(), y, pos.getZ());
            optional = this.findPortalAround(checkPos, false, worldBorder);
            if (optional.isPresent())
                break;
        }

        if (entity instanceof ServerPlayer) {
            if (optional.isPresent()) {
                return optional;
            } else {
                Direction.Axis axis = entity.level().getBlockState(this.entityEnterPos)
                        .getOptionalValue(BlockStateProperties.HORIZONTAL_AXIS)
                        .orElse(Direction.Axis.X);
                return this.createPortal(pos, axis);
            }
        } else {
            return optional;
        }
    }

    public static PortalInfo getPortalInfo(ServerLevel destination, Entity probe) {
        BlockPos center = BlockPos.containing(probe.getX(), probe.getY(), probe.getZ());
        BlockPos portalPos = findNearestPortalIgnoreY(destination, center, 32, 256);

        if (portalPos == null) {
            double x = destination.getSharedSpawnPos().getX() + 0.5;
            double y = destination.getSharedSpawnPos().getY() + 2;
            double z = destination.getSharedSpawnPos().getZ() + 0.5;
            return new PortalInfo(new Vec3(x, y, z), probe.getDeltaMovement(), probe.getYRot(), probe.getXRot());
        }

        Vec3 pos = Vec3.atCenterOf(portalPos);
        return new PortalInfo(pos, probe.getDeltaMovement(), probe.getYRot(), probe.getXRot());
    }

    private static BlockPos findNearestPortalIgnoreY(ServerLevel level, BlockPos center, int radiusXZ, int maxYDiff) {
        Block portalBlock = ModBlocks.STEAMWORKS_REALM_PORTAL;
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();

        int minY = Math.max(level.getMinBuildHeight(), center.getY() - maxYDiff);
        int maxY = Math.min(level.getMaxBuildHeight(), center.getY() + maxYDiff);

        for (int x = -radiusXZ; x <= radiusXZ; x++) {
            for (int z = -radiusXZ; z <= radiusXZ; z++) {
                for (int y = minY; y <= maxY; y++) {
                    mutable.set(center.getX() + x, y, center.getZ() + z);
                    if (level.getBlockState(mutable).is(portalBlock))
                        return mutable.immutable();
                }
            }
        }
        return null;
    }

    private boolean canPortalReplaceBlock(BlockPos.MutableBlockPos pos) {
        BlockState blockstate = this.level.getBlockState(pos);
        return blockstate.canBeReplaced() && blockstate.getFluidState().isEmpty();
    }

    public void savePortalData(CompoundTag tag) {
        tag.putInt("PortalX", entityEnterPos.getX());
        tag.putInt("PortalY", entityEnterPos.getY());
        tag.putInt("PortalZ", entityEnterPos.getZ());
        tag.putString("Level", level.dimension().location().toString());
    }

    public static ModTeleporter loadPortalData(ServerLevel server, CompoundTag tag) {
        int x = tag.getInt("PortalX");
        int y = tag.getInt("PortalY");
        int z = tag.getInt("PortalZ");
        return new ModTeleporter(server, new BlockPos(x, y, z));
    }
}
