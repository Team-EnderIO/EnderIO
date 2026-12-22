package com.enderio.enderio.foundation.tag;

import com.enderio.enderio.EnderIO;
import com.enderio.enderio.content.glass.GlassCollisionPredicate;
import com.enderio.enderio.content.glass.GlassIdentifier;
import com.enderio.enderio.content.glass.GlassLighting;
import net.minecraft.Util;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;

import java.util.HashMap;
import java.util.Map;

public class EIOTags {

    public static final String COMMON = "c";

    public static class Items {
        public static final TagKey<Item> HIDE_FACADES = tag("enderio/hide_facades");

        public static final TagKey<Item> WRENCH = commonTag("tools/wrench");
        public static final TagKey<Item> GLIDER = tag("tools/glider");

        public static final TagKey<Item> DUSTS_LAPIS = commonTag("dusts/lapis");
        public static final TagKey<Item> DUSTS_COAL = commonTag("dusts/coal");
        public static final TagKey<Item> DUSTS_IRON = commonTag("dusts/iron");
        public static final TagKey<Item> DUSTS_GOLD = commonTag("dusts/gold");
        public static final TagKey<Item> DUSTS_COPPER = commonTag("dusts/copper");
        public static final TagKey<Item> DUSTS_ENDER = commonTag("dusts/ender_pearl");
        public static final TagKey<Item> DUSTS_OBSIDIAN = commonTag("dusts/obsidian");
        public static final TagKey<Item> DUSTS_QUARTZ = commonTag("dusts/quartz");
        public static final TagKey<Item> DUSTS_SULFUR = commonTag("dusts/sulfur");
        public static final TagKey<Item> DUSTS_PRISMARINE = commonTag("dusts/prismarine");

        public static final TagKey<Item> ORES_ALUMINUM = commonTag("ores/aluminum");
        public static final TagKey<Item> INGOTS_ALUMINUM = commonTag("ingots/aluminum");
        public static final TagKey<Item> DUSTS_ALUMINUM = commonTag("dusts/aluminum");
        public static final TagKey<Item> RAW_MATERIALS_ALUMINUM = commonTag("raw_materials/aluminum");

        public static final TagKey<Item> ORES_OSMIUM = commonTag("ores/osmium");
        public static final TagKey<Item> INGOTS_OSMIUM = commonTag("ingots/osmium");
        public static final TagKey<Item> DUSTS_OSMIUM = commonTag("dusts/osmium");
        public static final TagKey<Item> RAW_MATERIALS_OSMIUM = commonTag("raw_materials/osmium");

        public static final TagKey<Item> ORES_TIN = commonTag("ores/tin");
        public static final TagKey<Item> INGOTS_TIN = commonTag("ingots/tin");
        public static final TagKey<Item> DUSTS_TIN = commonTag("dusts/tin");
        public static final TagKey<Item> RAW_MATERIALS_TIN = commonTag("raw_materials/tin");

        public static final TagKey<Item> ORES_URANIUM = commonTag("ores/uranium");
        public static final TagKey<Item> INGOTS_URANIUM = commonTag("ingots/uranium");
        public static final TagKey<Item> DUSTS_URANIUM = commonTag("dusts/uranium");
        public static final TagKey<Item> RAW_MATERIALS_URANIUM = commonTag("raw_materials/uranium");

        public static final TagKey<Item> ORES_LEAD = commonTag("ores/lead");
        public static final TagKey<Item> INGOTS_LEAD = commonTag("ingots/lead");
        public static final TagKey<Item> DUSTS_LEAD = commonTag("dusts/lead");
        public static final TagKey<Item> RAW_MATERIALS_LEAD = commonTag("raw_materials/lead");

        public static final TagKey<Item> DUSTS_GRAINS_OF_INFINITY = commonTag("dusts/grains_of_infinity");
        public static final TagKey<Item> DUSTS_GRAINS_OF_PRESCIENCE = commonTag("dusts/grains_of_prescience");
        public static final TagKey<Item> DUSTS_GRAINS_OF_VIBRANCY = commonTag("dusts/grains_of_vibrancy");
        public static final TagKey<Item> DUSTS_GRAINS_OF_PIZEALLITY = commonTag("dusts/grains_of_pizeallity");
        public static final TagKey<Item> DUSTS_GRAINS_OF_THE_END = commonTag("dusts/grains_of_the_end");

        public static final TagKey<Item> GEMS_PULSATING_CRYSTAL = commonTag("gems/pulsating_crystal");
        public static final TagKey<Item> GEMS_VIBRANT_CRYSTAL = commonTag("gems/vibrant_crystal");
        public static final TagKey<Item> GEMS_ENDER_CRYSTAL = commonTag("gems/ender_crystal");
        public static final TagKey<Item> GEMS_ENTICING_CRYSTAL = commonTag("gems/enticing_crystal");
        public static final TagKey<Item> GEMS_WEATHER_CRYSTAL = commonTag("gems/weather_crystal");
        public static final TagKey<Item> GEMS_PRESCIENT_CRYSTAL = commonTag("gems/prescient_crystal");

        public static final TagKey<Item> INGOTS_CONDUCTIVE_ALLOY = commonTag("ingots/conductive_alloy");
        public static final TagKey<Item> INGOTS_DARK_STEEL = commonTag("ingots/dark_steel");
        public static final TagKey<Item> INGOTS_END_STEEL = commonTag("ingots/end_steel");
        public static final TagKey<Item> INGOTS_ENERGETIC_ALLOY = commonTag("ingots/energetic_alloy");
        public static final TagKey<Item> INGOTS_PULSATING_ALLOY = commonTag("ingots/pulsating_alloy");
        public static final TagKey<Item> INGOTS_REDSTONE_ALLOY = commonTag("ingots/redstone_alloy");
        public static final TagKey<Item> INGOTS_SOULARIUM = commonTag("ingots/soularium");
        public static final TagKey<Item> INGOTS_VIBRANT_ALLOY = commonTag("ingots/vibrant_alloy");

        public static final TagKey<Item> NUGGETS_CONDUCTIVE_ALLOY = commonTag("nuggets/conductive_alloy");
        public static final TagKey<Item> NUGGETS_DARK_STEEL = commonTag("nuggets/dark_steel");
        public static final TagKey<Item> NUGGETS_END_STEEL = commonTag("nuggets/end_steel");
        public static final TagKey<Item> NUGGETS_ENERGETIC_ALLOY = commonTag("nuggets/energetic_alloy");
        public static final TagKey<Item> NUGGETS_PULSATING_ALLOY = commonTag("nuggets/pulsating_alloy");
        public static final TagKey<Item> NUGGETS_REDSTONE_ALLOY = commonTag("nuggets/redstone_alloy");
        public static final TagKey<Item> NUGGETS_SOULARIUM = commonTag("nuggets/soularium");
        public static final TagKey<Item> NUGGETS_VIBRANT_ALLOY = commonTag("nuggets/vibrant_alloy");

        public static final TagKey<Item> INSULATION_METAL = tag("insulation_metals");

        public static final TagKey<Item> SILICON = commonTag("silicon");
        public static final TagKey<Item> GEARS = commonTag("gears");
        public static final TagKey<Item> GEARS_IRON = commonTag("gears/iron");
        public static final TagKey<Item> GEARS_ENERGIZED = commonTag("gears/energized");
        public static final TagKey<Item> GEARS_VIBRANT = commonTag("gears/vibrant");
        public static final TagKey<Item> GEARS_DARK_STEEL = commonTag("gears/dark_steel");

        public static final TagKey<Item> FUSED_QUARTZ = commonTag("glass_blocks/fused_quartz");
        public static final TagKey<Item> ENLIGHTENED_FUSED_QUARTZ = commonTag("glass_blocks/enlighted_fused_quartz");
        public static final TagKey<Item> DARK_FUSED_QUARTZ = commonTag("glass_blocks/dark_fused_quartz");
        public static final TagKey<Item> CLEAR_GLASS = commonTag("glass_blocks/clear");

        public static final TagKey<Item> BROKEN_SPAWNER_BLACKLIST = tag("blacklists/broken_spawner");
        public static final TagKey<Item> ELECTROMAGNET_BLACKLIST = tag("blacklists/electromagnet");

        public static final TagKey<Item> BLOCKS_CONDUCTIVE_ALLOY = commonTag("storage_blocks/conductive_alloy");
        public static final TagKey<Item> BLOCKS_DARK_STEEL = commonTag("storage_blocks/dark_steel");
        public static final TagKey<Item> BLOCKS_END_STEEL = commonTag("storage_blocks/end_steel");
        public static final TagKey<Item> BLOCKS_ENERGETIC_ALLOY = commonTag("storage_blocks/energetic_alloy");
        public static final TagKey<Item> BLOCKS_PULSATING_ALLOY = commonTag("storage_blocks/pulsating_alloy");
        public static final TagKey<Item> BLOCKS_REDSTONE_ALLOY = commonTag("storage_blocks/redstone_alloy");
        public static final TagKey<Item> BLOCKS_SOULARIUM = commonTag("storage_blocks/soularium");
        public static final TagKey<Item> BLOCKS_VIBRANT_ALLOY = commonTag("storage_blocks/vibrant_alloy");

        public static final TagKey<Item> STORAGE_BLOCKS_QUARTZ = commonTag("storage_blocks/quartz");
        public static final TagKey<Item> STORAGE_BLOCKS_AMETHYST = commonTag("storage_blocks/amethyst");

        public static final Map<GlassIdentifier, TagKey<Item>> GLASS_TAGS = createGlassTags();

        public static final TagKey<Item> SEEDS = tag("seeds");
        public static final TagKey<Item> CROPS = tag("crops");
        public static final TagKey<Item> MEAT = tag("meat");
        public static final TagKey<Item> EXPLOSIVES = tag("explosives");
        public static final TagKey<Item> BLAZE_POWDER = tag("blaze_powder");
        public static final TagKey<Item> NATURAL_LIGHTS = tag("natural_lights");
        public static final TagKey<Item> SUNFLOWER = tag("sunflower");
        public static final TagKey<Item> AMETHYST = tag("amethyst");
        public static final TagKey<Item> CLOUD_COLD = tag("cloud_cold");
        public static final TagKey<Item> PRISMARINE = tag("prismarine");
        public static final TagKey<Item> LIGHTNING_ROD = tag("lightning_rod");
        public static final TagKey<Item> WIND_CHARGES = tag("wind_charges");

        // region Armory

        public static final TagKey<Item> DARK_STEEL_UPGRADABLE = tag("dark_steel_upgradable");
        public static final TagKey<Item> DARK_STEEL_UPGRADABLE_TOOLS = tag("dark_steel_upgradable_tools");
        public static final TagKey<Item> DARK_STEEL_UPGRADABLE_ARMOR = tag("dark_steel_upgradable_armor");
        public static final TagKey<Item> DARK_STEEL_UPGRADABLE_HELMETS = tag("dark_steel_upgradable_helmets");
        public static final TagKey<Item> DARK_STEEL_UPGRADABLE_CHESTPLATES = tag("dark_steel_upgradable_chestplates");
        public static final TagKey<Item> DARK_STEEL_UPGRADABLE_LEGGINGS = tag("dark_steel_upgradable_leggings");
        public static final TagKey<Item> DARK_STEEL_UPGRADABLE_BOOTS = tag("dark_steel_upgradable_boots");

        // endregion

        public static Map<GlassIdentifier, TagKey<Item>> createGlassTags() {
            Map<GlassIdentifier, TagKey<Item>> map = new HashMap<>();
            for (GlassLighting lighting : GlassLighting.values()) {
                for (GlassCollisionPredicate collisionPredicate : GlassCollisionPredicate.values()) {
                    for (Boolean isFused : new boolean[] { false, true }) {
                        GlassIdentifier identifier = new GlassIdentifier(lighting, collisionPredicate, isFused);
                        map.put(identifier, tag(identifier.glassName()));
                    }
                }
            }
            return map;
        }

        private static TagKey<Item> commonTag(String name) {
            return ItemTags.create(ResourceLocation.fromNamespaceAndPath(COMMON, name));
        }

        private static TagKey<Item> tag(String name) {
            return ItemTags.create(EnderIO.rl(name));
        }
    }

    public static class Blocks {
        public static final TagKey<Block> FUSED_QUARTZ = commonTag("glass_blocks/fused_quartz");
        public static final TagKey<Block> ENLIGHTENED_FUSED_QUARTZ = commonTag("glass_blocks/enlighted_fused_quartz");
        public static final TagKey<Block> DARK_FUSED_QUARTZ = commonTag("glass_blocks/dark_fused_quartz");
        public static final TagKey<Block> CLEAR_GLASS = commonTag("glass_blocks/clear_glass");

        public static final Map<DyeColor, TagKey<Block>> CTM_GLASS_COLOR = Util.make(() -> {
            HashMap<DyeColor, TagKey<Block>> map = new HashMap<>();
            for (DyeColor color : DyeColor.values()) {
                map.put(color, tag("ctm_blocks/glass_blocks/" + color.getName()));
            }
            return map;
        });
        public static final TagKey<Block> CTM_CLEAR_GLASS = tag("ctm_blocks/glass_blocks/clear_glass");


        public static final TagKey<Block> BLOCKS_CONDUCTIVE_ALLOY = commonTag("storage_blocks/conductive_alloy");
        public static final TagKey<Block> BLOCKS_DARK_STEEL = commonTag("storage_blocks/dark_steel");
        public static final TagKey<Block> BLOCKS_END_STEEL = commonTag("storage_blocks/end_steel");
        public static final TagKey<Block> BLOCKS_ENERGETIC_ALLOY = commonTag("storage_blocks/energetic_alloy");
        public static final TagKey<Block> BLOCKS_PULSATING_ALLOY = commonTag("storage_blocks/pulsating_alloy");
        public static final TagKey<Block> BLOCKS_REDSTONE_ALLOY = commonTag("storage_blocks/redstone_alloy");
        public static final TagKey<Block> BLOCKS_SOULARIUM = commonTag("storage_blocks/soularium");
        public static final TagKey<Block> BLOCKS_VIBRANT_ALLOY = commonTag("storage_blocks/vibrant_alloy");

        // TODO: Needs a better name?
        public static final TagKey<Block> BLOCKS_TELEPORTATION = tag("blocks_travel_when_stood_on");

        public static final TagKey<Block> REDSTONE_CONNECTABLE = tag("redstone_connectable");

        public static final TagKey<Block> RANGE_EXTENDER = tag("range_extender");
        public static final TagKey<Block> MIND_KILLER = tag("mind_killer");

        public static final TagKey<Block> INCORRECT_FOR_DARK_STEEL_TOOL = tag("incorrect_for_dark_steel_tool");
        public static final TagKey<Block> INCORRECT_FOR_END_STEEL_TOOL = tag("incorrect_for_end_steel_tool");

        // Blocks the explosive upgrade's area mining is allowed to break.
        public static final TagKey<Block> AREA_MINING_TARGETS = tag("area_mining_targets");
        
        
        // Harvestable crops that have a stem.
        // TODO: remove in 26.1
        public static final TagKey<Block> CROPS_WITH_STEM = tag("stem_crop");

        private static TagKey<Block> commonTag(String name) {
            return BlockTags.create(ResourceLocation.fromNamespaceAndPath(COMMON, name));
        }

        private static TagKey<Block> tag(String name) {
            return BlockTags.create(EnderIO.rl(name));
        }
    }

    public static class Fluids {
        public static final TagKey<Fluid> COLD_FIRE_IGNITER_FUEL = tag("fluid_fuel/cold_fire_igniter");
        public static final TagKey<Fluid> STAFF_OF_LEVITY_FUEL = tag("fluid_fuel/staff_of_levity");
        public static final TagKey<Fluid> SOLAR_PANEL_LIGHT = tag("solar_panel_light");
        public static final TagKey<Fluid> SOLAR_PANEL_DARK = tag("solar_panel_dark");

        private static TagKey<Fluid> commonTag(String name) {
            return FluidTags.create(ResourceLocation.fromNamespaceAndPath(COMMON, name));
        }

        private static TagKey<Fluid> tag(String name) {
            return FluidTags.create(EnderIO.rl(name));
        }
    }

    public static class EntityTypes {
        // TODO: 1.22: Rename allow/deny list.
        public static final TagKey<EntityType<?>> SPAWNER_BLACKLIST = tag("spawner_blacklist");
        public static final TagKey<EntityType<?>> SPAWNER_WHITELIST = tag("spawner_whitelist");
        public static final TagKey<EntityType<?>> SOUL_VIAL_WHITELIST = tag("soul_vial_whitelist");
        public static final TagKey<EntityType<?>> SOUL_VIAL_BLACKLIST = tag("soul_vial_blacklist");

        private static TagKey<EntityType<?>> tag(String name) {
            return TagKey.create(Registries.ENTITY_TYPE, EnderIO.rl(name));
        }

    }
}
