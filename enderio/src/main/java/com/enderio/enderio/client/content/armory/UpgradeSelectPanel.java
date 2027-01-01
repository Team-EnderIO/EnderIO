package com.enderio.enderio.client.content.armory;

import com.enderio.enderio.api.armory.upgrades.DarkSteelUpgrade;
import com.enderio.enderio.content.armory.items.DarkSteelUpgradeItem;
import com.enderio.enderio.foundation.network.packets.ServerBoundRemoveUpgradePacket;
import com.mojang.blaze3d.vertex.Tesselator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.core.Holder;
import net.minecraft.util.CommonColors;
import net.neoforged.neoforge.client.gui.widget.ScrollPanel;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.function.Supplier;

public class UpgradeSelectPanel extends ScrollPanel {
    private static final int PANEL_HEIGHT = 20;

    private final Supplier<List<Holder<DarkSteelUpgrade>>> upgrades;
    public boolean active = true;

    public UpgradeSelectPanel(int width, int height, int top, int left, Supplier<List<Holder<DarkSteelUpgrade>>> upgrades) {
        super(Minecraft.getInstance(), width, height, top, left);
        this.upgrades = upgrades;
    }

    @Override
    protected int getScrollAmount() {
        return upgrades.get().size() + 1;
    }

    @Override
    protected int getContentHeight() {
        return upgrades.get().size() * (PANEL_HEIGHT + 1) + 1;
    }

    @Override
    protected void drawPanel(GuiGraphics guiGraphics, int entryRight, int relativeY, Tesselator tesselator, int mouseX, int mouseY) {
        if (!active) {
            return;
        }

        int i = 0;
        for (var upgrade : upgrades.get()) {
            int x = left + 1;
            int y = i * (PANEL_HEIGHT + 1) + relativeY + 1;
            if (y + PANEL_HEIGHT > 0 && y < bottom) {
                guiGraphics.renderFakeItem(DarkSteelUpgradeItem.getStackFor(upgrade), x, y);
                guiGraphics.drawString(Minecraft.getInstance().font, upgrade.value().name(), x + 20, y + 4, CommonColors.BLACK, false);
            }
            i++;
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (!active) {
            return;
        }

        super.render(guiGraphics, mouseX, mouseY, partialTick);
        int hovered = getHovered(mouseX - left, mouseY - top + scrollDistance);
        if (hovered >= 0) {
            guiGraphics.renderTooltip(Minecraft.getInstance().font, upgrades.get().get(hovered).value().description(), mouseX, mouseY);
        }
    }

    @Override
    protected void drawBackground(GuiGraphics guiGraphics, Tesselator tess, float partialTick) {
        super.drawBackground(guiGraphics, tess, partialTick);
    }

    @Override
    protected boolean clickPanel(double mouseX, double mouseY, int button) {
        if (!active) {
            return super.clickPanel(mouseX, mouseY, button);
        }

        int index = getHovered(mouseX, mouseY);
        if (index == -1) {
            return super.clickPanel(mouseX, mouseY, button);
        }
        PacketDistributor.sendToServer(new ServerBoundRemoveUpgradePacket(upgrades.get().get(index)));
        return true;
    }

    private int getHovered(double mouseX, double mouseY) {
        if (mouseX < 0 || mouseX >= width || mouseY < scrollDistance || mouseY >= scrollDistance + height) {
            return -1;
        }
        int y = Math.floorDiv((int) mouseY, PANEL_HEIGHT + 1);
        if (y < 0){
            return -1;
        }
        return y < upgrades.get().size() ? y : -1;
    }

    @Override
    public NarrationPriority narrationPriority() {
        return NarrationPriority.NONE;
    }

    @Override
    public void updateNarration(NarrationElementOutput narrationElementOutput) {

    }
}
