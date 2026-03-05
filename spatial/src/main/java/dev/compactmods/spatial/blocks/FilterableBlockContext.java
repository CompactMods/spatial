package dev.compactmods.spatial.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Predicate;
import java.util.stream.Stream;

public interface FilterableBlockContext {
    Stream<BlockPos> matchingState(Predicate<BlockState> filter);
}
