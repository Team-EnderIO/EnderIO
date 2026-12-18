package com.enderio.enderio.client.content.machines.gui.widget;

import com.enderio.core.client.gui.widgets.EIOWidget;
import com.enderio.core.common.util.TooltipUtil;
import com.enderio.enderio.EnderIO;
import com.enderio.enderio.foundation.energy.EnergyStorageInfo;
import com.enderio.enderio.foundation.lang.EIOCommonLang;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.narration.NarrationElementOutput;

import net.minecraft.resources.Identifier;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.function.Supplier;

public class NewEnergyWidget extends EIOWidget {

    protected static final Identifier ENERGY_BAR_FILL_SPRITE = EnderIO.id("widget/energy_bar_fill");

    private final Supplier<EnergyStorageInfo> storageSupplier;

    public NewEnergyWidget(int x, int y, Supplier<EnergyStorageInfo> storageSupplier) {
        super(x, y, 18, 52);
        this.storageSupplier = storageSupplier;
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        // Don't bother if we have no energy capacity, protects from divide by zero's when there's no capacitor.
        EnergyStorageInfo storage = storageSupplier.get();
        if (storage.capacity() <= 0) {
            return;
        }

        // Avoid growing beyond 100%, see GH-1106.
        float filledVolume = Math.min(1.0f, (float)(storage.energy() / (double) storage.capacity()));
        int renderableHeight = (int)(filledVolume * getHeight());
        int hiddenHeight = getHeight() - renderableHeight;

        graphics.blitSprite(GuiPipeline.TEXTURED, ENERGY_BAR_FILL_SPRITE, getWidth(), getHeight(), 0, hiddenHeight, getX(), getY() + hiddenHeight, getWidth(), renderableHeight);

        renderToolTip(graphics);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
    }

    public void renderToolTip(GuiGraphicsExtractor graphics) {
        if (isHovered(graphics.mouseX(), graphics.mouseY())) {
            Minecraft minecraft = Minecraft.getInstance();

            EnergyStorageInfo storage = storageSupplier.get();

            NumberFormat fmt = NumberFormat.getInstance(Locale.ENGLISH);
            graphics.setTooltipForNextFrame(minecraft.font,
                TooltipUtil.withArgs(EIOCommonLang.ENERGY_AMOUNT, fmt.format(storage.energy()) + "/" + fmt.format(
               storage.capacity())), graphics.mouseX(), graphics.mouseY());
        }
    }
}

