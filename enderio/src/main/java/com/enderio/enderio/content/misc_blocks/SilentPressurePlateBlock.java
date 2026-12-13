package com.enderio.enderio.content.misc_blocks;

import com.enderio.enderio.foundation.block.EIOBlockSetType;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.state.properties.BlockSetType;

public class SilentPressurePlateBlock extends PressurePlateBlock {

    public SilentPressurePlateBlock(Properties properties) {
        super(BlockSetType.DEFAULT_WOOD, properties); // TODO 26.4 silent
    }

}
