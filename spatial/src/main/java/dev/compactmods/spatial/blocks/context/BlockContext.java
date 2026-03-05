package dev.compactmods.spatial.blocks.context;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;
import java.util.stream.Stream;

public interface BlockContext {
    boolean isEmpty();

    Stream<BlockPos> blockPositions();

    BlockState getBlockState(BlockPos pos);

    Optional<BlockEntity> getBlockEntity(BlockPos pos);
}
