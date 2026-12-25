package com.enderio.enderio.gametests.machines;

import com.enderio.enderio.config.machines.MachinesConfig;
import com.enderio.enderio.api.components.GrindingBallData;
import com.enderio.enderio.content.machines.sag_mill.SagMillingRecipe;
import com.enderio.enderio.gametests.util.EnderGameTestHelper;
import com.enderio.enderio.init.EIOBlocks;
import com.enderio.enderio.init.EIOItems;
import com.enderio.enderio.init.EIORecipeTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.testframework.DynamicTest;
import net.neoforged.testframework.annotation.ForEachTest;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.GameTest;
import net.neoforged.testframework.gametest.StructureTemplateBuilder;

@ForEachTest(groups = "machines.sag_mill")
public class SagMillTests {

    @GameTest
    @TestHolder(description = "Tests that the SAG Mill can process stone to cobblestone.")
    public static void testSagMillStoneGrinding(final DynamicTest test) {
        test.registerGameTestTemplate(() -> StructureTemplateBuilder.withSize(1, 1, 1)
            .set(0, 0, 0, EIOBlocks.SAG_MILL.get().defaultBlockState()));

        int energyToAdd = 10000;
        test.onGameTest(EnderGameTestHelper.class, helper -> {
            helper.startSequence()
                .thenExecute(() -> {
                    // Insert the capacitor and fill with energy.
                    helper.insertIntoContainer(0, 0, 0, EIOItems.OCTADIC_CAPACITOR.get(), 1);
                    helper.provideEnergyExact(0, 0, 0, energyToAdd);
                })
                // Insert cobblestone for grinding
                .thenExecute(() -> helper.insertIntoContainer(0, 0, 0, Items.STONE, 2))
                // Wait for processing
                .thenExecuteAfter(40, () -> {
                    // Verify input was consumed
                    helper.assertContainerHasExactly(0, 0, 0, Items.STONE, 0);

                    // Should get gravel output from cobblestone
                    helper.assertContainerHasExactly(0, 0, 0, Items.COBBLESTONE, 2);

                    // Ensure energy was consumed correctly
                    var input = new SagMillingRecipe.Input(new ItemStack(Items.STONE, 1), GrindingBallData.IDENTITY);
                    var recipe = helper.getLevel().recipeAccess().getRecipeFor(EIORecipeTypes.SAG_MILLING.get(), input, helper.getLevel()).orElseThrow();
                    helper.assertCraftingEnergyUsed(0, 0, 0, energyToAdd, recipe.value().getOperationTime(input),
                        MachinesConfig.COMMON.ENERGY.SAG_MILL_USAGE.get(), 2);
                })
                .thenSucceed();
        });
    }

    //TODO can we properly handle conditional outputs?
    @GameTest
    @TestHolder(description = "Tests that the SAG Mill can process copper ore to raw copper.")
    public static void testSagMillCopperOreGrinding(final DynamicTest test) {
        test.registerGameTestTemplate(() -> StructureTemplateBuilder.withSize(1, 1, 1)
            .set(0, 0, 0, EIOBlocks.SAG_MILL.get().defaultBlockState()));

        int energyToAdd = 10000;
        test.onGameTest(EnderGameTestHelper.class, helper -> {
            helper.startSequence()
                .thenExecute(() -> {
                    // Insert the capacitor and fill with energy.
                    helper.insertIntoContainer(0, 0, 0, EIOItems.OCTADIC_CAPACITOR.get(), 1);
                    helper.provideEnergyExact(0, 0, 0, energyToAdd);
                })
                // Insert copper ore for grinding
                .thenExecute(() -> helper.insertIntoContainer(0, 0, 0, Items.COPPER_ORE, 2))
                // Wait for processing
                .thenExecuteAfter(40, () -> {
                    // Verify input was consumed
                    helper.assertContainerHasExactly(0, 0, 0, Items.COPPER_ORE, 0);

                    // Should get raw copper output from copper ore
                    helper.assertContainerHasAtleast(0, 0, 0, Items.RAW_COPPER, 2);

                    // Ensure energy was consumed correctly
                    var input = new SagMillingRecipe.Input(new ItemStack(Items.COPPER_ORE, 1), GrindingBallData.IDENTITY);
                    var recipe = helper.getLevel().recipeAccess().getRecipeFor(EIORecipeTypes.SAG_MILLING.get(), input, helper.getLevel()).orElseThrow();
                    helper.assertCraftingEnergyUsed(0, 0, 0, energyToAdd, recipe.value().getOperationTime(input),
                        MachinesConfig.COMMON.ENERGY.SAG_MILL_USAGE.get(), 2);
                })
                .thenSucceed();
        });
    }

    @GameTest
    @TestHolder(description = "Tests that the SAG Mill can process raw copper to copper dust.")
    public static void testSagMillRawCopperGrinding(final DynamicTest test) {
        test.registerGameTestTemplate(() -> StructureTemplateBuilder.withSize(1, 1, 1)
            .set(0, 0, 0, EIOBlocks.SAG_MILL.get().defaultBlockState()));

        int energyToAdd = 10000;
        test.onGameTest(EnderGameTestHelper.class, helper -> {
            helper.startSequence()
                .thenExecute(() -> {
                    // Insert the capacitor and fill with energy.
                    helper.insertIntoContainer(0, 0, 0, EIOItems.OCTADIC_CAPACITOR.get(), 1);
                    helper.provideEnergyExact(0, 0, 0, energyToAdd);
                })
                // Insert raw copper for grinding
                .thenExecute(() -> helper.insertIntoContainer(0, 0, 0, Items.RAW_COPPER, 2))
                // Wait for processing
                .thenExecuteAfter(40, () -> {
                    // Verify input was consumed
                    helper.assertContainerHasExactly(0, 0, 0, Items.RAW_COPPER, 0);

                    // Should get powedered copper output from raw copper
                    helper.assertContainerHasAtleast(0, 0, 0, EIOItems.POWDERED_COPPER.asItem(), 2);

                    // Ensure energy was consumed correctly
                    var input = new SagMillingRecipe.Input(new ItemStack(Items.RAW_COPPER, 1), GrindingBallData.IDENTITY);
                    var recipe = helper.getLevel().recipeAccess().getRecipeFor(EIORecipeTypes.SAG_MILLING.get(), input, helper.getLevel()).orElseThrow();
                    helper.assertCraftingEnergyUsed(0, 0, 0, energyToAdd, recipe.value().getOperationTime(input),
                        MachinesConfig.COMMON.ENERGY.SAG_MILL_USAGE.get(), 2);
                })
                .thenSucceed();
        });
    }
}

