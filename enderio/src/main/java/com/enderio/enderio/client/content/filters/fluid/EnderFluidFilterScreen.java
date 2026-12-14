package com.enderio.enderio.client.content.filters.fluid;

import com.enderio.core.client.gui.screen.EnderContainerScreen;
import com.enderio.core.client.gui.widgets.IconButton;
import com.enderio.core.client.gui.widgets.ToggleIconButton;
import com.enderio.enderio.EnderIO;
import com.enderio.enderio.content.filters.AbstractFilterMenu;
import com.enderio.enderio.content.filters.FiltersLang;
import com.enderio.enderio.content.filters.fluid.EnderFluidFilterMenu;
import com.enderio.enderio.content.filters.fluid.FluidFilterSlot;
import com.enderio.enderio.content.filters.item.general.EnderItemFilterMenu;
import com.enderio.enderio.foundation.menu.GhostMachineSlot;
import com.enderio.enderio.foundation.menu.PreviewMachineSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.fluids.FluidStack;
import org.apache.commons.lang3.NotImplementedException;

import java.util.ArrayList;
import java.util.List;

public class EnderFluidFilterScreen extends EnderContainerScreen<EnderFluidFilterMenu> {

    private static final int WIDTH = 183;
    private static final int HEIGHT = 199;

    // TODO: we need a central place for resource locations like these...
    private static final Identifier BG_2x9 = EnderIO.id("textures/gui/screens/filter_2x9.png");
    private static final Identifier BG_1x9 = EnderIO.id("textures/gui/screens/filter_1x9.png");
    private static final Identifier BG_3x9 = EnderIO.id("textures/gui/screens/filter_3x9.png");
    private static final Identifier BG_4x9 = EnderIO.id("textures/gui/screens/filter_4x9.png");

    private static final Identifier BACK_SPRITE = EnderIO.id("icon/back");

    private static final Identifier ICON_MATCH_COMPONENTS = EnderIO.id("icon/match_components");
    private static final Identifier ICON_IGNORE_COMPONENTS = EnderIO.id("icon/ignore_components");

    private static final Identifier ICON_ALLOW_LIST = EnderIO.id("icon/allow_list");
    private static final Identifier ICON_DENY_LIST = EnderIO.id("icon/deny_list");

    private final Identifier backgroundTexture;

    public EnderFluidFilterScreen(EnderFluidFilterMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, WIDTH, HEIGHT - (4 - menu.type.rowCount()) * 18);

        this.shouldRenderLabels = true;

        this.titleLabelX = 28;
        this.titleLabelY = 14;

        this.inventoryLabelX += 6;
        this.inventoryLabelY = 34 + menu.type.rowCount() * 18;

        switch (menu.type.rowCount()) {
        case 1 -> backgroundTexture = BG_1x9;
        case 2 -> backgroundTexture = BG_2x9;
        case 3 -> backgroundTexture = BG_3x9;
        case 4 -> backgroundTexture = BG_4x9;
        default -> throw new NotImplementedException();
        }
    }

    @Override
    protected void init() {
        super.init();

        addRenderableWidget(
            new IconButton(getLeftPos() + 3, getTopPos() + 3, 16, 16, BACK_SPRITE, null, input -> handleButtonPress(AbstractFilterMenu.BACK_BUTTON_ID)));

        int xPos = getLeftPos() + WIDTH - 25;
        int yPos = getTopPos() + 27 + menu.type.rowCount() * 18;

        if (getMenu().type.canMatchComponents()) {
            addRenderableWidget(new ToggleIconButton(xPos, yPos, 16, 16, (b) -> b ? ICON_MATCH_COMPONENTS : ICON_IGNORE_COMPONENTS,
                (b) -> b ? FiltersLang.FILTER_MATCH_COMPONENTS : FiltersLang.FILTER_IGNORE_COMPONENTS, getMenu()::shouldCompareComponents,
                (b) -> handleButtonPress(EnderItemFilterMenu.SHOULD_COMPARE_COMPONENTS_BUTTON_ID)));

            xPos -= 18;
        }

        addRenderableWidget(new ToggleIconButton(xPos, yPos, 16, 16, (b) -> b ? ICON_DENY_LIST : ICON_ALLOW_LIST,
            (b) -> b ? FiltersLang.FILTER_DENY_LIST : FiltersLang.FILTER_ALLOW_LIST, getMenu()::isInverted,
            (b) -> handleButtonPress(EnderItemFilterMenu.IS_INVERTED_BUTTON_ID)));

        xPos -= 18;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, backgroundTexture, getLeftPos(), getTopPos(), 0, 0, imageWidth, imageHeight, 256, 256);
    }

    @Override
    protected void updateSlotWidgets() {
        List<SlotWidget> widgets = new ArrayList<>();
        for (Slot slot : this.menu.slots) {
            if (slot instanceof FluidFilterSlot fluidFilterSlot) {
                widgets.add(new SlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos, SlotWidget.defaultTooltip(this.minecraft)) {
                    @Override
                    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
                        var fluidStack = fluidFilterSlot.getResource();
                        if (fluidStack.isEmpty()) {
                            return;
                        }

                        FluidModel fluidModel = minecraft.getModelManager().getFluidStateModelSet().get(fluidStack.getFluid().defaultFluidState());
                        TextureAtlasSprite sprite = fluidModel.stillMaterial().sprite();

                        int color = 0xFFFFFFFF;
                        if (fluidModel.fluidTintSource() != null) {
                            color = fluidModel.fluidTintSource().colorAsStack(fluidStack);
                        }

                        int atlasWidth = (int) (sprite.contents().width() / (sprite.getU1() - sprite.getU0()));
                        int atlasHeight = (int) (sprite.contents().height() / (sprite.getV1() - sprite.getV0()));
                        graphics.blit(GuiPipeline.TEXTURED, TextureAtlas.LOCATION_BLOCKS, getLeftPos() + slot.x, getTopPos() + slot.y, sprite.getU0() * atlasWidth,
                            sprite.getV0() * atlasHeight, 16, 16, sprite.contents().width(), sprite.contents().height(), atlasWidth, atlasHeight, color);
                    }
                });
            } else {
                widgets.add(new SlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos, SlotWidget.defaultTooltip(this.minecraft)));
            }
        }

        setSlotWidgets(widgets);
    }

    @Override
    protected boolean renderCustomTooltip(GuiGraphicsExtractor graphics, int x, int y) {
        if (this.menu.getCarried().isEmpty() && this.getRawHoveredSlot() instanceof FluidFilterSlot fluidFilterSlot) {
            FluidStack value = fluidFilterSlot.getResource();
            if (!value.isEmpty()) {
                graphics.setTooltipForNextFrame(this.font, value.getHoverName(), x, y);
                return true;
            }
        }

        return false;
    }
}
