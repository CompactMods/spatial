package dev.compactmods.spatial.test.junit.blocks;

import dev.compactmods.spatial.blocks.filters.EmptyBlockFilter;
import dev.compactmods.spatial.blocks.impl.AirLikeBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.testframework.junit.EphemeralTestServerProvider;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.stream.Collectors;

@ExtendWith(EphemeralTestServerProvider.class)
public class EmptyBlockFilterTests {

    @Test
    public void matchesVanillaAirBlocks() {
        final var filter = EmptyBlockFilter.INSTANCE;

        Assertions.assertTrue(filter.test(Blocks.AIR.defaultBlockState()), "Air's default state should match air.");
        Assertions.assertTrue(filter.test(Blocks.CAVE_AIR.defaultBlockState()), "Cave Air's default state should match air.");
        Assertions.assertTrue(filter.test(Blocks.VOID_AIR.defaultBlockState()), "Void Air's default state should match air.");
    }

    @Test
    public void matchesVanillaAirBlockTag(MinecraftServer server) {
        final var filter = new AirLikeBlock();
        final var blockLookup = server.registryAccess().lookupOrThrow(Registries.BLOCK);

        // We expect everything tagged as AIR to match
        final var expectedStates = blockLookup.getOrThrow(BlockTags.AIR)
                .stream()
                .flatMap(block -> block.value().getStateDefinition().getPossibleStates().stream())
                .collect(Collectors.toUnmodifiableSet());

        final var actualStates = filter.resolve(blockLookup);

        Assertions.assertEquals(expectedStates, actualStates);
    }

    @Test
    public void testFilter(MinecraftServer server) {
        final var air = new AirLikeBlock();
        final var registry = server.registryAccess().lookupOrThrow(Registries.BLOCK);
        final var filter = air.resolve(registry);

        Assertions.assertEquals(3, filter.size());
    }

}
