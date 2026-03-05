package dev.compactmods.spatial.test.gametest.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;

public class GameTestHelperHelper {

    public static RegistryAccess getRegistryAccess(GameTestHelper helper) {
        return helper.getLevel().registryAccess();
    }

    public static AABB getRelativeBounds(GameTestHelper helper) {
        AABB aabb = helper.getBounds();
        return aabb.move(BlockPos.ZERO.subtract(helper.absolutePos(BlockPos.ZERO)));
    }

    public static HolderLookup.RegistryLookup<Block> blockLookup(GameTestHelper helper) {
        return getRegistryAccess(helper).lookupOrThrow(Registries.BLOCK);
    }
}
