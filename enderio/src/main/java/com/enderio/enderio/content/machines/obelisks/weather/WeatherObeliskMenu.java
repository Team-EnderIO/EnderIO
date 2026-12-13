package com.enderio.enderio.content.machines.obelisks.weather;

import com.enderio.core.common.network.menu.FloatSyncSlot;
import com.enderio.enderio.foundation.fluid.FluidStorageInfo;
import com.enderio.enderio.foundation.fluid.FluidStorageSyncSlot;
import com.enderio.enderio.foundation.menu.MachineMenu;
import com.enderio.enderio.foundation.menu.MachineSlot;
import com.enderio.enderio.init.EIOBlockEntities;
import com.enderio.enderio.init.EIOMenus;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class WeatherObeliskMenu extends MachineMenu<WeatherObeliskBlockEntity> {

    public static final int INPUTS_INDEX = 0;
    public static final int INPUT_COUNT = 1 + 1; //item + fluid
    public static final int LAST_INDEX = 0;
    private final FluidStorageSyncSlot tank;
    private final FloatSyncSlot craftingProgressSlot;

    protected WeatherObeliskMenu(int containerId, Inventory playerInventory, WeatherObeliskBlockEntity blockEntity) {
        super(EIOMenus.WEATHER_OBELISK.get(), containerId, playerInventory, blockEntity);

        tank = addSyncSlot(FluidStorageSyncSlot.readOnly(() -> new FluidStorageInfo(blockEntity.getStoredFluid(), WeatherObeliskBlockEntity.TANK_CAPACITY)));
        craftingProgressSlot = addSyncSlot(FloatSyncSlot.readOnly(blockEntity::getCraftingProgress));

        addSlots();
    }

    public WeatherObeliskMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        super(EIOMenus.WEATHER_OBELISK.get(), containerId, playerInventory, buf,
            EIOBlockEntities.WEATHER_OBELISK.get());

        tank = addSyncSlot(FluidStorageSyncSlot.standalone());
        craftingProgressSlot = addSyncSlot(FloatSyncSlot.standalone());

        addSlots();
    }

    private void addSlots() {
        addSlot(new MachineSlot(getMachineInventory(), WeatherObeliskBlockEntity.ROCKET, 80, 11, Slot.Section.INPUT));
        addPlayerInventorySlots(8, 84);
    }

    public float getCraftingProgress() {
        return craftingProgressSlot.get();
    }

    public FluidStorageInfo getFluidTank() {
        return tank.get();
    }
}
