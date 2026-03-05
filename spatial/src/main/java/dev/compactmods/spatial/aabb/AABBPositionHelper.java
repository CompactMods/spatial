package dev.compactmods.spatial.aabb;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction8;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import java.util.stream.Stream;

public record AABBPositionHelper(AABB boundaries) {

    @NotNull
    public Stream<BlockPos> blocks() {
        return BlockPos.betweenClosedStream(boundaries.contract(1, 1, 1));
    }

    public Vector3dc center() {
        return new Vector3d(boundaries.getCenter().toVector3f());
    }

    public Vector3dc planarLocation(Direction8 direction, double y) {
        final var center = boundaries.getCenter();
        Vector3d point = new Vector3d(0, y, 0);
        int stepX = direction.getStepX();
        int stepZ = direction.getStepZ();

        switch (stepX) {
            case -1 -> point.x = boundaries.minX;
            case 0 -> point.x = center.x;
            case 1 -> point.x = boundaries.maxX;
        }

        switch (stepZ) {
            case -1 -> point.z = boundaries.minZ;
            case 0 -> point.z = center.z;
            case 1 -> point.z = boundaries.maxZ;
        }

        return point;
    }

    public double axisLength(Direction.Axis axis) {
        // pick X Y or Z size from directional AXIS
        // offset = AXIS --> BOUNDARY SIZE
        return axis.choose(boundaries.getXsize(), boundaries.getYsize(), boundaries.getZsize());
    }

    public double centerToEdgeLength(Direction direction) {
        var axisSize = axisLength(direction.getAxis());

        // Half the axis size so we measure center to edge
        return axisSize / 2d;
    }
}
