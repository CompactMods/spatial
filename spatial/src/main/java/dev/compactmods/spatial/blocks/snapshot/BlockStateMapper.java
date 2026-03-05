package dev.compactmods.spatial.blocks.snapshot;

import it.unimi.dsi.fastutil.ints.Int2ReferenceAVLTreeMap;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongAVLTreeSet;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.IdMapper;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class BlockStateMapper {
    private final StateMapper stateMapping;
    private final LongSet trackingPositions;
    private final Map<Integer, LongSet> idPositionMap;
    private final Long2IntMap positionIdCache;

    public BlockStateMapper() {
        this.stateMapping = new StateMapper();
        this.trackingPositions = new LongOpenHashSet();
        this.idPositionMap = new Int2ReferenceAVLTreeMap<>();
        this.positionIdCache = new Long2IntOpenHashMap();
        this.positionIdCache.defaultReturnValue(-1);
    }

    public Optional<BlockState> getBlockState(BlockPos pos) {
        if (!trackingPositions.contains(pos.asLong()))
            return Optional.empty();

        // Cache and Compute check - compute cache entry and fall back to null if impossible
        int positionStateKey = positionIdCache.computeIfAbsentNullable(pos.asLong(), l -> {
            for (var e : this.idPositionMap.entrySet()) {
                if (e.getValue().contains(l))
                    return e.getKey();
            }

            return null;
        });

        // If state not mapped, empty
        if (positionStateKey == -1)
            return Optional.empty();

        // State mapping as nullable
        final var state = stateMapping.byId(positionStateKey);
        return Optional.ofNullable(state);
    }

    public Stream<BlockPos> matchingPositions(Predicate<BlockState> filter) {
        IntSet matchedStates = new IntArraySet();
        stateMapping.forEach(state -> {
            if (filter.test(state)) {
                int stateID = stateMapping.getId(state);
                matchedStates.add(stateID);
            }
        });

        LongSet matchedPositions = new LongOpenHashSet();
        for (var id : matchedStates) {
            matchedPositions.addAll(this.idPositionMap.get(id));
        }

        return matchedPositions.longStream()
                .mapToObj(BlockPos::of)
                .map(BlockPos::immutable);
    }

    public void register(BlockPos pos, @NotNull BlockState state) {
        final var id = this.stateMapping.register(state);
        this.trackingPositions.add(pos.asLong());

        final var posSet = this.idPositionMap.computeIfAbsent(id, i -> new LongAVLTreeSet());
        posSet.add(pos.asLong());
    }

    private static class StateMapper extends IdMapper<BlockState> {

        public int register(@NotNull BlockState state) {
            var id = this.getId(state);
            if (id == -1) {
                id = this.nextId;
                this.addMapping(state, this.nextId);
            } else {
                this.addMapping(state, id);
            }

            return id;
        }
    }
}
