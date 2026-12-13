package com.enderio.enderio.datagen.common.tags;

import com.enderio.enderio.api.EnderIOAPI;
import com.enderio.enderio.content.glass.GlassLighting;
import com.enderio.enderio.foundation.tag.EIOTags;
import com.enderio.enderio.init.EIOBlocks;
import com.enderio.enderio.init.EIOItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.references.BlockItemId;
import net.minecraft.references.BlockItemIds;
import net.minecraft.references.ItemIds;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class EIOItemTagsProvider extends ItemTagsProvider {

    public EIOItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output.withModId(EnderIOAPI.MOD_ID), lookupProvider);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // TODO
//        copy(EIOTags.Blocks.CLEAR_GLASS, EIOTags.Items.CLEAR_GLASS);
//        copy(EIOTags.Blocks.FUSED_QUARTZ, EIOTags.Items.FUSED_QUARTZ);

        addDustsTags();
        addIngotTags();
        addNuggetTags();

        tag(ItemTags.TRIM_MATERIALS)
            .add(EIOItems.CONDUCTIVE_ALLOY_INGOT.key())
            .add(EIOItems.ENERGETIC_ALLOY_INGOT.key())
            .add(EIOItems.VIBRANT_ALLOY_INGOT.key())
            .add(EIOItems.REDSTONE_ALLOY_INGOT.key())
            .add(EIOItems.PULSATING_ALLOY_INGOT.key())
            .add(EIOItems.DARK_STEEL_INGOT.key())
            .add(EIOItems.SOULARIUM_INGOT.key())
            .add(EIOItems.END_STEEL_INGOT.key());

        tag(Tags.BlockItems.STORAGE_BLOCKS.item())
            .addTag(EIOTags.BlockItems.STORAGE_BLOCKS_AMETHYST.item())
            .addTag(EIOTags.BlockItems.STORAGE_BLOCKS_QUARTZ.item())
            .addTag(EIOTags.BlockItems.BLOCKS_CONDUCTIVE_ALLOY.item())
            .addTag(EIOTags.BlockItems.BLOCKS_DARK_STEEL.item())
            .addTag(EIOTags.BlockItems.BLOCKS_END_STEEL.item())
            .addTag(EIOTags.BlockItems.BLOCKS_ENERGETIC_ALLOY.item())
            .addTag(EIOTags.BlockItems.BLOCKS_PULSATING_ALLOY.item())
            .addTag(EIOTags.BlockItems.BLOCKS_REDSTONE_ALLOY.item())
            .addTag(EIOTags.BlockItems.BLOCKS_SOULARIUM.item())
            .addTag(EIOTags.BlockItems.BLOCKS_VIBRANT_ALLOY.item());

        tag(ItemTags.SWORDS).add(EIOItems.DARK_STEEL_SWORD.key());

        // TODO: 26.2: Need a better way to get item Keys from blocks...
        tag(Tags.BlockItems.CHAINS.item()).add(EIOBlocks.SOUL_CHAIN.asItem().builtInRegistryHolder().unwrapKey().orElseThrow());

        addCrystalTags();
        addGearTags();

        tag(EIOTags.Items.INSULATION_METAL)
            .addTag(EIOTags.Items.DUSTS_IRON)
            .addTag(EIOTags.Items.DUSTS_TIN);

        addCommonItems();
        addHideFacadesTags();
        addGliderTags();
        addReagentTags();

        tag(EIOTags.Items.SLICER_INCOMPATIBLE_AXE)
            .add(ItemIds.WOODEN_AXE);

        addBlockItemTags();
    }

    private void addIngotTags() {
        tag(EIOTags.Items.INGOTS_ENERGETIC_ALLOY).add(EIOItems.ENERGETIC_ALLOY_INGOT.key());
        tag(EIOTags.Items.INGOTS_VIBRANT_ALLOY).add(EIOItems.VIBRANT_ALLOY_INGOT.key());
        tag(EIOTags.Items.INGOTS_REDSTONE_ALLOY).add(EIOItems.REDSTONE_ALLOY_INGOT.key());
        tag(EIOTags.Items.INGOTS_CONDUCTIVE_ALLOY).add(EIOItems.CONDUCTIVE_ALLOY_INGOT.key());
        tag(EIOTags.Items.INGOTS_PULSATING_ALLOY).add(EIOItems.PULSATING_ALLOY_INGOT.key());
        tag(EIOTags.Items.INGOTS_DARK_STEEL).add(EIOItems.DARK_STEEL_INGOT.key());
        tag(EIOTags.Items.INGOTS_SOULARIUM).add(EIOItems.SOULARIUM_INGOT.key());
        tag(EIOTags.Items.INGOTS_END_STEEL).add(EIOItems.END_STEEL_INGOT.key());

        tag(Tags.Items.INGOTS)
            .addTag(EIOTags.Items.INGOTS_CONDUCTIVE_ALLOY)
            .addTag(EIOTags.Items.INGOTS_DARK_STEEL)
            .addTag(EIOTags.Items.INGOTS_END_STEEL)
            .addTag(EIOTags.Items.INGOTS_ENERGETIC_ALLOY)
            .addTag(EIOTags.Items.INGOTS_PULSATING_ALLOY)
            .addTag(EIOTags.Items.INGOTS_REDSTONE_ALLOY)
            .addTag(EIOTags.Items.INGOTS_SOULARIUM)
            .addTag(EIOTags.Items.INGOTS_VIBRANT_ALLOY);
    }

    private void addNuggetTags() {
        tag(EIOTags.Items.NUGGETS_ENERGETIC_ALLOY).add(EIOItems.ENERGETIC_ALLOY_NUGGET.key());
        tag(EIOTags.Items.NUGGETS_VIBRANT_ALLOY).add(EIOItems.VIBRANT_ALLOY_NUGGET.key());
        tag(EIOTags.Items.NUGGETS_REDSTONE_ALLOY).add(EIOItems.REDSTONE_ALLOY_NUGGET.key());
        tag(EIOTags.Items.NUGGETS_CONDUCTIVE_ALLOY).add(EIOItems.CONDUCTIVE_ALLOY_NUGGET.key());
        tag(EIOTags.Items.NUGGETS_PULSATING_ALLOY).add(EIOItems.PULSATING_ALLOY_NUGGET.key());
        tag(EIOTags.Items.NUGGETS_DARK_STEEL).add(EIOItems.DARK_STEEL_NUGGET.key());
        tag(EIOTags.Items.NUGGETS_SOULARIUM).add(EIOItems.SOULARIUM_NUGGET.key());
        tag(EIOTags.Items.NUGGETS_END_STEEL).add(EIOItems.END_STEEL_NUGGET.key());

        tag(Tags.Items.NUGGETS)
            .addTag(EIOTags.Items.NUGGETS_CONDUCTIVE_ALLOY)
            .addTag(EIOTags.Items.NUGGETS_DARK_STEEL)
            .addTag(EIOTags.Items.NUGGETS_END_STEEL)
            .addTag(EIOTags.Items.NUGGETS_ENERGETIC_ALLOY)
            .addTag(EIOTags.Items.NUGGETS_PULSATING_ALLOY)
            .addTag(EIOTags.Items.NUGGETS_REDSTONE_ALLOY)
            .addTag(EIOTags.Items.NUGGETS_SOULARIUM)
            .addTag(EIOTags.Items.NUGGETS_VIBRANT_ALLOY);
    }

    private void addCrystalTags() {
        tag(EIOTags.Items.GEMS_PULSATING_CRYSTAL).add(EIOItems.PULSATING_CRYSTAL.key());
        tag(EIOTags.Items.GEMS_VIBRANT_CRYSTAL).add(EIOItems.VIBRANT_CRYSTAL.key());
        tag(EIOTags.Items.GEMS_ENDER_CRYSTAL).add(EIOItems.ENDER_CRYSTAL.key());
        tag(EIOTags.Items.GEMS_ENTICING_CRYSTAL).add(EIOItems.ENTICING_CRYSTAL.key());
        tag(EIOTags.Items.GEMS_WEATHER_CRYSTAL).add(EIOItems.WEATHER_CRYSTAL.key());
        tag(EIOTags.Items.GEMS_PRESCIENT_CRYSTAL).add(EIOItems.PRESCIENT_CRYSTAL.key());

        tag(Tags.Items.GEMS)
            .addTag(EIOTags.Items.GEMS_PULSATING_CRYSTAL)
            .addTag(EIOTags.Items.GEMS_VIBRANT_CRYSTAL)
            .addTag(EIOTags.Items.GEMS_ENDER_CRYSTAL)
            .addTag(EIOTags.Items.GEMS_ENTICING_CRYSTAL)
            .addTag(EIOTags.Items.GEMS_WEATHER_CRYSTAL)
            .addTag(EIOTags.Items.GEMS_PRESCIENT_CRYSTAL);
    }

    private void addDustsTags() {
        tag(EIOTags.Items.DUSTS_COAL).add(EIOItems.POWDERED_COAL.key());
        tag(EIOTags.Items.DUSTS_IRON).add(EIOItems.POWDERED_IRON.key());
        tag(EIOTags.Items.DUSTS_GOLD).add(EIOItems.POWDERED_GOLD.key());
        tag(EIOTags.Items.DUSTS_COPPER).add(EIOItems.POWDERED_COPPER.key());
        tag(EIOTags.Items.DUSTS_TIN).add(EIOItems.POWDERED_TIN.key());
        tag(EIOTags.Items.DUSTS_ENDER).add(EIOItems.POWDERED_ENDER_PEARL.key());
        tag(EIOTags.Items.DUSTS_OBSIDIAN).add(EIOItems.POWDERED_OBSIDIAN.key());
        tag(EIOTags.Items.DUSTS_LAPIS).add(EIOItems.POWDERED_LAPIS_LAZULI.key());
        tag(EIOTags.Items.DUSTS_QUARTZ).add(EIOItems.POWDERED_QUARTZ.key());
        tag(EIOTags.Items.DUSTS_GRAINS_OF_INFINITY).add(EIOItems.GRAINS_OF_INFINITY.key());
        tag(EIOTags.Items.DUSTS_GRAINS_OF_PRESCIENCE).add(EIOItems.PRESCIENT_POWDER.key());
        tag(EIOTags.Items.DUSTS_GRAINS_OF_VIBRANCY).add(EIOItems.VIBRANT_POWDER.key());
        tag(EIOTags.Items.DUSTS_GRAINS_OF_PIZEALLITY).add(EIOItems.PULSATING_POWDER.key());
        tag(EIOTags.Items.DUSTS_GRAINS_OF_THE_END).add(EIOItems.ENDER_CRYSTAL_POWDER.key());

        tag(Tags.Items.DUSTS)
            .addTag(EIOTags.Items.DUSTS_COAL)
            .addTag(EIOTags.Items.DUSTS_LAPIS)
            .addTag(EIOTags.Items.DUSTS_QUARTZ)
            .addTag(EIOTags.Items.DUSTS_IRON)
            .addTag(EIOTags.Items.DUSTS_GOLD)
            .addTag(EIOTags.Items.DUSTS_COPPER)
            .addTag(EIOTags.Items.DUSTS_TIN)
            .addTag(EIOTags.Items.DUSTS_ENDER)
            .addTag(EIOTags.Items.DUSTS_OBSIDIAN)
            .addTag(EIOTags.Items.DUSTS_PRISMARINE)
            .addTag(EIOTags.Items.DUSTS_GRAINS_OF_INFINITY)
            .addTag(EIOTags.Items.DUSTS_GRAINS_OF_PRESCIENCE)
            .addTag(EIOTags.Items.DUSTS_GRAINS_OF_VIBRANCY)
            .addTag(EIOTags.Items.DUSTS_GRAINS_OF_PIZEALLITY)
            .addTag(EIOTags.Items.DUSTS_GRAINS_OF_THE_END);
    }

    private void addGearTags() {
        tag(EIOTags.Items.GEARS_IRON).add(EIOItems.GEAR_IRON.key());
        tag(EIOTags.Items.GEARS_ENERGIZED).add(EIOItems.GEAR_ENERGIZED.key());
        tag(EIOTags.Items.GEARS_VIBRANT).add(EIOItems.GEAR_VIBRANT.key());
        tag(EIOTags.Items.GEARS_DARK_STEEL).add(EIOItems.GEAR_DARK_STEEL.key());

        tag(EIOTags.Items.GEARS)
            .addTag(EIOTags.Items.GEARS_IRON)
            .addTag(EIOTags.Items.GEARS_VIBRANT)
            .addTag(EIOTags.Items.GEARS_ENERGIZED)
            .addTag(EIOTags.Items.GEARS_DARK_STEEL);
    }

    private void addCommonItems() {
        // Ensure common tags are populated
        tag(EIOTags.Items.DUSTS_PRISMARINE).add(ItemIds.PRISMARINE_SHARD);

        // TODO: I disagree with this, they're not really storage blocks..
        tag(EIOTags.BlockItems.STORAGE_BLOCKS_QUARTZ.item()).add(BlockItemIds.QUARTZ_BLOCK.item());
        tag(EIOTags.BlockItems.STORAGE_BLOCKS_AMETHYST.item()).add(BlockItemIds.AMETHYST_BLOCK.item());

        tag(EIOTags.Items.SILICON).add(EIOItems.SILICON.key());
        tag(EIOTags.Items.WRENCH).add(EIOItems.YETA_WRENCH.key());
    }

    private void addHideFacadesTags() {
        // TODO: 26.2: better way to get block item IDs
        tag(EIOTags.Items.HIDE_FACADES)
            .add(EIOItems.YETA_WRENCH.key())
            .add(EIOBlocks.CONDUIT_BUNDLE.asItem().builtInRegistryHolder().unwrapKey().orElseThrow());
    }

    private void addGliderTags() {
        tag(EIOTags.Items.GLIDER).add(EIOItems.GLIDER.key());
    }

    private void addReagentTags() {
        tag(EIOTags.Items.CROPS).addTag(Tags.Items.CROPS);
        tag(EIOTags.Items.SEEDS).addTag(Tags.Items.SEEDS);
        tag(EIOTags.Items.MEAT).addTag(ItemTags.MEAT);
        // 26.2-port: TagAppender.add() takes ResourceKey<T>[]; convert via builtInRegistryHolder().unwrapKey()
        tag(EIOTags.Items.EXPLOSIVES)
            .add(BlockItemIds.TNT.item())
            .add(ItemIds.FIREWORK_STAR)
            .add(ItemIds.FIREWORK_ROCKET)
            .add(ItemIds.FIRE_CHARGE)
            .add(ItemIds.GUNPOWDER);

        tag(EIOTags.Items.NATURAL_LIGHTS)
            .add(ItemIds.GLOWSTONE_DUST)
            .add(BlockItemIds.GLOWSTONE.item())
            .add(BlockItemIds.SEA_LANTERN.item())
            .add(BlockItemIds.SEA_PICKLE.item())
            .add(BlockItemIds.GLOW_LICHEN.item())
            .add(BlockItemIds.GLOW_BERRY_CROP.item())
            .add(ItemIds.GLOW_INK_SAC);

        tag(EIOTags.Items.SUNFLOWER)
            .add(BlockItemIds.SUNFLOWER.item())
            .add(BlockItemIds.TORCHFLOWER.item());

        tag(EIOTags.Items.BLAZE_POWDER).add(ItemIds.BLAZE_POWDER);
        tag(EIOTags.Items.AMETHYST).add(ItemIds.AMETHYST_SHARD);
        tag(EIOTags.Items.PRISMARINE).add(ItemIds.PRISMARINE_SHARD);

        tag(EIOTags.Items.CLOUD_COLD)
            .add(BlockItemIds.SNOW.item())
            .add(BlockItemIds.SNOW_BLOCK.item())
            .add(ItemIds.SNOWBALL)
            .add(BlockItemIds.ICE.item())
            .add(BlockItemIds.PACKED_ICE.item())
            .add(BlockItemIds.BLUE_ICE.item());

        // 26.2-port: Items.LIGHTNING_ROD is now a WeatheringCopperCollection<Item>
        tag(EIOTags.Items.LIGHTNING_ROD).add(BlockItemIds.LIGHTNING_ROD.weathering().pick(WeatheringCopper.WeatherState.UNAFFECTED).item());
        tag(EIOTags.Items.WIND_CHARGES).add(ItemIds.WIND_CHARGE);
    }

    private void addBlockItemTags() {
        // TODO: 26.2: better way to get block item IDs
        this.tag(EIOTags.BlockItems.BLOCKS_CONDUCTIVE_ALLOY.item()).add(EIOBlocks.CONDUCTIVE_ALLOY_BLOCK.asItem().builtInRegistryHolder().unwrapKey().orElseThrow());
        this.tag(EIOTags.BlockItems.BLOCKS_ENERGETIC_ALLOY.item()).add(EIOBlocks.ENERGETIC_ALLOY_BLOCK.asItem().builtInRegistryHolder().unwrapKey().orElseThrow());
        this.tag(EIOTags.BlockItems.BLOCKS_VIBRANT_ALLOY.item()).add(EIOBlocks.VIBRANT_ALLOY_BLOCK.asItem().builtInRegistryHolder().unwrapKey().orElseThrow());
        this.tag(EIOTags.BlockItems.BLOCKS_REDSTONE_ALLOY.item()).add(EIOBlocks.REDSTONE_ALLOY_BLOCK.asItem().builtInRegistryHolder().unwrapKey().orElseThrow());
        this.tag(EIOTags.BlockItems.BLOCKS_PULSATING_ALLOY.item()).add(EIOBlocks.PULSATING_ALLOY_BLOCK.asItem().builtInRegistryHolder().unwrapKey().orElseThrow());
        this.tag(EIOTags.BlockItems.BLOCKS_DARK_STEEL.item()).add(EIOBlocks.DARK_STEEL_BLOCK.asItem().builtInRegistryHolder().unwrapKey().orElseThrow());
        this.tag(EIOTags.BlockItems.BLOCKS_SOULARIUM.item()).add(EIOBlocks.SOULARIUM_BLOCK.asItem().builtInRegistryHolder().unwrapKey().orElseThrow());
        this.tag(EIOTags.BlockItems.BLOCKS_END_STEEL.item()).add(EIOBlocks.END_STEEL_BLOCK.asItem().builtInRegistryHolder().unwrapKey().orElseThrow());

        var fusedQuartzTag = tag(EIOTags.BlockItems.FUSED_QUARTZ.item());
        var enlightenedFusedQuartzTag = tag(EIOTags.BlockItems.ENLIGHTENED_FUSED_QUARTZ.item());
        var darkFusedQuartzTag = tag(EIOTags.BlockItems.DARK_FUSED_QUARTZ.item());
        var clearGlassTag = tag(EIOTags.BlockItems.CLEAR_GLASS.item());

        var glassBlockCollections = EIOBlocks.GLASS_BLOCKS.entrySet()
            .stream()
            .sorted(Comparator.comparing(a -> a.getKey().glassName()))
            .map(Map.Entry::getValue)
            .toList();

        for (var glassBlocks : glassBlockCollections) {
            var glassItems = new ArrayList<>(glassBlocks.getAllBlocks()
                .sorted(Comparator.comparing(DeferredHolder::key))
                .map(DeferredHolder::get)
                .toList());

            // TODO: 26.2: better way to get block item IDs
            for (var block : glassItems) {
                if (block.glassIdentifier().explosionResistance()) {
                    fusedQuartzTag.add(block.asItem().builtInRegistryHolder().unwrapKey().orElseThrow());

                    if (block.glassIdentifier().lighting() == GlassLighting.EMITTING) {
                        enlightenedFusedQuartzTag.add(block.asItem().builtInRegistryHolder().unwrapKey().orElseThrow());
                    }

                    if (block.glassIdentifier().lighting() == GlassLighting.BLOCKING) {
                        darkFusedQuartzTag.add(block.asItem().builtInRegistryHolder().unwrapKey().orElseThrow());
                    }
                } else {
                    clearGlassTag.add(block.asItem().builtInRegistryHolder().unwrapKey().orElseThrow());
                }
                this.tag(EIOTags.Items.GLASS_TAGS.get(block.glassIdentifier())).add(block.asItem().builtInRegistryHolder().unwrapKey().orElseThrow());
            }
        }
    }
}
