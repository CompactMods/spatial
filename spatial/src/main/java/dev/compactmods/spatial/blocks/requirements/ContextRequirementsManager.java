package dev.compactmods.spatial.blocks.requirements;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ContextRequirementsManager {

    private final Map<Long, Set<BlockRequirement>> positionBasedBlockRequirements;

    public ContextRequirementsManager() {
        this.positionBasedBlockRequirements = new Long2ObjectOpenHashMap<>();
    }

    public void clear(BlockPos pos) {
        positionBasedBlockRequirements.remove(pos.asLong());
    }

    public void add(BlockPos pos, BlockRequirement requirement) {
        var positionalReqs = positionBasedBlockRequirements
                .computeIfAbsent(pos.asLong(), p -> new HashSet<>());

        positionalReqs.add(requirement);
    }

    public int size() {
        return positionBasedBlockRequirements.size();
    }
}
