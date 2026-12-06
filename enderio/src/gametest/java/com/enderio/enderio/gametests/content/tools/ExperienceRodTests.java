package com.enderio.enderio.gametests.content.tools;

import com.enderio.enderio.foundation.util.ExperienceUtil;
import com.enderio.enderio.gametests.util.EnderGameTestHelper;
import com.enderio.enderio.init.EIOBlocks;
import com.enderio.enderio.init.EIOFluids;
import com.enderio.enderio.init.EIOItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.testframework.DynamicTest;
import net.neoforged.testframework.annotation.ForEachTest;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.StructureTemplateBuilder;

@ForEachTest(groups = "content.tools.experience_rod")
public class ExperienceRodTests {
    @GameTest
    @TestHolder(description = "Taking XP from a tank with the experience rod must give the player everything that was removed.")
    public static void experienceRodConservesXp(final DynamicTest test) {
        test.registerGameTestTemplate(() -> StructureTemplateBuilder.withSize(1, 1, 1)
            .set(0, 0, 0, EIOBlocks.FLUID_TANK.get().defaultBlockState()));

        test.onGameTest(EnderGameTestHelper.class, helper -> {
            // Exactly the amount the rod asks for in one use: the next level's worth of XP.
            int xpStored = ExperienceUtil.getXpNeededForNextLevel(0);
            int fluidStored = xpStored * ExperienceUtil.EXP_TO_FLUID;

            runRodScenario(helper, fluidStored, xpStored, 0);
        });
    }

    @GameTest
    @TestHolder(description = "The experience rod must leave any fractional XP in the tank rather than losing it.")
    public static void experienceRodKeepsFractionalXp(final DynamicTest test) {
        test.registerGameTestTemplate(() -> StructureTemplateBuilder.withSize(1, 1, 1)
            .set(0, 0, 0, EIOBlocks.FLUID_TANK.get().defaultBlockState()));

        test.onGameTest(EnderGameTestHelper.class, helper -> {
            // A fresh player asks for 7 XP (140 mB). Store 1 mB less than that (139 mB).
            // Only whole XP points can be taken: 6 XP (120 mB), leaving 19 mB in the tank.
            int xpRequested = ExperienceUtil.getXpNeededForNextLevel(0);
            runRodScenario(helper, xpRequested * ExperienceUtil.EXP_TO_FLUID - 1, xpRequested - 1, ExperienceUtil.EXP_TO_FLUID - 1);
        });
    }

    /**
     * Fills the tank, uses the experience rod on it with a fresh player and checks the outcome.
     */
    private static void runRodScenario(EnderGameTestHelper helper, int fluidStored, int expectedXp, int expectedFluidLeft) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var xpJuice = EIOFluids.XP_JUICE.source().get();

        helper.startSequence()
            .thenExecute(() -> helper.fillContainer(0, 1, 0, new FluidStack(xpJuice, fluidStored)))
            .thenExecute(() -> {
                var rod = new ItemStack(EIOItems.EXPERIENCE_ROD.get());
                var pos = helper.absolutePos(new BlockPos(0, 1, 0));
                var hit = new BlockHitResult(pos.getCenter(), Direction.UP, pos, false);
                rod.getItem().onItemUseFirst(rod, new UseOnContext(helper.getLevel(), player, InteractionHand.MAIN_HAND, rod, hit));
            })
            .thenExecute(() -> {
                long fluidLeft = helper.getAmountInHandler(0, 1, 0, xpJuice);
                long fluidRemoved = fluidStored - fluidLeft;

                // Compare fluid directly so a lost fractional remainder can't hide behind integer division.
                if (fluidRemoved != (long) player.totalExperience * ExperienceUtil.EXP_TO_FLUID) {
                    throw new GameTestAssertException(fluidRemoved + " mB was removed from the tank but the player received "
                        + player.totalExperience + " XP (" + player.totalExperience * ExperienceUtil.EXP_TO_FLUID + " mB)");
                }

                if (player.totalExperience != expectedXp) {
                    throw new GameTestAssertException("Expected the player to receive " + expectedXp + " XP but they received "
                        + player.totalExperience);
                }

                if (fluidLeft != expectedFluidLeft) {
                    throw new GameTestAssertException("Expected " + expectedFluidLeft + " mB to remain in the tank but found " + fluidLeft);
                }
            })
            .thenSucceed();
    }
}
