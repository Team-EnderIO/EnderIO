package com.enderio.modded_conduits.datagen;

import com.enderio.modded_conduits.common.ModdedConduits;
import com.enderio.modded_conduits.datagen.client.ModdedConduitsLanguageProvider;
import com.enderio.modded_conduits.datagen.client.ModdedConduitsItemModelProvider;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = ModdedConduits.MOD_ID)
public class ModdedConduitsDataGen {

    // TODO: Modular datagen so missing mods don't matter too much.
    @SubscribeEvent
    public static void onGatherData(GatherDataEvent.Client event) {

        // TODO 26.4 double check
        // Add language provider
        event.addProvider(ModdedConduitsLanguageProvider::new);

        event.addProvider(ModdedConduitsItemModelProvider::new);
    }
}
