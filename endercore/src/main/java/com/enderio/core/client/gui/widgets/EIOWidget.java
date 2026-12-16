package com.enderio.core.client.gui.widgets;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

public abstract class EIOWidget extends AbstractWidget {

    public EIOWidget(int x, int y, int width, int height) {
        super(x, y, width, height, Component.empty()); // TODO: A11Y: Narrator messages.
    }

    protected boolean isHovered(int mouseX, int mouseY) {
        return mouseX >= this.getX() && mouseY >= this.getY() && mouseX < this.getX() + this.getWidth() && mouseY < this.getY() + this.getHeight();
    }
}
