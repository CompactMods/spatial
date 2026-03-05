package dev.compactmods.spatial.test.gametest.blocks.palette;

import com.google.common.collect.Sets;
import cpw.mods.modlauncher.Environment;
import dev.compactmods.spatial.aabb.AABBAligner;
import dev.compactmods.spatial.aabb.AABBHelper;
import dev.compactmods.spatial.aabb.AABBPositionHelper;
import dev.compactmods.spatial.blocks.ResolvableBlockPalette;
import dev.compactmods.spatial.blocks.context.FixedBoxBoundariesBlockContext;
import dev.compactmods.spatial.blocks.layouts.FilledBoxBlockLayout;
import dev.compactmods.spatial.blocks.requirements.BlockRequirement;
import dev.compactmods.spatial.blocks.snapshot.LevelBlockSnapshot;
import dev.compactmods.spatial.bounds.BoundingBoxHelper;
import dev.compactmods.spatial.test.core.EmptyTestSizes;
import dev.compactmods.spatial.test.core.SpatialTestMod;
import dev.compactmods.spatial.test.gametest.util.GameTestHelperHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.predicate.BlockPredicate;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.testframework.annotation.ForEachTest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@PrefixGameTestTemplate(false)
@GameTestHolder(SpatialTestMod.MOD_ID)
@ForEachTest(groups = "block_requirements")
public class BlockRequirementTests {

    @GameTest(template = EmptyTestSizes.FIFTEEN_CUBED, skyAccess = true)
    public static void canTestBlockRequirement(GameTestHelper testHelper) {
        final var testInnerBounds = GameTestHelperHelper.getRelativeBounds(testHelper);
        final var testBounds = BoundingBoxHelper.fromAABB(testInnerBounds);

        var helper = new AABBPositionHelper(testInnerBounds);
        helper.
        final var floor = BoundingBoxHelper.sliceSingleY(testBounds, testBounds.minY());

        // Fill floor with iron blocks
        testHelper.forEveryBlockInStructure(pos -> {
            if(pos.getY() == testBounds.minY())
                testHelper.setBlock(pos.immutable(), Blocks.IRON_BLOCK);
        });

        final var snap1 = LevelBlockSnapshot.from(testHelper.getLevel(), floor);

        try (final var ctx = FixedBoxBoundariesBlockContext
                .create(testHelper.getLevel(), testBounds)) {

            final var filledAreaLayout = new FilledBoxBlockLayout(floor, BlockStatePredicate.forBlock(Blocks.IRON_BLOCK));

            List<BlockRequirement> reqs = new ArrayList<>();
            filledAreaLayout.addRequirements(reqs::add);

            Set<BlockRequirement.Result> succeeded = new HashSet<>();
            Set<BlockRequirement.Result> failed = new HashSet<>();
            for (var req : reqs) {
                final var res = req.test(ctx);
                if (!res.success())
                    failed.add(res);
                else
                    succeeded.add(res);
            }

            testHelper.assertTrue(failed.isEmpty(), "Should have had all requirements passed.");
            if (!failed.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                failed.forEach(req -> {
                    sb.append(System.lineSeparator());
                    req.failureReasons().forEach(reason -> {
                        sb.append(" - ").append(reason).append(System.lineSeparator());
                    });
                });

                testHelper.fail(sb.toString());
            }
        }

        testHelper.succeed();
    }
}
