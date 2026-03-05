package dev.compactmods.spatial.bounds;

import dev.compactmods.spatial.aabb.AABBPositionHelper;
import dev.compactmods.spatial.vector.VectorUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction8;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import java.util.stream.Stream;

/*
 * On a three-dimensional box, with points:
 * ---------------------
 *  1      2
 *   ┌─────┐
 *   │ 3   │ 4
 *   │  ┌─────┐
 *  5│  │ 6│  │
 *   └──│──┘  │
 *     7│    8│
 *      └─────┘
 * ---------------------
 * CONSIDER:
 *  ┌──────┐
 *  │nw  sw│
 *  │ne  se│
 *  └──────┘
 *  ---------------------
 *  Examples:
 *  1 = UPPER NW,
 *  4 = UPPER SE,
 *  6 = LOWER SW,
 *  7 = LOWER NE
 */

public enum BoundingBoxLocation {

    UPPER_NORTH_WEST(Direction.AxisDirection.POSITIVE, Direction8.NORTH_WEST),
    UPPER_SOUTH_WEST(Direction.AxisDirection.POSITIVE, Direction8.SOUTH_WEST),
    UPPER_NORTH_EAST(Direction.AxisDirection.POSITIVE, Direction8.NORTH_EAST),
    UPPER_SOUTH_EAST(Direction.AxisDirection.POSITIVE, Direction8.SOUTH_EAST),

    UPPER_NORTH(Direction.AxisDirection.POSITIVE, Direction8.NORTH),
    UPPER_SOUTH(Direction.AxisDirection.POSITIVE, Direction8.SOUTH),
    UPPER_WEST(Direction.AxisDirection.POSITIVE, Direction8.WEST),
    UPPER_EAST(Direction.AxisDirection.POSITIVE, Direction8.EAST),

    CENTER(null, null),
    NORTH(null, Direction8.NORTH),
    SOUTH(null, Direction8.SOUTH),
    WEST(null, Direction8.WEST),
    EAST(null, Direction8.EAST),
    UP(Direction.AxisDirection.POSITIVE, null),
    DOWN(Direction.AxisDirection.NEGATIVE, null),

    CENTER_NORTH_WEST(null, Direction8.NORTH_WEST),
    CENTER_SOUTH_WEST(null, Direction8.SOUTH_WEST),
    CENTER_NORTH_EAST(null, Direction8.NORTH_EAST),
    CENTER_SOUTH_EAST(null, Direction8.SOUTH_EAST),

    LOWER_NORTH_WEST(Direction.AxisDirection.NEGATIVE, Direction8.NORTH_WEST),
    LOWER_SOUTH_WEST(Direction.AxisDirection.NEGATIVE, Direction8.SOUTH_WEST),
    LOWER_NORTH_EAST(Direction.AxisDirection.NEGATIVE, Direction8.NORTH_EAST),
    LOWER_SOUTH_EAST(Direction.AxisDirection.NEGATIVE, Direction8.SOUTH_EAST),

    LOWER_NORTH(Direction.AxisDirection.NEGATIVE, Direction8.NORTH),
    LOWER_SOUTH(Direction.AxisDirection.NEGATIVE, Direction8.SOUTH),
    LOWER_WEST(Direction.AxisDirection.NEGATIVE, Direction8.WEST),
    LOWER_EAST(Direction.AxisDirection.NEGATIVE, Direction8.EAST);

    private final @Nullable Direction.AxisDirection topBottomCenter;
    private final @Nullable Direction8 cardinal;

    BoundingBoxLocation(@Nullable Direction.AxisDirection topBottomCenter, @Nullable Direction8 cardinal) {
        this.topBottomCenter = topBottomCenter;
        this.cardinal = cardinal;
    }

    public static Stream<BoundingBoxLocation> compass() {
        Stream.Builder<BoundingBoxLocation> stream = Stream.builder();
        stream.add(BoundingBoxLocation.NORTH);
        stream.add(BoundingBoxLocation.SOUTH);
        stream.add(BoundingBoxLocation.WEST);
        stream.add(BoundingBoxLocation.EAST);
        return stream.build();
    }

    public static Stream<BoundingBoxLocation> corners() {
        Stream.Builder<BoundingBoxLocation> stream = Stream.builder();
        stream.add(BoundingBoxLocation.UPPER_NORTH_WEST);
        stream.add(BoundingBoxLocation.UPPER_NORTH_EAST);
        stream.add(BoundingBoxLocation.UPPER_SOUTH_WEST);
        stream.add(BoundingBoxLocation.UPPER_SOUTH_EAST);

        stream.add(BoundingBoxLocation.LOWER_NORTH_WEST);
        stream.add(BoundingBoxLocation.LOWER_NORTH_EAST);
        stream.add(BoundingBoxLocation.LOWER_SOUTH_WEST);
        stream.add(BoundingBoxLocation.LOWER_SOUTH_EAST);
        return stream.build();
    }

    public static Stream<Computed> corners(AABB bounds) {
        return corners().map(bbl -> bbl.compute(bounds));
    }

    public Computed compute(AABB boundaries) {
        return new Computed(computePoint(boundaries),
                computeBlockPosition(boundaries));
    }

    public Vector3dc computePoint(AABB boundaries) {
        // these are the calculated max corner boundaries
        final var helper = new AABBPositionHelper(boundaries);
        final var center = boundaries.getCenter();
        Vector3d point = new Vector3d();

        if (this.cardinal != null) {
            point.set(helper.planarLocation(this.cardinal, center.y));
        } else {
            point.set(center.toVector3f());
        }

        // Y - Top, Bottom, or Center?
        switch (this.topBottomCenter) {
            case POSITIVE -> point.y = boundaries.maxY;
            case NEGATIVE -> point.y = boundaries.minY;
            case null -> {
            }
        }

        return point;
    }

    public BlockPos computeBlockPosition(AABB boundaries) {
        // Pushes AABBs with partial decimals up a block to include them
        // maxY 5.5 --> 6.0
        final var upperBound = new Vector3d(boundaries.getMaxPosition()
                .toVector3f()
                .ceil());

        final var expandedBounds = BoundingBox.fromCorners(
                BlockPos.containing(boundaries.getMinPosition()),
                BlockPos.containing(VectorUtils.convert3d(upperBound))
        );

        final var expandedAABB = AABB.of(expandedBounds).contract(1, 1, 1);
        final var point = computePoint(expandedAABB);

        var asBP = BlockPos
                .containing(VectorUtils.convert3d(point))
                .mutable();

        asBP.clamp(Direction.Axis.X, Mth.floor(expandedAABB.minX), Mth.floor(expandedAABB.maxX - 1));
        asBP.clamp(Direction.Axis.Y, Mth.floor(expandedAABB.minY), Mth.floor(expandedAABB.maxY - 1));
        asBP.clamp(Direction.Axis.Z, Mth.floor(expandedAABB.minZ), Mth.floor(expandedAABB.maxZ - 1));
        return asBP.immutable();
    }


    public record Computed(Vector3dc vector3d, BlockPos blockPosition) {

    }
}
