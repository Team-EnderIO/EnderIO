package com.enderio.enderio.init;

import com.enderio.enderio.EnderIO;
import com.enderio.enderio.client.foundation.model.item.HasFluidItemProperty;
import com.enderio.enderio.client.foundation.model.item.IsSoulBoundItemProperty;
import com.enderio.enderio.content.conduits.facades.ConduitFacadeItem;
import com.enderio.enderio.content.conduits.probe.ConduitProbeItem;
import com.enderio.enderio.content.fun.EnderiosItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.core.Holder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class EIOConditionalItemModelProperties {

    private static final DeferredRegister<MapCodec<? extends ConditionalItemModelProperty>> CONDITIONAL_ITEM_MODEL_PROPERTIES =
        DeferredRegister.create(ClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE, EnderIO.MOD_ID);

    public static void register(IEventBus bus) {
        CONDITIONAL_ITEM_MODEL_PROPERTIES.register(bus);
    }

    public static final Holder<MapCodec<? extends ConditionalItemModelProperty>> IS_SOUL_BOUND = CONDITIONAL_ITEM_MODEL_PROPERTIES
        .register("is_soul_bound", () -> IsSoulBoundItemProperty.MAP_CODEC);

    public static final Holder<MapCodec<? extends ConditionalItemModelProperty>> HAS_FLUID = CONDITIONAL_ITEM_MODEL_PROPERTIES
        .register("has_fluid", () -> HasFluidItemProperty.MAP_CODEC);

    public static final Holder<MapCodec<? extends ConditionalItemModelProperty>> CONDUIT_PROBE_MODE = CONDITIONAL_ITEM_MODEL_PROPERTIES
        .register("conduit_probe_mode", () -> ConduitProbeItem.ProbeModeItemProperty.MAP_CODEC);

    public static final Holder<MapCodec<? extends ConditionalItemModelProperty>> ENDERIOS_INVERTED = CONDITIONAL_ITEM_MODEL_PROPERTIES
        .register("enderios_inverted", () -> EnderiosItem.SoiredneItemProperty.MAP_CODEC);

    public static final Holder<MapCodec<? extends ConditionalItemModelProperty>> FACADE = CONDITIONAL_ITEM_MODEL_PROPERTIES
        .register("facade", () -> ConduitFacadeItem.Painted.MAP_CODEC);

}
