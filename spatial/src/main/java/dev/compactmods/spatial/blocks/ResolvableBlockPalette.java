package dev.compactmods.spatial.blocks;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Set;
import java.util.function.Predicate;

public interface ResolvableBlockPalette extends Predicate<BlockState> {
    Set<BlockState> resolve(HolderLookup.RegistryLookup<Block> blockRegistry);
}
