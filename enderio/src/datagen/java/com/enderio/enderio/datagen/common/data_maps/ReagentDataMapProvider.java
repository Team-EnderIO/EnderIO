package com.enderio.enderio.datagen.common.data_maps;

import com.enderio.enderio.api.EnderIOAPI;
import com.enderio.enderio.foundation.datamap.VatReagent;
import com.enderio.enderio.foundation.tag.EIOTags;
import com.enderio.enderio.init.EIODataMaps;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.data.DataMapProvider;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class ReagentDataMapProvider extends DataMapProvider {

    private final Map<Item, Map<TagKey<Item>, Double>> dataMap = new HashMap<>();

    public ReagentDataMapProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput.withModId(EnderIOAPI.MOD_ID), lookupProvider);
    }

    protected void gather(HolderLookup.Provider provide) {
        reagent(net.minecraft.world.item.Items.SUGAR_CANE, EIOTags.Items.CROPS, 0.5D);

        reagent(net.minecraft.world.item.Items.GLOWSTONE_DUST, EIOTags.Items.NATURAL_LIGHTS, 0.25D);
        reagent(net.minecraft.world.item.Items.SEA_PICKLE, EIOTags.Items.NATURAL_LIGHTS, 0.25D);
        reagent(net.minecraft.world.item.Items.GLOW_INK_SAC, EIOTags.Items.NATURAL_LIGHTS, 0.5D);
        reagent(net.minecraft.world.item.Items.GLOW_LICHEN, EIOTags.Items.NATURAL_LIGHTS, 0.20D);
        reagent(net.minecraft.world.item.Items.GLOW_BERRIES, EIOTags.Items.NATURAL_LIGHTS, 0.15D);

        reagent(net.minecraft.world.item.Items.FIRE_CHARGE, EIOTags.Items.EXPLOSIVES, 0.5D);
        reagent(net.minecraft.world.item.Items.FIREWORK_STAR, EIOTags.Items.EXPLOSIVES, 0.4D);
        reagent(net.minecraft.world.item.Items.FIREWORK_ROCKET, EIOTags.Items.EXPLOSIVES, 0.4D);
        reagent(net.minecraft.world.item.Items.GUNPOWDER, EIOTags.Items.EXPLOSIVES, 0.25D);

        reagent(net.minecraft.world.item.Items.TORCHFLOWER, EIOTags.Items.SUNFLOWER, 1.2D);

        reagent(net.minecraft.world.item.Items.SNOW, EIOTags.Items.CLOUD_COLD, 0.12D);
        reagent(net.minecraft.world.item.Items.SNOWBALL, EIOTags.Items.CLOUD_COLD, 0.11D);
        reagent(net.minecraft.world.item.Items.PACKED_ICE, EIOTags.Items.CLOUD_COLD, 9D);
        reagent(net.minecraft.world.item.Items.BLUE_ICE, EIOTags.Items.CLOUD_COLD, 81D);

        var builder = builder(EIODataMaps.VAT_REAGENT);
        dataMap.forEach((item, map) -> {
            builder.add(item.builtInRegistryHolder(), map, false);
        });
    }

    public void reagent(Item item, TagKey<Item> tag, double value) {
//        MachineItemTagsProvider.tag(tag, item);
        reagentValue(tag, item, value);
    }

    public void reagentValue(TagKey<Item> tag, Item item, double value) {
        dataMap.computeIfAbsent(item, it -> new HashMap<>()).put(tag, value);
    }

    @Override
    public String getName() {
        return "Fermenting Reagent Datamaps";
    }

}
