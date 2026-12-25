package com.enderio.enderio.tests.content.machines.alloy;

import com.enderio.enderio.config.machines.MachinesConfig;
import com.enderio.enderio.content.machines.alloy.AlloySmeltingRecipeManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.testframework.junit.EphemeralTestServerProvider;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(EphemeralTestServerProvider.class)
public class AlloySmeltingRecipeManagerTests {

    @Test
    public void vanillaSmeltingCost_MatchesConfig_WhenUsageChanges(MinecraftServer server) {
        // Arrange.
        var usage = MachinesConfig.COMMON.ENERGY.ALLOY_SMELTER_USAGE;
        int configuredCost = MachinesConfig.COMMON.ENERGY.ALLOY_SMELTER_VANILLA_ITEM_ENERGY.get();
        var recipe = server.getRecipeManager().recipeMap().byType(RecipeType.SMELTING).iterator().next().value();

        int originalUsage = usage.get();
        try {
            usage.set(originalUsage * 2);

            // Act.
            var wrapper = AlloySmeltingRecipeManager.createWrapper(recipe);

            // Assert - total energy is the operation time multiplied by the usage.
            Assertions.assertEquals(configuredCost, wrapper.operationTime() * usage.get(), usage.get());
        } finally {
            usage.set(originalUsage);
        }
    }
}
