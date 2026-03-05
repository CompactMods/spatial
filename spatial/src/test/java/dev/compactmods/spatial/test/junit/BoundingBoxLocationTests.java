package dev.compactmods.spatial.test.junit;

import com.google.common.collect.Sets;
import dev.compactmods.spatial.bounds.BoundingBoxLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction8;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class BoundingBoxLocationTests {

    final AABB bounds = AABB.ofSize(Vec3.ZERO, 5, 5, 5);
    final BlockPos boundsCenterBlockPos = BlockPos.containing(bounds.getCenter());
    final Vector3dc boundsCenterVec3dc = new Vector3d(bounds.getCenter().toVector3f());

    @Test
    public void maxBoundsCornerChecks() {
        final BlockPos UPPER_BOUND = new BlockPos(2, 4, 2);

        final AABB bounds2 = AABB.encapsulatingFullBlocks(BlockPos.ZERO, UPPER_BOUND);
        final var corners = BoundingBoxLocation.corners(bounds2)
                .map(BoundingBoxLocation.Computed::blockPosition)
                .map(BlockPos::immutable)
                .collect(Collectors.toSet());

        Assertions.assertEquals(3, bounds2.getXsize());
        Assertions.assertEquals(5, bounds2.getYsize());
        Assertions.assertEquals(3, bounds2.getZsize());

        Assertions.assertTrue(corners.contains(UPPER_BOUND));
    }

    @Test
    public void computesCenterPositionsCorrectly() {
        final var center = BoundingBoxLocation.CENTER.compute(bounds);
        Assertions.assertEquals(boundsCenterBlockPos, center.blockPosition());
        Assertions.assertEquals(boundsCenterVec3dc, center.vector3d());
    }

    @Test
    public void computesCompassPositionsCorrectly() {
        final var expected = Direction.stream()
                .filter(d -> d.getAxis().isHorizontal())
                .map(Direction::step)
                .map(step -> step.mul(2.5f))
                .map(step -> new Vector3d(bounds.getCenter().toVector3f().add(step)))
                .collect(Collectors.toSet());

        final var actual = BoundingBoxLocation.compass()
                .map(b -> b.computePoint(bounds))
                .collect(Collectors.toSet());

        final var diff = Sets.difference(expected, actual);
        Assertions.assertEquals(Collections.emptySet(), diff);
    }

    @Test
    public void computesCornerVectorPositionsCorrectly() {
        final var expected = Stream.of(
                        Direction8.NORTH_WEST, Direction8.NORTH_EAST,
                        Direction8.SOUTH_WEST, Direction8.SOUTH_EAST
                )
                .map(dir -> new Vector3d(
                            dir.getStepX() * (bounds.getXsize() / 2),
                            0,
                            dir.getStepZ() * (bounds.getZsize() / 2)))
                // Four corners of the given boundaries
                .flatMap(d -> Stream.of(
                        new Vector3d(d.x, bounds.minY, d.z),
                        new Vector3d(d.x, bounds.maxY, d.z)
                    ))
                .map(step -> new Vector3d(bounds.getCenter().toVector3f()).add(step))
                .collect(Collectors.toSet());

        final var computed1 = BoundingBoxLocation
                .corners(bounds)
                .map(BoundingBoxLocation.Computed::vector3d)
                .collect(Collectors.toSet());

        final var computed2 = BoundingBoxLocation
                .corners()
                .map(c -> c.computePoint(bounds))
                .collect(Collectors.toSet());

        final var diff1 = Sets.difference(computed1, expected);
        final var diff2 = Sets.difference(computed2, expected);

        Assertions.assertEquals(8, computed1.size());
        Assertions.assertEquals(8, computed2.size());

        Assertions.assertEquals(Collections.emptySet(), diff1);
        Assertions.assertEquals(Collections.emptySet(), diff2);
    }

    @Test
    public void computesCornerBlockForImperfectAABBCorrectly() {
        // Max is 2.5d on all axes
        final AABB bounds = AABB.ofSize(Vec3.ZERO, 5, 5, 5);

        final BlockPos expectedCorner = BlockPos.containing(bounds.getMaxPosition());
        final var corners = BoundingBoxLocation.corners(bounds)
                .map(BoundingBoxLocation.Computed::blockPosition)
                .toList();

        Assertions.assertTrue(corners.contains(expectedCorner));
    }

    @Test
    public void computesCornerBlockPositionsCorrectly() {
        final AABB bounds = AABB.encapsulatingFullBlocks(BlockPos.ZERO, new BlockPos(5, 5, 5));
        final var expected = Set.of(
                BlockPos.containing(bounds.maxX - 1, bounds.maxY - 1, bounds.maxZ - 1),
                BlockPos.containing(bounds.minX, bounds.maxY - 1, bounds.maxZ - 1),
                BlockPos.containing(bounds.maxX - 1, bounds.minY, bounds.maxZ - 1),
                BlockPos.containing(bounds.minX, bounds.minY, bounds.maxZ - 1),
                BlockPos.containing(bounds.maxX - 1, bounds.maxY - 1, bounds.minZ),
                BlockPos.containing(bounds.minX, bounds.maxY - 1, bounds.minZ),
                BlockPos.containing(bounds.maxX - 1, bounds.minY, bounds.minZ),
                BlockPos.containing(bounds.minX, bounds.minY, bounds.minZ)
        );

        var computed1 = BoundingBoxLocation
                .corners()
                .map(c -> c.computeBlockPosition(bounds))
                .collect(Collectors.toSet());

        var computed2 = BoundingBoxLocation
                .corners(bounds)
                .map(BoundingBoxLocation.Computed::blockPosition)
                .collect(Collectors.toSet());

        final var diff1 = Sets.difference(computed1, expected);
        final var diff2 = Sets.difference(computed2, expected);

        Assertions.assertEquals(8, computed1.size());
        Assertions.assertEquals(8, computed2.size());

        Assertions.assertEquals(Collections.emptySet(), diff1);
        Assertions.assertEquals(Collections.emptySet(), diff2);
    }
}
