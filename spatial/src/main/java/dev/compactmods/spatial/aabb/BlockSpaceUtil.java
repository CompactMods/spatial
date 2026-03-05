package dev.compactmods.spatial.aabb;

import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class BlockSpaceUtil {

    public static AABB getPlanarNormal(Direction direction) {
        if (direction.getAxis().isHorizontal())
            return getPlanarNormal(Direction.UP, direction.getCounterClockWise());
        else
            return getPlanarNormal(direction == Direction.UP ? Direction.SOUTH : Direction.NORTH,
                    direction.getClockWise(Direction.Axis.Z));
    }

    public static AABB getPlanarNormal(Direction up, Direction right) {
        Vec3i rightNorm = right.getNormal();
        Vec3i upNorm = up.getNormal();

        return AABB.ofSize(Vec3.ZERO, rightNorm.getX() + upNorm.getX(),
                rightNorm.getY() + upNorm.getY(),
                rightNorm.getZ() + upNorm.getZ());
    }
}
