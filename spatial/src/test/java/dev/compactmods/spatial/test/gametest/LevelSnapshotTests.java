package dev.compactmods.spatial.test.gametest;

import dev.compactmods.spatial.blocks.snapshot.LevelBlockSnapshot;
import dev.compactmods.spatial.test.core.EmptyTestSizes;
import dev.compactmods.spatial.test.core.SpatialTestMod;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.testframework.annotation.ForEachTest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@PrefixGameTestTemplate(value = false)
@GameTestHolder(SpatialTestMod.MOD_ID)
@ForEachTest(groups = "level_snapshots")
public class LevelSnapshotTests {

    private static final Logger LOGS = LogManager.getLogger("spatial");

    @GameTest(template = EmptyTestSizes.FIFTEEN_CUBED)
    public static void checkRandomVector3(GameTestHelper testHelper) {

        var GOLD = new BlockPos(1, 1, 1);
        testHelper.setBlock(GOLD, Blocks.GOLD_BLOCK.defaultBlockState());
        testHelper.setBlock(GOLD.above(3), Blocks.IRON_BLOCK.defaultBlockState());

        try(var snapshot = LevelBlockSnapshot.from(testHelper.getLevel(), testHelper.getBounds())) {
            var matches = snapshot
                    .matchingState(state -> state.is(Blocks.GOLD_BLOCK))
                    .toList();

            testHelper.assertFalse(matches.isEmpty(),  "Gold block did not match.");
            testHelper.assertTrue(
                    matches.getFirst().equals(testHelper.absolutePos(GOLD)),
                    "Gold block matched but position was wrong.");
        }

        testHelper.succeed();
    }
}
