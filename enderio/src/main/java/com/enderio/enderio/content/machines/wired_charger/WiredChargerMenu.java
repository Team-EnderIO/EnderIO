package com.enderio.enderio.content.machines.wired_charger;

import com.enderio.core.common.network.menu.FloatSyncSlot;
import com.enderio.enderio.foundation.menu.MachineSlot;
import com.enderio.enderio.foundation.menu.PoweredMachineMenu;
import com.enderio.enderio.init.EIOBlockEntities;
import com.enderio.enderio.init.EIOMenus;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;

public class WiredChargerMenu extends PoweredMachineMenu<WiredChargerBlockEntity> {

    private final FloatSyncSlot chargeProgressSlot;

    public WiredChargerMenu(int containerId, Inventory inventory, WiredChargerBlockEntity blockEntity) {
        super(EIOMenus.WIRED_CHARGER.get(), containerId, inventory, blockEntity);
        addSlots();

        chargeProgressSlot = addSyncSlot(FloatSyncSlot.readOnly(blockEntity::getChargeProgress));
    }

    public WiredChargerMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        super(EIOMenus.WIRED_CHARGER.get(), containerId, playerInventory, buf,
            EIOBlockEntities.WIRED_CHARGER.get());
        addSlots();

        chargeProgressSlot = addSyncSlot(FloatSyncSlot.standalone());
    }

    private void addSlots() {
        addCapacitorSlot(33, 60);
        addSlot(new MachineSlot(getMachineInventory(), WiredChargerBlockEntity.ITEM_TO_CHARGE, 75, 28, Slot.Section.INPUT));
        addSlot(new MachineSlot(getMachineInventory(), WiredChargerBlockEntity.ITEM_CHARGED, 126, 28, Slot.Section.RESULT));

        addPlayerInventorySlots(29, 84);
        addArmorSlots(6, 12);

        // Add offhand slot
        addSlot(new Slot(getPlayerInventory(), 40, 6, 84, Slot.Section.EQUIPMENT).setBackground(InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD));
    }

    public float getChargeProgress() {
        return chargeProgressSlot.get();
    }
}
