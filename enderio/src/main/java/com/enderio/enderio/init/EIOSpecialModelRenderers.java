package com.enderio.enderio.init;

import com.enderio.enderio.EnderIO;
import com.enderio.enderio.client.content.fluid_tank.FluidTankItemRenderer;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.Holder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class EIOSpecialModelRenderers {
    public static DeferredRegister<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>> SPECIAL_MODEL_RENDERER =
        DeferredRegister.create(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, EnderIO.MOD_ID);

    public static void register(IEventBus bus) {
        SPECIAL_MODEL_RENDERER.register(bus);
    }

    public static Holder<?> FLUID_TANK = SPECIAL_MODEL_RENDERER.register("fluid_tank", () -> FluidTankItemRenderer.Unbaked.CODEC);
}
