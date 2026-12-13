package com.enderio.core.client.gui.widgets;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.joml.Vector2i;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

public abstract class BaseEnumPickerWidget<T extends Enum<T>> extends EnderButton {

    private final Class<T> clazz;
    private final Supplier<T> getter;
    private final Consumer<T> setter;
    private final boolean shouldAdvanceOnPress;

    private T previousValue;

    private final Map<T, SelectionWidget> icons = new HashMap<>();

    private final Vector2i expandTopLeft;
    private final Vector2i expandBottomRight;

    private static final int ELEMENTS_IN_ROW = 5;
    private static final int SPACE_BETWEEN_ELEMENTS = 6;

    private int mouseButton = 0;

    private final SelectionScreen selection;

    private final Component optionName;

    public BaseEnumPickerWidget(int x, int y, int width, int height, Class<T> clazz, Supplier<T> getter,
            Consumer<T> setter, boolean shouldAdvanceOnPress, Component optionName) {
        super(x, y, width, height, Component.empty());

        this.clazz = clazz;
        this.getter = getter;
        this.setter = setter;
        this.shouldAdvanceOnPress = shouldAdvanceOnPress;
        this.optionName = optionName;

        T[] values = getValues();
        Vector2i pos = calculateFirstPosition(values[0], values.length);
        Vector2i elementDistance = new Vector2i(width, height).add(SPACE_BETWEEN_ELEMENTS, SPACE_BETWEEN_ELEMENTS);
        for (int i = 0; i < values.length; i++) {
            T value = values[i];
            Vector2i subWidgetPos = new Vector2i(pos.x() + getColumn(i) * elementDistance.x() + x,
                    pos.y() + getRow(i) * elementDistance.y() + y);
            SelectionWidget widget = new SelectionWidget(subWidgetPos, width + 2, height + 2, value);

            Component tooltip = getValueTooltip(value);
            if (tooltip != null) {
                widget.setTooltip(Tooltip.create(tooltip));
            }

            icons.put(value, widget);
        }

        Vector2i topLeft = new Vector2i(Integer.MAX_VALUE, Integer.MAX_VALUE);
        Vector2i bottomRight = new Vector2i(Integer.MIN_VALUE, Integer.MIN_VALUE);
        for (SelectionWidget widget : icons.values()) {
            topLeft = new Vector2i(Math.min(topLeft.x(), widget.getX()), topLeft.y());
            topLeft = new Vector2i(topLeft.x(), Math.min(topLeft.y(), widget.getY()));
            bottomRight = new Vector2i(Math.max(bottomRight.x(), widget.getX() + widget.getWidth()), bottomRight.y());
            bottomRight = new Vector2i(bottomRight.x(), Math.max(bottomRight.y(), widget.getY() + widget.getHeight()));
        }

        expandTopLeft = topLeft.sub(SPACE_BETWEEN_ELEMENTS, SPACE_BETWEEN_ELEMENTS);
        expandBottomRight = bottomRight.add(SPACE_BETWEEN_ELEMENTS, SPACE_BETWEEN_ELEMENTS);
        this.selection = new SelectionScreen(this);

        updateTooltip(getValue());
    }

    @Nullable
    public abstract Component getValueTooltip(T value);

    public abstract Identifier getValueIcon(T value);

    public T[] getValues() {
        return clazz.getEnumConstants();
    }

    public int getValueIndex(T value) {
        int i = 0;
        for (T t : getValues()) {
            if (t == value) {
                return i;
            }
            i++;
        }
        return i;
    }

    private T getValue() {
        return getter.get();
    }

    private void setValue(T value) {
        setter.accept(value);
        updateTooltip(getValue());
    }

    private Vector2i calculateFirstPosition(T icon, int amount) {
        int maxColumns = Math.min(amount, ELEMENTS_IN_ROW);
        int width = (maxColumns - 1) * (getWidth() + SPACE_BETWEEN_ELEMENTS);
        return new Vector2i(-width / 2, 2 * SPACE_BETWEEN_ELEMENTS + getHeight());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
        mouseButton = event.button();
        return super.mouseClicked(event, isDoubleClick);
    }

    @Override
    protected boolean isValidClickButton(MouseButtonInfo buttonInfo) {
        return buttonInfo.button() == InputConstants.MOUSE_BUTTON_LEFT ||
            buttonInfo.button() == InputConstants.MOUSE_BUTTON_RIGHT;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        if (isExpanded()) {
            selectNext(mouseButton != InputConstants.MOUSE_BUTTON_RIGHT);
        } else {
            if (shouldAdvanceOnPress) {
                selectNext(mouseButton != InputConstants.MOUSE_BUTTON_RIGHT);
            }

            Minecraft.getInstance().gui.pushScreenLayer(selection);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY > 0) {
            selectNext(false);
            return true;
        }
        if (scrollY < 0) {
            selectNext(true);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private void selectNext(boolean isForward) {
        T[] values = getValues();
        int index = getValueIndex(getValue()) + (isForward ? 1 : -1) + values.length;

        setValue(values[index % values.length]);
    }

    private static int getColumn(int index) {
        return index % ELEMENTS_IN_ROW;
    }

    private static int getRow(int index) {
        return index / ELEMENTS_IN_ROW;
    }

    @Nullable
    private T tooltipDisplayCache;

    @Override
    public void renderButtonFace(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        T value = getValue();
        graphics.blitSprite(GuiPipeline.TEXTURED, getValueIcon(value), getX(), getY(), getWidth(), getHeight());

        // TODO: Temp solution for the value changing externally (data sync)
        if (previousValue != value) {
            previousValue = value;
            updateTooltip(value);
        }
    }

    private void updateTooltip(T value) {
        // Update tooltip
        Component valueTooltip = getValueTooltip(value);

        Component tooltip;
        if (valueTooltip != null) {
            tooltip = optionName.copy().append("\n").append(valueTooltip.copy().withStyle(ChatFormatting.GRAY));
        } else {
            tooltip = optionName;
        }

        setTooltip(Tooltip.create(tooltip));
    }

    @Override
    public void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
    }

    public boolean isExpanded() {
        return Minecraft.getInstance().gui.screen() instanceof SelectionScreen;
    }

    private static class SelectionScreen extends Screen {

        private final BaseEnumPickerWidget<?> parentWidget;

        protected SelectionScreen(BaseEnumPickerWidget<?> parentWidget) {
            super(Component.empty());
            this.parentWidget = parentWidget;
        }

        @Override
        protected void init() {
            addWidget(parentWidget);
            parentWidget.icons.values().forEach(this::addRenderableWidget);
        }

        @Override
        public void extractBackground(GuiGraphicsExtractor graphics) {
            int left = parentWidget.expandTopLeft.x();
            int top = parentWidget.expandTopLeft.y();
            int right = parentWidget.expandBottomRight.x();
            int bottom = parentWidget.expandBottomRight.y();

            graphics.fill(left, top, right, bottom, 0xFF8B8B8B);
            graphics.fill(left, top, right - 1, bottom - 1, 0xFF373737);
            graphics.fill(left + 1, top + 1, right, bottom, 0xFFFFFFFF);
            graphics.fill(left + 1, top + 1, right - 1, bottom - 1, 0xFF8B8B8B);
        }

        @Override
        public void extractTransparentBackground(GuiGraphicsExtractor graphics) {
            // Don't make background dark
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
            if (!(parentWidget.expandTopLeft.x() <= event.x() && parentWidget.expandBottomRight.x() >= event.x()
                    && parentWidget.expandTopLeft.y() <= event.y() && parentWidget.expandBottomRight.y() >= event.y()
                    || parentWidget.isMouseOver(event.x(), event.y()))) {
                Minecraft.getInstance().gui.popScreenLayer();
            }

            return super.mouseClicked(event, isDoubleClick);
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        public void onClose() {
            super.onClose();
            // Close the underlying GUI as well, player pressing escape likely wants to close the screen, not the popout
            minecraft.gui.popScreenLayer();
        }

        @Override
        public void resize(int width, int height) {
            minecraft.gui.popScreenLayer();
            var currentScreen = minecraft.gui.screen();
            if (currentScreen != null) {
                currentScreen.resize(width, height);
            }
        }
    }

    private class SelectionWidget extends EnderButton {

        private final T value;
        private final int iconWidth;
        private final int iconHeight;

        SelectionWidget(Vector2i pos, int width, int height, T value) {
            super(pos.x(), pos.y(), width, height, Component.empty());
            this.value = value;
            this.iconWidth = width;
            this.iconHeight = height;
        }

        @Override
        public void onPress(InputWithModifiers input) {
            setValue(value);
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {

        }

        @Override
        public void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        }

        @Override
        public void renderButtonFace(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
            graphics.blitSprite(GuiPipeline.TEXTURED, getValueIcon(value), getX(), getY(), iconWidth, iconHeight);
        }
    }
}
