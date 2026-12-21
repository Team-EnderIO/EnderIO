package com.enderio.enderio.gametests.regressions.issues;

import com.enderio.enderio.api.io.RedstoneControl;
import com.enderio.enderio.content.conduits.type.energy.EnergyConduitConnectionConfig;
import com.enderio.enderio.gametests.conduits.ConduitGameTestHelper;
import com.enderio.enderio.gametests.util.EnergyProxyBlock;
import com.enderio.enderio.init.EIOConduits;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.testframework.DynamicTest;
import net.neoforged.testframework.annotation.ForEachTest;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.StructureTemplateBuilder;
import net.neoforged.testframework.registration.RegistrationHelper;

@ForEachTest(groups = "regression.issue1466")
public class Issue1466 {

    @GameTest
    @TestHolder(description = "Ensures an energy conduit network proxied back into itself does not recurse until a StackOverflowError.")
    public static void testIssue1466(final DynamicTest test, final RegistrationHelper reg) {
        var proxyBlock = reg.blocks()
            .registerBlock("energy_proxy", EnergyProxyBlock::new, BlockBehaviour.Properties.of());

        test.framework().modEventBus().addListener((RegisterCapabilitiesEvent event) ->
            EnergyProxyBlock.registerCapabilities(event, proxyBlock.get()));

        // Layout (top-down, y = 1):
        //   z=0:  [L conduit] [proxy] [R conduit]
        //   z=1:  [conduit]   [conduit] [conduit]
        // L and R share one network via the z=1 loop, and the proxy forwards L <-> R.
        test.registerGameTestTemplate(() -> StructureTemplateBuilder.withSize(3, 1, 2)
            .set(1, 0, 0, proxyBlock.get().defaultBlockState()));

        test.onGameTest(ConduitGameTestHelper.class, helper -> {
            var energyConduit = helper.getConduit(EIOConduits.ENERGY);
            var proxyFacingConfig = EnergyConduitConnectionConfig.DEFAULT
                .withIsExtract(true)
                .withIsInsert(true)
                .withExtractRedstoneControl(RedstoneControl.ALWAYS_ACTIVE);

            helper.startSequence()
                .thenExecute(() -> helper.fillAir(0, 1, 1, 2, 1, 1))
                .thenExecute(() -> helper.fillAir(0, 1, 0, 0, 1, 0))
                .thenExecute(() -> helper.fillAir(2, 1, 0, 2, 1, 0))
                .thenExecute(() -> helper.fillConduits(energyConduit, 0, 1, 1, 2, 1, 1))
                .thenExecute(() -> helper.placeConduit(energyConduit, 0, 1, 0))
                .thenExecute(() -> helper.placeConduit(energyConduit, 2, 1, 0))
                .thenIdle(1)
                .thenExecute(() -> helper.assertNetworksMatchBetween(energyConduit, 0, 1, 0, 2, 1, 0))
                .thenExecute(() -> {
                    helper.getConduitBundle(0, 1, 0, false).setConnectionConfig(energyConduit, Direction.EAST, proxyFacingConfig);
                    helper.getConduitBundle(2, 1, 0, false).setConnectionConfig(energyConduit, Direction.WEST, proxyFacingConfig);
                })
                .thenIdle(1)
                .thenExecute(() -> {
                    var conduitPos = helper.absolutePos(new BlockPos(0, 1, 0));
                    var energyStorage = helper.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK, conduitPos, Direction.EAST);
                    helper.assertTrue(energyStorage != null, "Expected the energy conduit to expose an energy storage towards the proxy");

                    for (boolean simulate : new boolean[] { true, false }) {
                        int accepted;
                        try {
                            accepted = energyStorage.receiveEnergy(1000, simulate);
                        } catch (StackOverflowError e) {
                            helper.fail("Energy conduit recursed through the proxy into its own network (simulate=" + simulate + ")");
                            return;
                        }

                        // The only sink is the network itself, so nothing should be accepted (and no energy duplicated).
                        helper.assertTrue(accepted == 0,
                            "Expected the self-proxied network to accept no energy, but it accepted " + accepted + " (simulate=" + simulate + ")");
                    }
                })
                .thenSucceed();
        });
    }
}
