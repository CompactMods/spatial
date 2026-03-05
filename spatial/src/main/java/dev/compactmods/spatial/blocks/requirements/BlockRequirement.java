package dev.compactmods.spatial.blocks.requirements;

import dev.compactmods.spatial.blocks.context.BlockContext;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@FunctionalInterface
public interface BlockRequirement {
    Result test(BlockContext ctx);

    record Result(boolean success, Set<String> failureReasons, Map<String, Object> data) {
        static Result fromSuccess() {
            return new Result(true, Collections.emptySet(), Collections.emptyMap());
        }

        static Result fromFailure(Collection<String> reasons) {
            return new Result(false, Set.copyOf(reasons), new HashMap<>());
        }
    }
}
