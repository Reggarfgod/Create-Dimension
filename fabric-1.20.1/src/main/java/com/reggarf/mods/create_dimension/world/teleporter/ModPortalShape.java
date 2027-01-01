package com.reggarf.mods.create_dimension.world.teleporter;

import com.reggarf.mods.create_dimension.registry.ModBlocks;
import com.simibubi.create.AllBlocks;
import net.minecraft.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.function.Predicate;

public class ModPortalShape {
    private static final BlockBehaviour.StatePredicate FRAME = (state, level, pos) ->
            state.getBlock() == AllBlocks.RAILWAY_CASING.get();
    private final LevelAccessor level;
    private final Direction.Axis axis;
    private final Direction rightDir;
    private int numPortalBlocks;
    @Nullable
    private BlockPos bottomLeft;
    private int height;
    private final int width;

    public static Optional<ModPortalShape> findEmptyPortalShape(LevelAccessor level, BlockPos pos, Direction.Axis axis) {
        return findPortalShape(level, pos, shape -> shape.isValid() && shape.numPortalBlocks == 0, axis);
    }

    public static Optional<ModPortalShape> findPortalShape(LevelAccessor level, BlockPos pos, Predicate<ModPortalShape> predicate, Direction.Axis axis) {
        Optional<ModPortalShape> optional = Optional.of(new ModPortalShape(level, pos, axis)).filter(predicate);
        if (optional.isPresent()) {
            return optional;
        } else {
            Direction.Axis otherAxis = axis == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
            return Optional.of(new ModPortalShape(level, pos, otherAxis)).filter(predicate);
        }
    }

    public ModPortalShape(LevelAccessor level, BlockPos pos, Direction.Axis axis) {
        this.level = level;
        this.axis = axis;
        this.rightDir = axis == Direction.Axis.X ? Direction.WEST : Direction.SOUTH;
        this.bottomLeft = this.calculateBottomLeft(pos);
        if (this.bottomLeft == null) {
            this.bottomLeft = pos;
            this.width = 1;
            this.height = 1;
        } else {
            this.width = this.calculateWidth();
            if (this.width > 0) {
                this.height = this.calculateHeight();
            }
        }
    }

    @Nullable
    private BlockPos calculateBottomLeft(BlockPos pos) {
        for (int i = Math.max(this.level.getMinBuildHeight(), pos.getY() - 21); pos.getY() > i && isEmpty(this.level.getBlockState(pos.below())); pos = pos.below()) {
        }
        Direction direction = this.rightDir.getOpposite();
        int j = this.getDistanceUntilEdgeAboveFrame(pos, direction) - 1;
        return j < 0 ? null : pos.relative(direction, j);
    }

    private int calculateWidth() {
        int i = this.getDistanceUntilEdgeAboveFrame(this.bottomLeft, this.rightDir);
        return i >= 2 && i <= 21 ? i : 0;
    }

    private int getDistanceUntilEdgeAboveFrame(BlockPos pos, Direction direction) {
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        for (int i = 0; i <= 21; ++i) {
            mutable.set(pos).move(direction, i);
            BlockState blockstate = this.level.getBlockState(mutable);
            if (!isEmpty(blockstate)) {
                if (FRAME.test(blockstate, this.level, mutable)) {
                    return i;
                }
                break;
            }
            BlockState below = this.level.getBlockState(mutable.move(Direction.DOWN));
            if (!FRAME.test(below, this.level, mutable)) {
                break;
            }
        }
        return 0;
    }

    private int calculateHeight() {
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        int i = this.getDistanceUntilTop(mutable);
        return i >= 3 && i <= 21 && this.hasTopFrame(mutable, i) ? i : 0;
    }

    private boolean hasTopFrame(BlockPos.MutableBlockPos mutable, int height) {
        for (int i = 0; i < this.width; ++i) {
            BlockPos.MutableBlockPos check = mutable.set(this.bottomLeft).move(Direction.UP, height).move(this.rightDir, i);
            if (!FRAME.test(this.level.getBlockState(check), this.level, check)) {
                return false;
            }
        }
        return true;
    }

    private int getDistanceUntilTop(BlockPos.MutableBlockPos mutable) {
        for (int i = 0; i < 21; ++i) {
            mutable.set(this.bottomLeft).move(Direction.UP, i).move(this.rightDir, -1);
            if (!FRAME.test(this.level.getBlockState(mutable), this.level, mutable)) {
                return i;
            }
            mutable.set(this.bottomLeft).move(Direction.UP, i).move(this.rightDir, this.width);
            if (!FRAME.test(this.level.getBlockState(mutable), this.level, mutable)) {
                return i;
            }
            for (int j = 0; j < this.width; ++j) {
                mutable.set(this.bottomLeft).move(Direction.UP, i).move(this.rightDir, j);
                BlockState blockstate = this.level.getBlockState(mutable);
                if (!isEmpty(blockstate)) {
                    return i;
                }
                if (blockstate.getBlock() == ModBlocks.STEAMWORKS_REALM_PORTAL) {
                    ++this.numPortalBlocks;
                }
            }
        }
        return 21;
    }

    private static boolean isEmpty(BlockState state) {
        return state.isAir() || state.getBlock() == ModBlocks.STEAMWORKS_REALM_PORTAL;
    }

    public boolean isValid() {
        return this.bottomLeft != null && this.width >= 2 && this.width <= 21 && this.height >= 3 && this.height <= 21;
    }

    public void createPortalBlocks() {
        BlockState blockstate = ModBlocks.STEAMWORKS_REALM_PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS, this.axis);
        BlockPos.betweenClosed(this.bottomLeft, this.bottomLeft.relative(Direction.UP, this.height - 1).relative(this.rightDir, this.width - 1)).forEach(p -> {
            this.level.setBlock(p, blockstate, 18);
            if (this.level instanceof ServerLevel serverLevel && ModTeleporter.poi != null) {
                serverLevel.getPoiManager().add(p, ModTeleporter.poi);
            }
        });
    }

    public boolean isComplete() {
        return this.isValid() && this.numPortalBlocks == this.width * this.height;
    }

    public static Vec3 getRelativePosition(BlockUtil.FoundRectangle rect, Direction.Axis axis, Vec3 pos, EntityDimensions dimensions) {
        double d0 = (double) rect.axis1Size - (double) dimensions.width;
        double d1 = (double) rect.axis2Size - (double) dimensions.height;
        BlockPos blockpos = rect.minCorner;
        double d2;
        if (d0 > 0.0D) {
            float f = (float) blockpos.get(axis) + dimensions.width / 2.0F;
            d2 = Mth.clamp(Mth.inverseLerp(pos.get(axis) - (double) f, 0.0D, d0), 0.0D, 1.0D);
        } else {
            d2 = 0.5D;
        }
        double d4;
        if (d1 > 0.0D) {
            Direction.Axis yAxis = Direction.Axis.Y;
            d4 = Mth.clamp(Mth.inverseLerp(pos.get(yAxis) - (double) blockpos.get(yAxis), 0.0D, d1), 0.0D, 1.0D);
        } else {
            d4 = 0.0D;
        }
        Direction.Axis otherAxis = axis == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
        double d3 = pos.get(otherAxis) - ((double) blockpos.get(otherAxis) + 0.5D);
        return new Vec3(d2, d4, d3);
    }

    public static PortalInfo createPortalInfo(ServerLevel level, BlockUtil.FoundRectangle rect, Direction.Axis axis, Vec3 relativePos, Entity entity, Vec3 speed, float yRot, float xRot) {
        BlockPos blockpos = rect.minCorner;
        BlockState blockstate = level.getBlockState(blockpos);
        Direction.Axis portalAxis = blockstate.getOptionalValue(BlockStateProperties.HORIZONTAL_AXIS).orElse(Direction.Axis.X);
        double d0 = (double) rect.axis1Size;
        double d1 = (double) rect.axis2Size;
        EntityDimensions dimensions = entity.getDimensions(entity.getPose());
        int rot = axis == portalAxis ? 0 : 90;
        Vec3 newSpeed = axis == portalAxis ? speed : new Vec3(speed.z, speed.y, -speed.x);
        double d2 = (double) dimensions.width / 2.0D + (d0 - (double) dimensions.width) * relativePos.x();
        double d3 = (d1 - (double) dimensions.height) * relativePos.y();
        double d4 = 0.5D + relativePos.z();
        boolean isX = portalAxis == Direction.Axis.X;
        Vec3 target = new Vec3((double) blockpos.getX() + (isX ? d2 : d4), (double) blockpos.getY() + d3, (double) blockpos.getZ() + (isX ? d4 : d2));
        Vec3 safeTarget = findCollisionFreePosition(target, level, entity, dimensions);
        return new PortalInfo(safeTarget, newSpeed, yRot + (float) rot, xRot);
    }

    private static Vec3 findCollisionFreePosition(Vec3 pos, ServerLevel level, Entity entity, EntityDimensions dimensions) {
        if (!(dimensions.width > 4.0F) && !(dimensions.height > 4.0F)) {
            double halfH = (double) dimensions.height / 2.0D;
            Vec3 center = pos.add(0.0D, halfH, 0.0D);
            VoxelShape voxelshape = Shapes.create(AABB.ofSize(center, (double) dimensions.width, 0.0D, (double) dimensions.width).expandTowards(0.0D, 1.0D, 0.0D).inflate(1.0E-6D));
            Optional<Vec3> optional = level.findFreePosition(entity, voxelshape, center, (double) dimensions.width, (double) dimensions.height, (double) dimensions.width);
            return optional.map(p -> p.subtract(0.0D, halfH, 0.0D)).orElse(pos);
        } else {
            return pos;
        }
    }
}
