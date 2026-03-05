package dev.compactmods.spatial.blocks.filters;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Predicate;

public class EmptyBlockFilter implements Predicate<BlockState> {

    public static final EmptyBlockFilter INSTANCE = new EmptyBlockFilter();

    @Override
    public boolean test(BlockState state) {
        return state.isAir() || state.is(Blocks.AIR) || state.is(BlockTags.AIR);
    }
}
