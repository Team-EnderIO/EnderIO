package com.enderio.enderio.api.conduits.screen;

import com.enderio.core.common.storage.slot.ResourceSlotId;
import com.enderio.core.common.storage.slot.SingleResourceSlotKey;
import com.enderio.enderio.api.io.RedstoneControl;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.ApiStatus;

import java.util.function.Consumer;
import java.util.function.Supplier;

@ApiStatus.Experimental
public interface ConduitScreenHelper {

    // Built-in widget support
    AbstractWidget addCheckbox(int x, int y, Supplier<Boolean> getter, Consumer<Boolean> setter);

    AbstractWidget addColorPicker(int x, int y, Component title, Supplier<DyeColor> getter, Consumer<DyeColor> setter);

    AbstractWidget addRedstoneControlPicker(int x, int y, Component title, Supplier<RedstoneControl> getter,
            Consumer<RedstoneControl> setter);

    AbstractWidget addIconButton(int x, int y, int width, int height, Component title, Identifier sprite,
            Consumer<InputWithModifiers> onPress);

    AbstractWidget addToggleButton(int x, int y, int width, int height, Component enabledTitle, Component disabledTitle,
            Identifier enabledSprite, Identifier disabledSprite, Supplier<Boolean> getter,
            Consumer<Boolean> setter);

    AbstractWidget addFilterConfigureButton(int x, int y, ResourceSlotId<ItemResource> slotId);

    // TODO: Create icon button

    // TODO: Create custom picker?

    // Dynamic UI utilities
    void addPreRenderAction(Runnable runnable);

    // Custom widget support

    <W extends GuiEventListener & Renderable & NarratableEntry> W addRenderableWidget(W widget);

    <W extends AbstractWidget & Renderable> W addRenderableWidget(W renderable);

    <W extends GuiEventListener & NarratableEntry> W addWidget(W listener);

    void removeWidget(GuiEventListener listener);
}
