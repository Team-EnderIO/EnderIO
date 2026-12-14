package com.enderio.enderio.datagen.common.datapack_registries;

import com.enderio.enderio.content.tools.vials.SoulVialItem;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.data.worldgen.BootstrapContext;

import java.util.List;

public class DispenseBehaviourBootstrap {
    public static void bootstrap(BootstrapContext<List<DispenseBehavior>> context) {
        context.register(SoulVialItem.DISPENSE, List.of(SoulVialItem.SoulVialDispenseBehavior.INSTANCE));
    }
}
