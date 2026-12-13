package com.enderio.enderio.content.storage.fluid_tank;

import com.enderio.enderio.foundation.fluid.FluidStorageInfo;
import com.enderio.enderio.foundation.fluid.FluidStorageSyncSlot;
import com.enderio.enderio.foundation.menu.MachineMenu;
import com.enderio.enderio.foundation.menu.MachineSlot;
import com.enderio.enderio.init.EIOBlockEntities;
import com.enderio.enderio.init.EIOMenus;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class FluidTankMenu extends MachineMenu<FluidTankBlockEntity> {

    private final FluidStorageSyncSlot fluidTankSlot;

    public FluidTankMenu(int containerId, Inventory inventory, FluidTankBlockEntity blockEntity) {
        super(EIOMenus.FLUID_TANK.get(), containerId, inventory, blockEntity);
        addSlots();

        fluidTankSlot = addSyncSlot(
                FluidStorageSyncSlot.readOnly(() -> new FluidStorageInfo(blockEntity.getStoredFluid(), blockEntity.getCapacity())));
    }

    public FluidTankMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        super(EIOMenus.FLUID_TANK.get(), containerId, playerInventory, buf, EIOBlockEntities.FLUID_TANK.get(),
                EIOBlockEntities.PRESSURIZED_FLUID_TANK.get());
        addSlots();

        fluidTankSlot = addSyncSlot(FluidStorageSyncSlot.standalone());
    }

    private void addSlots() {
        addSlot(new MachineSlot(getMachineInventory(), FluidTankBlockEntity.FLUID_FILL_INPUT, 44, 21, Slot.Section.INPUT));
        addSlot(new MachineSlot(getMachineInventory(), FluidTankBlockEntity.FLUID_FILL_OUTPUT, 44, 52, Slot.Section.RESULT));
        addSlot(new MachineSlot(getMachineInventory(), FluidTankBlockEntity.FLUID_DRAIN_INPUT, 116, 21, Slot.Section.INPUT));
        addSlot(new MachineSlot(getMachineInventory(), FluidTankBlockEntity.FLUID_DRAIN_OUTPUT, 116, 52, Slot.Section.RESULT));

        addPlayerInventorySlots(8, 84);
    }

    public FluidStorageInfo getFluidTank() {
        return fluidTankSlot.get();
    }
}
