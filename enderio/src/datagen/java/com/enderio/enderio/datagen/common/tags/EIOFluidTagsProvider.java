package com.enderio.enderio.datagen.common.tags;

import com.enderio.enderio.api.EnderIOAPI;
import com.enderio.enderio.foundation.tag.EIOTags;
import com.enderio.enderio.init.EIOFluids;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.FluidTagsProvider;
import net.minecraft.tags.FluidTags;
import net.neoforged.neoforge.common.Tags;

import java.util.concurrent.CompletableFuture;

public class EIOFluidTagsProvider extends FluidTagsProvider {

    public EIOFluidTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> provider) {
        super(output.withModId(EnderIOAPI.MOD_ID), provider);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(Tags.Fluids.EXPERIENCE).add(EIOFluids.XP_JUICE.fluid().key());
        tag(EIOTags.Fluids.SOLAR_PANEL_LIGHT).add(EIOFluids.LIQUID_SUNSHINE.fluid().key());
        tag(EIOTags.Fluids.SOLAR_PANEL_DARK).add(EIOFluids.LIQUID_DARKNESS.fluid().key());
        tag(EIOTags.Fluids.COLD_FIRE_IGNITER_FUEL).add(EIOFluids.VAPOR_OF_LEVITY.fluid().key());
        tag(EIOTags.Fluids.STAFF_OF_LEVITY_FUEL).add(EIOFluids.VAPOR_OF_LEVITY.fluid().key());
        tag(Tags.Fluids.GASEOUS).add(EIOFluids.VAPOR_OF_LEVITY.fluid().key());
        tag(Tags.Fluids.LIGHTER_THAN_AIR).add(EIOFluids.VAPOR_OF_LEVITY.fluid().key());
    }
}
