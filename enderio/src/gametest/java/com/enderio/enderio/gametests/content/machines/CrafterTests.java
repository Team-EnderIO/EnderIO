package com.enderio.enderio.gametests.content.machines;

import com.enderio.enderio.content.storage.crafter.CrafterBlockEntity;
import com.enderio.enderio.gametests.util.EnderGameTestHelper;
import com.enderio.enderio.init.EIOBlocks;
import com.enderio.enderio.init.EIOItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.testframework.DynamicTest;
import net.neoforged.testframework.annotation.ForEachTest;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.GameTest;
import net.neoforged.testframework.gametest.StructureTemplateBuilder;

import java.util.List;

@ForEachTest(groups = "content.machines.crafter")
public class CrafterTests {
    @GameTest
    @TestHolder(description = "The crafter's output must not exceed the item's maximum stack size.")
    public static void crafterOutputRespectsMaxStackSize(final DynamicTest test) {
        test.registerGameTestTemplate(() -> StructureTemplateBuilder.withSize(1, 1, 1).set(0, 0, 0, EIOBlocks.CRAFTER.get().defaultBlockState()));

        // Oak signs: 3 per craft, stack to 16.
        // @formatter:off
        List<Item> signs = List.of(
            Items.OAK_PLANKS, Items.OAK_PLANKS, Items.OAK_PLANKS,
            Items.OAK_PLANKS, Items.OAK_PLANKS, Items.OAK_PLANKS,
            Items.AIR, Items.STICK, Items.AIR);
        // @formatter:on

        test.onGameTest(EnderGameTestHelper.class, helper -> {
            var crafter = helper.getBlockEntity(0, 0, 0, CrafterBlockEntity.class);

            helper.startSequence().thenExecute(() -> {
                helper.insertIntoContainer(0, 0, 0, EIOItems.OCTADIC_CAPACITOR.get(), 1);
                helper.provideEnergy(0, 0, 0, 10000);

                // Set max result already
                crafter.getInventory().setStack(CrafterBlockEntity.OUTPUT, new ItemStack(Items.OAK_SIGN, 16));

                // Setup recipe ghost *and* inputs
                setCrafterRecipe(crafter, signs);
            }).thenExecuteAfter(45, () -> {
                // Ensure no more signs were crafted as the slot is already full
                var output = crafter.getInventory().getStack(CrafterBlockEntity.OUTPUT);
                if (output.getCount() > output.getMaxStackSize()) {
                    throw helper.assertionException("Output holds " + output.getCount() + " oak signs, which only stack to " + output.getMaxStackSize());
                }

                // Make room for exactly one more craft
                crafter.getInventory().setStack(CrafterBlockEntity.OUTPUT, new ItemStack(Items.OAK_SIGN, 13));
            }).thenExecuteAfter(45, () -> {
                // Ensure the crafter still merges into the output when there is space
                var output = crafter.getInventory().getStack(CrafterBlockEntity.OUTPUT);
                if (output.getCount() != 16) {
                    throw helper.assertionException("Expected 16 oak signs after merging a craft, but output holds " + output.getCount());
                }
            }).thenSucceed();
        });
    }

    /**
     * Sets the crafter's template and fills its input grid to match.
     */
    private static void setCrafterRecipe(CrafterBlockEntity crafter, List<Item> grid) {
        var inventory = crafter.getInventory();
        for (int i = 0; i < 9; i++) {
            inventory.setStack(CrafterBlockEntity.GHOST.slot(i), new ItemStack(grid.get(i)));
        }
        for (int i = 0; i < 9; i++) {
            inventory.setStack(CrafterBlockEntity.INPUT.slot(i), new ItemStack(grid.get(i)));
        }
    }
}
