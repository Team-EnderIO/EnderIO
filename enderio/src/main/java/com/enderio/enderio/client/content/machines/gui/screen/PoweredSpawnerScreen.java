package com.enderio.enderio.client.content.machines.gui.screen;

import com.enderio.enderio.EnderIO;
import com.enderio.enderio.api.EnderIOAPI;
import com.enderio.enderio.client.content.machines.gui.screen.base.MachineScreen;
import com.enderio.enderio.client.content.machines.gui.widget.ActivityWidget;
import com.enderio.enderio.client.content.machines.gui.widget.NewCapacitorEnergyWidget;
import com.enderio.enderio.client.content.machines.gui.widget.PoweredSpawnerModeWidget;
import com.enderio.enderio.client.foundation.widgets.EIOCommonWidgets;
import com.enderio.enderio.client.foundation.widgets.NewProgressWidget;
import com.enderio.enderio.client.foundation.widgets.RedstoneControlPickerWidget;
import com.enderio.enderio.content.machines.MachinesLang;
import com.enderio.enderio.content.machines.powered_spawner.PoweredSpawnerMenu;
import com.enderio.enderio.foundation.lang.EIOCommonLang;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.world.entity.player.Inventory;

import java.util.Objects;

public class PoweredSpawnerScreen extends MachineScreen<PoweredSpawnerMenu> {

    public static final Identifier BG_TEXTURE_SPAWN = EnderIOAPI
            .rl("textures/gui/screen/powered_spawner_spawn.png");
    public static final Identifier BG_TEXTURE_CAPTURE = EnderIOAPI
            .rl("textures/gui/screen/powered_spawner_capture.png");
    private static final int WIDTH = 176;
    private static final int HEIGHT = 187;

    private static final Identifier SPAWN_PROGRESS_SPRITE = EnderIO.id("screen/powered_spawner/spawn_progress");
    private static final Identifier CAPTURE_PROGRESS_SPRITE = EnderIOAPI
            .rl("screen/powered_spawner/capture_progress");

    private NewProgressWidget spawnProgress;
    private NewProgressWidget captureProgress;

    public PoweredSpawnerScreen(PoweredSpawnerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, WIDTH, HEIGHT);

        shouldRenderLabels = true;

        titleLabelY = 6 + 2;
        inventoryLabelY = 94;
    }

    @Override
    protected void init() {
        super.init();
        centerAlignTitleLabelX();

        addRenderableOnly(new NewCapacitorEnergyWidget(7 + leftPos, 6 + topPos, menu::getEnergyStorage,
                menu::isCapacitorInstalled));

        addRenderableWidget(new RedstoneControlPickerWidget(leftPos + imageWidth - 6 - 16, topPos + 6,
                menu::getRedstoneControl, menu::setRedstoneControl, EIOCommonLang.REDSTONE_MODE));

        addRenderableWidget(EIOCommonWidgets.createRange(leftPos + imageWidth - 6 - 16, topPos + 6 + (16 + 2),
            MachinesLang.HIDE_RANGE, MachinesLang.SHOW_RANGE, menu::isRangeVisible,
            (ignored) -> handleButtonPress(PoweredSpawnerMenu.VISIBILITY_BUTTON_ID)));

        addRenderableWidget(new PoweredSpawnerModeWidget(leftPos + imageWidth - 6 - 16 - 18, topPos + 6, menu::getMode,
                menu::setMode, MachinesLang.POWERED_SPAWNER_MODE));

        addRenderableWidget(new ActivityWidget(leftPos + 153, topPos + 68, menu::getMachineStates, true));

        var overlay = addIOConfigOverlay(1, leftPos + 7, topPos + 93, 162, 87);
        addIOConfigButton(leftPos + imageWidth - 6 - 16, topPos + 6 + (16 + 2) * 2, overlay);

        spawnProgress = addRenderableOnly(NewProgressWidget.bottomUp(leftPos + 82, topPos + 38, 14, 14,
                SPAWN_PROGRESS_SPRITE, menu::getSpawnProgress, true));

        captureProgress = addRenderableOnly(NewProgressWidget.leftRight(leftPos + 75, topPos + 43, 24, 16,
                CAPTURE_PROGRESS_SPRITE, menu::getSpawnProgress, true));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        switch (menu.getMode()) {
        case SPAWN -> {
            spawnProgress.visible = true;
            captureProgress.visible = false;
        }
        case CAPTURE -> {
            spawnProgress.visible = false;
            captureProgress.visible = true;
        }
        }

        super.extractRenderState(graphics, mouseX, mouseY, a);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        graphics.blit(RenderPipelines.GUI_TEXTURED, getBackgroundTexture(), leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
    }

    private Identifier getBackgroundTexture() {
        return switch (menu.getMode()) {
        case SPAWN -> BG_TEXTURE_SPAWN;
        case CAPTURE -> BG_TEXTURE_CAPTURE;
        };
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        String modeLabel = Objects.requireNonNull(menu.getMode().getComponent()).getString();
        graphics.text(font, modeLabel, (int) (imageWidth / 2f - font.width(modeLabel) / 2f), 25, CommonColors.DARK_GRAY, false);

        var entityType = getMenu().getBlockEntity().getEntityType();
        if (entityType != null) {
            String name = entityType.getDescription().getString();
            graphics.text(font, name, (int) (imageWidth / 2f - font.width(name) / 2f), 65, CommonColors.DARK_GRAY, false);
        }

        super.extractLabels(graphics, mouseX, mouseY);
    }
}
