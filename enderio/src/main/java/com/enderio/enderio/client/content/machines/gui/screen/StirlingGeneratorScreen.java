package com.enderio.enderio.client.content.machines.gui.screen;

import com.enderio.core.common.util.TooltipUtil;
import com.enderio.enderio.EnderIO;
import com.enderio.enderio.client.content.machines.gui.screen.base.MachineScreen;
import com.enderio.enderio.client.content.machines.gui.widget.ActivityWidget;
import com.enderio.enderio.client.content.machines.gui.widget.NewCapacitorEnergyWidget;
import com.enderio.enderio.client.foundation.widgets.NewProgressWidget;
import com.enderio.enderio.client.foundation.widgets.ProgressWidget;
import com.enderio.enderio.client.foundation.widgets.RedstoneControlPickerWidget;
import com.enderio.enderio.content.machines.MachinesLang;
import com.enderio.enderio.content.machines.stirling_generator.StirlingGeneratorMenu;
import com.enderio.enderio.foundation.lang.EIOCommonLang;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.world.entity.player.Inventory;

import java.text.DecimalFormat;

public class StirlingGeneratorScreen extends MachineScreen<StirlingGeneratorMenu> {
    private static final DecimalFormat FORMAT = new DecimalFormat("0.00");
    public static final Identifier BG_TEXTURE = EnderIO.id("textures/gui/screen/stirling_generator.png");
    private static final Identifier PROGRESS_SPRITE = EnderIO.id("screen/stirling_generator/burn_progress");
    private static final int WIDTH = 176;
    private static final int HEIGHT = 186;

    public StirlingGeneratorScreen(StirlingGeneratorMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, WIDTH, HEIGHT);

        shouldRenderLabels = true;

        titleLabelY = 6 + 2;
        inventoryLabelY = 94;
    }

    @Override
    protected void init() {
        super.init();
        centerAlignTitleLabelX();

        addRenderableOnly(new ProgressWidget.BottomUp(BG_TEXTURE, menu::getBurnProgress, getLeftPos() + 80,
                getTopPos() + 52, 14, 14, 176, 0));

        addRenderableOnly(new NewCapacitorEnergyWidget(7 + leftPos, 6 + topPos, menu::getEnergyStorage, menu::isCapacitorInstalled));

        addRenderableWidget(new RedstoneControlPickerWidget(leftPos + imageWidth - 6 - 16, topPos + 6,
                menu::getRedstoneControl, menu::setRedstoneControl, EIOCommonLang.REDSTONE_MODE));

        addRenderableWidget(new ActivityWidget(leftPos + 153, topPos + 68, menu::getMachineStates, true));

        var overlay = addIOConfigOverlay(1, leftPos + 7, topPos + 83, 162, 76);
        addIOConfigButton(leftPos + imageWidth - 6 - 16, topPos + 24, overlay);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        graphics.blit(RenderPipelines.GUI_TEXTURED, BG_TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractLabels(graphics, mouseX, mouseY);
        float genRate = menu.getBlockEntity().getGenerationRate();
        float efficiency = menu.getBlockEntity().getFuelEfficiency();
        MutableComponent gen = TooltipUtil.withArgs(MachinesLang.GENERATING, FORMAT.format(genRate));
        MutableComponent eff = TooltipUtil.withArgs(MachinesLang.FUEL_EFFICIENCY, (int) efficiency);
        graphics.text(font, gen, imageWidth / 2 - font.width(gen.getString()) / 2, 68, CommonColors.DARK_GRAY, false);
        if (menu.getBlockEntity().isCapacitorInstalled()) {
            graphics.text(font, eff, imageWidth / 2 - font.width(eff.getString()) / 2, 68 + font.lineHeight + 2,
                CommonColors.DARK_GRAY, false);
        }
    }
}
