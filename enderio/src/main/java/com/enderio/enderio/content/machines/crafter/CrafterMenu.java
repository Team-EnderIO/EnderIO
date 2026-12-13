package com.enderio.enderio.content.machines.crafter;

import com.enderio.enderio.foundation.menu.GhostMachineSlot;
import com.enderio.enderio.foundation.menu.MachineSlot;
import com.enderio.enderio.foundation.menu.PoweredMachineMenu;
import com.enderio.enderio.foundation.menu.PreviewMachineSlot;
import com.enderio.enderio.init.EIOBlockEntities;
import com.enderio.enderio.init.EIOMenus;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class CrafterMenu extends PoweredMachineMenu<CrafterBlockEntity> {

    public static final int INPUTS_INDEX = 11;
    public static final int INPUT_COUNT = 9;
    public static final int LAST_INDEX = 20;

    public CrafterMenu(int containerId, Inventory inventory, CrafterBlockEntity blockEntity) {
        super(EIOMenus.CRAFTER.get(), containerId, inventory, blockEntity);
        addSlots();
    }

    public CrafterMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        super(EIOMenus.CRAFTER.get(), containerId, playerInventory, buf, EIOBlockEntities.CRAFTER.get());
        addSlots();
    }

    private void addSlots() {
        // Total slots = 21
        // Capacitor slot [0]
        addCapacitorSlot(6, 60);

        // Main storage slots [1-9]
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                this.addSlot(new MachineSlot(getMachineInventory(), CrafterBlockEntity.INPUT.slot((3 * i) + j),
                        113 + (j * 18), 16 + (i * 18), Slot.Section.INPUT));
            }
        }

        // Main output slot [10]
        this.addSlot(new MachineSlot(getMachineInventory(), CrafterBlockEntity.OUTPUT, 172, 34,  Slot.Section.RESULT));

        // Recipe Display slots [11-19]
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                this.addSlot(new GhostMachineSlot(getMachineInventory(), CrafterBlockEntity.GHOST.slot((3 * i) + j),
                        31 + (j * 18), 16 + (i * 18)));
            }
        }

        // Recipe Output slot [20]
        this.addSlot(new PreviewMachineSlot(getMachineInventory(), CrafterBlockEntity.PREVIEW, 90, 34));

        addPlayerInventorySlots(30, 84);
    }
}
