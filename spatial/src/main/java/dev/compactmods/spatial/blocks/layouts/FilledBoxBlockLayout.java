package dev.compactmods.spatial.blocks.layouts;

import dev.compactmods.spatial.blocks.requirements.BlockStatePredicateRequirement;
import dev.compactmods.spatial.blocks.requirements.BlockRequirement;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.function.Consumer;

public record FilledBoxBlockLayout(BoundingBox bounds, BlockStatePredicate palette) implements BlockLayout {

    @Override
    public void addRequirements(Consumer<BlockRequirement> requirements) {
        requirements.accept(new BlockStatePredicateRequirement(bounds::isInside, palette));
    }

}
