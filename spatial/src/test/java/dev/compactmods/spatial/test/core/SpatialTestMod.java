package dev.compactmods.spatial.test.core;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.testframework.annotation.OnInit;
import net.neoforged.testframework.conf.Feature;
import net.neoforged.testframework.conf.FrameworkConfiguration;
import net.neoforged.testframework.impl.MutableTestFramework;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(SpatialTestMod.MOD_ID)
public class SpatialTestMod {

    public static final String MOD_ID = "spatial";
    private static final Logger LOGS = LogManager.getLogger("spatial");

    public SpatialTestMod(ModContainer container, IEventBus modBus) {
        LOGS.debug("Spatial test mod loaded.");

        final var config = FrameworkConfiguration
                .builder(ResourceLocation.fromNamespaceAndPath(SpatialTestMod.MOD_ID, "tests"))
                .enable(Feature.GAMETEST)
                .enable(Feature.MAGIC_ANNOTATIONS)
                .enable(Feature.SUMMARY_DUMP)
                .build();

        var fw = config.create();
        fw.collectTests(container);
        fw.init(modBus, container);
    }

    @OnInit
    public static void init(MutableTestFramework framework) {
        EmptyTestSizes.register();
    }
}
