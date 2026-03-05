package dev.compactmods.spatial.bounds;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.joml.Math;

import java.util.Optional;

@MethodsReturnNonnullByDefault
public class BoundingBoxHelper {

    public static BoundingBox fromAABB(final AABB aabb) {
        BlockPos min = BlockPos.containing(aabb.getMinPosition());
        BlockPos max = BlockPos.containing(aabb.getMaxPosition());
        return BoundingBox.fromCorners(min, max);
    }

    public static BlockPos min(final BoundingBox source) {
        return new BlockPos(source.minX(), source.minY(), source.minZ());
    }

    public static BlockPos max(final BoundingBox source) {
        return new BlockPos(source.maxX(), source.maxY(), source.maxZ());
    }

    public static BoundingBox sliceSingleY(final BoundingBox original, int y) {
        BlockPos min = min(original).mutable().setY(y);
        BlockPos max = max(original).mutable().setY(y + 1);
        return BoundingBox.fromCorners(min, max);
    }

    public static Optional<BoundingBox> intersect(final BoundingBox bounds1, final BoundingBox bounds2) {
        if (!bounds1.intersects(bounds2))
            return Optional.empty();

        int minX = Math.min(bounds1.minX(), bounds2.minX());
        int minY = Math.min(bounds1.minY(), bounds2.minY());
        int minZ = Math.min(bounds1.minZ(), bounds2.minZ());

        int maxX = Math.min(bounds1.maxX(), bounds2.maxX());
        int maxY = Math.min(bounds1.maxY(), bounds2.maxY());
        int maxZ = Math.min(bounds1.maxZ(), bounds2.maxZ());

        final var intersection = new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
        return Optional.of(intersection);
    }
}
