package dev.compactmods.spatial.blocks.context;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.stream.Stream;

public interface BoundedBlockContext extends BlockContext {

    BoundingBox bounds();

    @Override
    default Stream<BlockPos> blockPositions() {
        return BlockPos.betweenClosedStream(bounds());
    }
}
