package com.enderio.enderio.init;

import com.enderio.enderio.EnderIO;
import com.enderio.enderio.content.tools.vials.SoulVialItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

public class EIODispenseBehavior {
    private static final DeferredRegister<MapCodec<? extends DispenseBehavior>> DISPENSE_BEHAVIOR_TYPE = DeferredRegister.create(Registries.DISPENSE_BEHAVIOR_TYPE, EnderIO.MOD_ID);

    public static void register(IEventBus bus) {
        DISPENSE_BEHAVIOR_TYPE.register(bus);
    }

    public static final Holder<?> SOUL_VIAL_TYPE = DISPENSE_BEHAVIOR_TYPE.register("soul_vial", () -> SoulVialItem.SoulVialDispenseBehavior.CODEC);
}
