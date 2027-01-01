package com.enderio.enderio.client.content.armory;

import com.enderio.core.client.gui.screen.EnderContainerScreen;
import com.enderio.enderio.EnderIO;
import com.enderio.enderio.api.armory.upgrades.DarkSteelUpgrade;
import com.enderio.enderio.content.armory.items.DarkSteelUpgradeItem;
import com.enderio.enderio.content.armory.workbench.DarkSteelSmithingTableMenu;
import com.enderio.enderio.init.EIODataComponents;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.CommonColors;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class DarkSteelSmithingTableScreen extends EnderContainerScreen<DarkSteelSmithingTableMenu> {
    public static final ResourceLocation BG_TEXTURE = EnderIO.rl("textures/gui/screen/dark_steel_smithing_table.png");
    private static final int WIDTH = 197;
    private static final int HEIGHT = 166;
    private Button install;
    private UpgradeSelectPanel panel;

    public DarkSteelSmithingTableScreen(DarkSteelSmithingTableMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = WIDTH;
        imageHeight = HEIGHT;
    }

    @Override
    protected void init() {
        super.init();
        this.panel = new UpgradeSelectPanel(90, 70, getGuiTop() + 7, getGuiLeft() + 100, this::getUpgrades);
        this.addRenderableWidget(this.panel);
        this.install = Button.builder(Component.literal("Install"), p -> handleButtonPress(0))
            .size(60, 18)
            .pos(getGuiLeft() + 120, getGuiTop() + 60)
            .build();
        this.addRenderableWidget(this.install);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        ItemStack install = menu.getSlot(2).getItem();
        this.install.visible = !install.isEmpty();
        this.install.active = !install.isEmpty();
        this.panel.active = install.isEmpty();
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        if (!install.isEmpty()) {
            var upgrade = install.get(EIODataComponents.DARK_STEEL_UPGRADE);
            FormattedCharSequence formattedcharsequence = upgrade.value().name().getVisualOrderText();
            guiGraphics.drawString(font, formattedcharsequence, getGuiLeft() + 150 - font.width(formattedcharsequence) / 2, getGuiTop() + 10, CommonColors.BLACK, false);
            guiGraphics.drawWordWrap(font, upgrade.value().description(), getGuiLeft() + 110, getGuiTop() + 20, 80, CommonColors.BLACK);
        }
    }

    public List<Holder<DarkSteelUpgrade>> getUpgrades() {
        ItemStack tool = menu.getSlot(0).getItem();
        if (tool.isEmpty() || !tool.has(EIODataComponents.DARK_STEEL_UPGRADES))  {
            return new ArrayList<>();
        }
        return tool.get(EIODataComponents.DARK_STEEL_UPGRADES).upgrades();
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float v, int i, int i1) {
        guiGraphics.blit(BG_TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight, imageWidth, imageHeight);
    }
}
