package com.enderio.enderio.datagen.common.loot;

import com.enderio.enderio.EnderIO;
import com.enderio.enderio.api.EnderIOAPI;
import com.enderio.enderio.content.broken_spawner.BrokenSpawnerLootModifier;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchBlock;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.AddTableLootModifier;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

public class EIOLootModifiersProvider extends GlobalLootModifierProvider {

    public EIOLootModifiersProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output.withModId(EnderIOAPI.MOD_ID), registries);
    }

    @Override
    protected void start() {
        // TODO: NEO-PORT: neoforge:global_loot_modifiers file gets overwritten when
        // armory is enabled.

        add("broken_spawner", new BrokenSpawnerLootModifier(
            Optional.of(Holder.direct(MatchBlock.blockMatches(registries.lookupOrThrow(Registries.BLOCK), Blocks.SPAWNER).build())),
            IGlobalLootModifier.DEFAULT_PRIORITY));

        // TODO: Rarer loot, like nether and ancient city.
        // Can wait until a further balance pass, maybe once we have tools and armor in.
        modifyChestLoot("common_loot", Stream.of("chests/abandoned_mineshaft",
//            "chests/ancient_city",
//            "chests/ancient_city_ice_box",
//            "chests/bastion_bridge",
//            "chests/bastion_hoglin_stable",
//            "chests/bastion_other",
//            "chests/bastion_treasure",
                "chests/buried_treasure", "chests/desert_pyramid", "chests/end_city_treasure", "chests/igloo_chest",
                "chests/jungle_temple", "chests/jungle_temple_dispenser",
//            "chests/nether_bridge",
                "chests/pillager_outpost", "chests/ruined_portal", "chests/shipwreck_map", "chests/shipwreck_supply",
                "chests/shipwreck_treasure", "chests/simple_dungeon", "chests/stronghold_corridor",
                "chests/stronghold_crossing", "chests/stronghold_library", "chests/underwater_ruin_big",
                "chests/underwater_ruin_small", "chests/woodland_mansion"));

        modifyChestLoot("alloy_loot", Stream.of("chests/village/village_armorer", "chests/village/village_toolsmith",
                "chests/village/village_weaponsmith"));
    }

    private void modifyChestLoot(String modifierName, Stream<String> targets) {
        var mappedTargetConditions = targets.map(r -> LootTableIdCondition.builder(Identifier.parse(r)))
                .toArray(LootTableIdCondition.Builder[]::new);
        add(modifierName,
                new AddTableLootModifier(
                    Optional.of(Holder.direct(AnyOfCondition.anyOf(mappedTargetConditions).build())),
                    IGlobalLootModifier.DEFAULT_PRIORITY,
                    ResourceKey.create(Registries.LOOT_TABLE, EnderIO.id("chests/" + modifierName))));
    }
}
