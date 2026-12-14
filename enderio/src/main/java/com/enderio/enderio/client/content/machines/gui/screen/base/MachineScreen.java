package com.enderio.enderio.client.content.machines.gui.screen.base;

import com.enderio.core.client.gui.screen.EnderContainerScreen;
import com.enderio.enderio.client.foundation.widgets.ioconfig.IOConfigButton;
import com.enderio.enderio.client.foundation.widgets.ioconfig.IOConfigOverlay;
import com.enderio.enderio.foundation.block.entity.MultiConfigurable;
import com.enderio.enderio.foundation.menu.GhostMachineSlot;
import com.enderio.enderio.foundation.menu.MachineMenu;
import com.enderio.enderio.foundation.menu.PreviewMachineSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import java.util.ArrayList;
import java.util.List;

public abstract class MachineScreen<T extends MachineMenu<?>> extends EnderContainerScreen<T> {
    public static final int SLOT_COLOR = -2130706433;

    protected MachineScreen(T menu, Inventory playerInventory, Component title, int imageWidth, int imageHeight) {
        super(menu, playerInventory, title, imageWidth, imageHeight);
    }

    protected IOConfigOverlay addIOConfigOverlay(int layer, int x, int y, int width, int height) {
        // TODO: getConfigurables on MachineMenu.
        List<BlockPos> configurables = menu.getBlockEntity() instanceof MultiConfigurable multiConfigurable
                ? multiConfigurable.getConfigurables()
                : List.of(menu.getBlockEntity().getBlockPos());

        var widget = addOverlayRenderable(layer, new IOConfigOverlay(x, y, width, height, configurables));
        addRestorableState("io_config", widget);
        widget.setVisible(false);
        return widget;
    }

    protected IOConfigButton addIOConfigButton(int x, int y, IOConfigOverlay configRenderer) {
        return addRenderableWidget(new IOConfigButton(x, y, configRenderer));
    }

    @Override
    protected void updateSlotWidgets() {
        List<SlotWidget> widgets = new ArrayList<>();
        for (Slot slot : this.menu.slots) {
            if (slot instanceof GhostMachineSlot || slot instanceof PreviewMachineSlot) {
                widgets.add(new SlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos, SlotWidget.defaultTooltip(this.minecraft)) {
                    @Override
                    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
                        super.extractWidgetRenderState(graphics);
                        if (slot.hasItem()) {
                            graphics.fill(leftPos + slot.x, topPos +slot.y, leftPos + slot.x + 16, topPos + slot.y + 16, SLOT_COLOR);
                        }
                    }
                });
            } else {
                widgets.add(new SlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos, SlotWidget.defaultTooltip(this.minecraft)));
            }
        }

        setSlotWidgets(widgets);
    }
}
