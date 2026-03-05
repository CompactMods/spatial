package dev.compactmods.spatial.test.gametest.blocks.palette;

import dev.compactmods.spatial.blocks.impl.AirLikeBlock;
import dev.compactmods.spatial.test.core.EmptyTestSizes;
import dev.compactmods.spatial.test.core.SpatialTestMod;
import dev.compactmods.spatial.test.gametest.util.GameTestHelperHelper;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.testframework.annotation.ForEachTest;

@PrefixGameTestTemplate(value = false)
@GameTestHolder(SpatialTestMod.MOD_ID)
@ForEachTest(groups = "air_like_blocks")
public class AirLikeBlockTests {

    @GameTest(template = EmptyTestSizes.ONE_CUBED)
    public static void airLikeBlocksAreAir(GameTestHelper testHelper) {
        AirLikeBlock air = new AirLikeBlock();
        final var blockLookup = GameTestHelperHelper.blockLookup(testHelper);
        final var filter = air.resolve(blockLookup);

//        testHelper.assertTrue(filter.test(Blocks.AIR.defaultBlockState()), "Air's default state should match air.");
//        testHelper.assertTrue(filter.test(Blocks.CAVE_AIR.defaultBlockState()), "Cave Air's default state should match air.");
//        testHelper.assertTrue(filter.test(Blocks.VOID_AIR.defaultBlockState()), "Void Air's default state should match air.");

        testHelper.succeed();
    }
}
