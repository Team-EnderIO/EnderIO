package com.enderio.core.client.item;

import com.enderio.core.common.energy.ItemStackEnergy;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.IItemDecorator;

public class EnergyBarDecorator implements IItemDecorator {
    public static final EnergyBarDecorator INSTANCE = new EnergyBarDecorator();

    public static final int BAR_COLOR = 0xFF5CDBD5;

    @Override
    public void extractMainDecorations(GuiGraphicsExtractor graphics, Font font, ItemStack stack, int x, int y) {
        // Hide bar if no energy to hold
        int maxEnergyStored = ItemStackEnergy.getMaxEnergyStored(stack);
        if (maxEnergyStored <= 0) {
            return;
        }

        int energyStored = ItemStackEnergy.getEnergyStored(stack);

        // Determine fill ratio
        float fillRatio = energyStored / (float) maxEnergyStored;

        // Render the bar overlay
        ItemBarRenderer.extractBar(graphics, fillRatio, x, y, BAR_COLOR);
    }
}
