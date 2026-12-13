package com.enderio.enderio.tests.fluids;

import com.enderio.enderio.init.EIOFluids;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.testframework.junit.EphemeralTestServerProvider;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(EphemeralTestServerProvider.class)
public class FluidTests {
    @Test
    public void ensureFluidBucketsHaveEmptyBucketRemainder(MinecraftServer server) {
        for (var fluid : EIOFluids.FLUIDS.fluidsRegister().getEntries()) {
            var bucket = BuiltInRegistries.ITEM.get(fluid.get().getBucket());
            if (bucket.isEmpty() || bucket.get().value() == Items.AIR) {
                continue;
            }

            var craftingRemainder = bucket.get().value().getDefaultInstance().getCraftingRemainder();
            Assertions.assertNotNull(craftingRemainder);
            Assertions.assertEquals(Items.BUCKET, craftingRemainder.item().value());
        }
    }
}
