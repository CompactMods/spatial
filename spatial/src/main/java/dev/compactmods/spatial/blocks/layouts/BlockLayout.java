package dev.compactmods.spatial.blocks.layouts;

import dev.compactmods.spatial.blocks.requirements.BlockRequirement;

import java.util.function.Consumer;

public interface BlockLayout {

    void addRequirements(Consumer<BlockRequirement> requirements);

}
