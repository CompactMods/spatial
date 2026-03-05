package dev.compactmods.spatial.blocks.requirements;

import dev.compactmods.spatial.blocks.context.BlockContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public record BlockStatePredicateRequirement(
        Predicate<BlockPos> requiredPositions, BlockStatePredicate predicate
) implements BlockRequirement {
    @Override
    public Result test(BlockContext ctx) {
        var failed = ctx.blockPositions()
                .filter(requiredPositions)
                .filter(p -> {
                    final var state = ctx.getBlockState(p);
                    boolean passed = predicate.test(state);
                    return !passed;
                })
                .collect(Collectors.toUnmodifiableSet());

        if(failed.isEmpty())
            return Result.fromSuccess();

        Set<String> failedBlockPositions = new HashSet<>();
        failed.forEach(pos -> {
            failedBlockPositions.add("State did not match predicate: " + pos.toShortString());
        });

        final var res = Result.fromFailure(failedBlockPositions);
        res.data().put("failedBlocks", failed);
        return res;
    }
}
