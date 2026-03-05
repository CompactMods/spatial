package dev.compactmods.spatial.blocks.context;

import dev.compactmods.spatial.blocks.FilterableBlockContext;
import dev.compactmods.spatial.blocks.filters.EmptyBlockFilter;
import dev.compactmods.spatial.blocks.snapshot.LevelBlockSnapshot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jetbrains.annotations.NotNull;

import java.lang.ref.WeakReference;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

public record FixedBoxBoundariesBlockContext(
        WeakReference<LevelReader> levelReader,
        LevelBlockSnapshot snapshot
) implements BlockContext, FilterableBlockContext, AutoCloseable {

    @NotNull
    public static FixedBoxBoundariesBlockContext create(LevelReader levelReader, BoundingBox bounds) {
        final var ref = new WeakReference<>(levelReader);
        final var snapshot = LevelBlockSnapshot.from(levelReader, bounds);
        return new FixedBoxBoundariesBlockContext(ref, snapshot);
    }

    @Override
    public boolean isEmpty() {
        final var filter = EmptyBlockFilter.INSTANCE.negate();
        return snapshot.matchingState(filter)
                .findAny()
                .isPresent();
    }

    @Override
    public Stream<BlockPos> blockPositions() {
        return snapshot.positions();
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        return snapshot.getBlockState(pos);
    }

    @Override
    public Optional<BlockEntity> getBlockEntity(BlockPos pos) {
        return snapshot.getBlockEntityData(pos).map(data -> {
            final var state = getBlockState(pos);
            if(levelReader.get() instanceof LevelReader reader) {
                final var provider = reader.registryAccess();
                return BlockEntity.loadStatic(pos, state, data, provider);
            } else {
                return null;
            }
        });
    }

    @Override
    public Stream<BlockPos> matchingState(Predicate<BlockState> filter) {
        return snapshot.matchingState(filter);
    }

    @Override
    public void close() {
        levelReader.clear();
    }
}
