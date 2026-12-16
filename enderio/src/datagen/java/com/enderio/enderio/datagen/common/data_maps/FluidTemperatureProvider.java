package com.enderio.enderio.datagen.common.data_maps;

import com.enderio.enderio.api.EnderIOAPI;
import com.enderio.enderio.init.EIOFluids;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.builtin.FluidTemperature;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

import java.util.concurrent.CompletableFuture;

public class FluidTemperatureProvider extends DataMapProvider {

    public FluidTemperatureProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput.withModId(EnderIOAPI.MOD_ID), lookupProvider);
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        builder(NeoForgeDataMaps.FLUID_TEMPERATURES)
            .add(EIOFluids.VAPOR_OF_LEVITY.fluid().getId(), new FluidTemperature(5), false)
            .add(EIOFluids.FIRE_WATER.fluid().getId(), new FluidTemperature(2000), false)
            .add(EIOFluids.LIQUID_SUNSHINE.fluid().getId(), new FluidTemperature(300), false)
            .add(EIOFluids.LIQUID_DARKNESS.fluid().getId(), new FluidTemperature(100), false);
    }

    public String getName() {
        return "Fluid Temperature Datamaps";
    }
}
