package com.enderio.enderio.content.machines.soul_binder;

import com.enderio.core.common.network.menu.FloatSyncSlot;
import com.enderio.enderio.foundation.fluid.FluidStorageInfo;
import com.enderio.enderio.foundation.fluid.FluidStorageSyncSlot;
import com.enderio.enderio.foundation.menu.MachineSlot;
import com.enderio.enderio.foundation.menu.PoweredMachineMenu;
import com.enderio.enderio.init.EIOBlockEntities;
import com.enderio.enderio.init.EIOMenus;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class SoulBinderMenu extends PoweredMachineMenu<SoulBinderBlockEntity> {
    public static final int INPUTS_INDEX = 1;
    public static final int INPUT_COUNT = 2;
    public static final int LAST_INDEX = 4;

    private final FloatSyncSlot craftingProgressSlot;
    private final FluidStorageSyncSlot tankSyncSlot;

    public SoulBinderMenu(int containerId, Inventory inventory, SoulBinderBlockEntity blockEntity) {
        super(EIOMenus.SOUL_BINDER.get(), containerId, inventory, blockEntity);
        addSlots();

        craftingProgressSlot = addSyncSlot(FloatSyncSlot.readOnly(blockEntity::getCraftingProgress));
        tankSyncSlot = addSyncSlot(
                FluidStorageSyncSlot.readOnly(() -> new FluidStorageInfo(blockEntity.getStoredFluid(), SoulBinderBlockEntity.TANK_CAPACITY)));
    }

    public SoulBinderMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        super(EIOMenus.SOUL_BINDER.get(), containerId, playerInventory, buf,
            EIOBlockEntities.SOUL_BINDER.get());
        addSlots();

        craftingProgressSlot = addSyncSlot(FloatSyncSlot.standalone());
        tankSyncSlot = addSyncSlot(FluidStorageSyncSlot.standalone());
    }

    private void addSlots() {
        addCapacitorSlot(8, 68);

        addSlot(new MachineSlot(getMachineInventory(), SoulBinderBlockEntity.INPUT_SOUL, 38, 34, Slot.Section.INPUT));
        addSlot(new MachineSlot(getMachineInventory(), SoulBinderBlockEntity.INPUT_OTHER, 59, 34, Slot.Section.SECOND_INPUT));
        addSlot(new MachineSlot(getMachineInventory(), SoulBinderBlockEntity.OUTPUTS.slot(0), 112, 34, Slot.Section.RESULT));
        addSlot(new MachineSlot(getMachineInventory(), SoulBinderBlockEntity.OUTPUTS.slot(1), 134, 34, Slot.Section.RESULT));

        addPlayerInventorySlots(8, 105);
    }

    public float getCraftingProgress() {
        return craftingProgressSlot.get();
    }

    public FluidStorageInfo getFluidTank() {
        return tankSyncSlot.get();
    }

    public int getExperience() {
        // TODO: This should be done in the menu probably?
        // We can sync the recipe info over a sync slot if we must.
        return getBlockEntity().getClientExp();
    }
}
