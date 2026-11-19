package com.enderio.enderio.content.machines.capacitor_bank;

import com.enderio.enderio.config.machines.MachinesConfig;
import com.enderio.enderio.foundation.block.entity.multienergy.CapacityTier;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public record CapacitorTier(String name, ModConfigSpec.IntValue capacity) implements CapacityTier {

    public static final CapacitorTier BASIC = new CapacitorTier("basic", MachinesConfig.COMMON.ENERGY.BASIC_CAPACITOR_BANK_CAPACITY);
    public static final CapacitorTier ADVANCED = new CapacitorTier("advanced", MachinesConfig.COMMON.ENERGY.ADVANCED_CAPACITOR_BANK_CAPACITY);
    public static final CapacitorTier VIBRANT = new CapacitorTier("vibrant", MachinesConfig.COMMON.ENERGY.VIBRANT_CAPACITOR_BANK_CAPACITY);

    @Override
    public int getStorageCapacity() {
        return capacity.get();
    }

    public static List<CapacitorTier> values(){
        return List.of(BASIC, ADVANCED, VIBRANT);
    }
}
