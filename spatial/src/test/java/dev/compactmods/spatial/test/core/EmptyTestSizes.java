package dev.compactmods.spatial.test.core;

import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.neoforged.testframework.annotation.RegisterStructureTemplate;
import net.neoforged.testframework.gametest.StructureTemplateBuilder;

public class EmptyTestSizes {

   public static final String ONE_CUBED = "empty_1_cubed";
   public static final String FIFTEEN_CUBED = "empty_15_cubed";

   @RegisterStructureTemplate(SpatialTestMod.MOD_ID + ":" + ONE_CUBED)
   public static final StructureTemplate empty_1 = StructureTemplateBuilder.empty(1, 1, 1);

   @RegisterStructureTemplate(SpatialTestMod.MOD_ID + ":" + FIFTEEN_CUBED)
   public static final StructureTemplate empty_15 = StructureTemplateBuilder.empty(15, 15, 15);

    public static void register() {

    }
}
