package com.enderio.enderio.content.misc_blocks;

import com.enderio.enderio.foundation.block.EIOBlockSetType;
import net.minecraft.world.level.block.WeightedPressurePlateBlock;
import net.minecraft.world.level.block.state.properties.BlockSetType;

public class SilentWeightedPressurePlateBlock extends WeightedPressurePlateBlock {

    public SilentWeightedPressurePlateBlock(int maxWeight, Properties properties) {
        super(maxWeight, BlockSetType.IRON, properties); // TODO 26.4 silent
    }

}
