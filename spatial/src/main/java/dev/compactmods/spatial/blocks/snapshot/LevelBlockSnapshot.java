package dev.compactmods.spatial.blocks.snapshot;

import dev.compactmods.spatial.blocks.FilterableBlockContext;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

import java.lang.ref.WeakReference;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class LevelBlockSnapshot implements AutoCloseable, FilterableBlockContext {

    private final WeakReference<LevelReader> levelReader;
    private final Long2ObjectOpenHashMap<CompoundTag> nbt;
    private final BlockStateMapper stateMapping;

    private LevelBlockSnapshot(LevelReader levelReader) {
        this.levelReader = new WeakReference<>(levelReader);
        this.stateMapping = new BlockStateMapper();
        this.nbt = new Long2ObjectOpenHashMap<>();
        this.nbt.defaultReturnValue(null);
    }

    public static LevelBlockSnapshot from(LevelReader reader, AABB region) {
        final var inst = new LevelBlockSnapshot(reader);
        BlockPos.betweenClosedStream(region)
                .forEach(inst::collectBlockSnapshot);
        return inst;
    }

    public static LevelBlockSnapshot from(LevelReader reader, BoundingBox region) {
        final var inst = new LevelBlockSnapshot(reader);
        BlockPos.betweenClosedStream(region)
                .forEach(inst::collectBlockSnapshot);
        return inst;
    }

    public Stream<BlockPos> positions() {
        return stateMapping.matchingPositions(s -> true);
    }

    public Stream<BlockPos> matchingState(Predicate<BlockState> filter) {
        return stateMapping.matchingPositions(filter);
    }

    private void collectBlockSnapshot(BlockPos blockPos) {
        final var reader = levelReader.get();
        if (reader == null)
            return;

        final var state = reader.getBlockState(blockPos);
        if(state.isEmpty())
            return;

        stateMapping.register(blockPos, state);

        if (state.hasBlockEntity() && reader.getBlockEntity(blockPos) instanceof BlockEntity entity) {
            final var data = entity.saveWithId(reader.registryAccess());
            nbt.put(blockPos.asLong(), data);
        }
    }

    @Override
    public void close() {
        levelReader.clear();
        nbt.clear();
    }

    public BlockState getBlockState(BlockPos pos) {
        return stateMapping.getBlockState(pos).orElse(Blocks.AIR.defaultBlockState());
    }

    public Optional<CompoundTag> getBlockEntityData(BlockPos pos) {
        final var nbt = this.nbt.get(pos.asLong());
        return Optional.ofNullable(nbt);
    }
}
