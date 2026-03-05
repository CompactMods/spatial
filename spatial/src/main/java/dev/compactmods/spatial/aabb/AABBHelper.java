package dev.compactmods.spatial.aabb;

import dev.compactmods.spatial.vector.VectorUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2d;
import org.joml.Vector2dc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import java.util.stream.Stream;

public abstract class AABBHelper {

    public static Vector3dc sizeOf(AABB aabb) {
        return new Vector3d(aabb.getXsize(), aabb.getYsize(), aabb.getZsize());
    }

    public static AABB zeroOriginSized(double size) {
        return AABB.ofSize(Vec3.ZERO, size, size, size);
    }

    public static AABB zeroOriginSized(Vector3dc size) {
        return AABB.ofSize(Vec3.ZERO, size.x(), size.y(), size.z());
    }

    public static AABB fullWidthSlice(AABB original, int yStart, int height) {
        final var size = sizeOf(original);
        return AABB.ofSize(Vec3.ZERO.add(0, yStart, 0), size.x(), height, size.z());
    }

    public static boolean fitsInside(AABB aabb, Vec3 dimensions) {
        return fitsInside(aabb, VectorUtils.convert3d(dimensions));
    }

    public static boolean fitsInside(AABB aabb, Vector3dc dimensions) {
        return dimensions.x() <= aabb.getXsize() &&
                dimensions.y() <= aabb.getYsize() &&
                dimensions.z() <= aabb.getZsize();
    }

    public static boolean fitsInside(AABB outer, AABB inner) {
        if (!fitsInside(inner, sizeOf(outer))) return false;
        return outer.contains(inner.getMinPosition()) &&
                outer.contains(inner.getMaxPosition());
    }

    public static Stream<BlockPos> blocksInside(AABB bounds) {
        return BlockPos.betweenClosedStream(bounds.contract(1, 1, 1));
    }

    public static Vector3dc minCorner(AABB aabb) {
        return VectorUtils.convert3d(aabb.getMinPosition());
    }

    public static ChunkPos minCornerChunk(AABB aabb) {
        var mn = BlockPos.containing(aabb.minX, aabb.minY, aabb.minZ);
        return new ChunkPos(mn);
    }

    public static Vector3dc maxCorner(AABB aabb) {
        return VectorUtils.convert3d(aabb.getMaxPosition());
    }

    public static ChunkPos maxCornerChunk(AABB aabb) {
        var mx = BlockPos.containing(aabb.maxX, aabb.maxY, aabb.maxZ);
        return new ChunkPos(mx);
    }

    public static Stream<ChunkPos> chunkPositions(AABB aabb) {
        return ChunkPos.rangeClosed(minCornerChunk(aabb), maxCornerChunk(aabb));
    }

    public static String toString(AABB aabb) {
        return "%s,%s,%s".formatted(aabb.getXsize(), aabb.getYsize(), aabb.getZsize());
    }

    //region Deprecated
    @Deprecated
    public static AABB alignFloor(AABB source, AABB within) {
        return AABBAligner.floor(source, within);
    }

    @Deprecated
    public static AABB alignFloor(AABB source, double targetY) {
        return AABBAligner.floor(source, targetY);
    }
    //endregion
}