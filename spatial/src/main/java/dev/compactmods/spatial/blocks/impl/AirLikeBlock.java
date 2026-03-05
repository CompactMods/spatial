package dev.compactmods.spatial.blocks.impl;

import dev.compactmods.spatial.blocks.ResolvableBlockPalette;
import dev.compactmods.spatial.blocks.filters.EmptyBlockFilter;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Set;
import java.util.stream.Collectors;

public class AirLikeBlock implements ResolvableBlockPalette {

    @Override
    public Set<BlockState> resolve(HolderLookup.RegistryLookup<Block> blockRegistry) {
        return blockRegistry.listElements()
                .map(block -> block.value().getStateDefinition())
                .flatMap(states -> states.getPossibleStates().stream())
                .filter(EmptyBlockFilter.INSTANCE)
                .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public boolean test(BlockState blockState) {
        return EmptyBlockFilter.INSTANCE.test(blockState);
    }
}
