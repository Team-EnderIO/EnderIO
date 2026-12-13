package com.enderio.enderio.init;

import com.enderio.enderio.EnderIO;
import com.enderio.enderio.client.content.glass.GlassItemColor;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.core.Holder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class EIOItemTintSources {
    private static final DeferredRegister<MapCodec<? extends ItemTintSource>> TINT_SOURCE =
        DeferredRegister.create(ClientRegistries.ITEM_TINT_SOURCE_TYPE, EnderIO.MOD_ID);

    public static void register(IEventBus bus) {
        TINT_SOURCE.register(bus);
    }

    public static Holder<?> GLASS = TINT_SOURCE.register("glass", () -> GlassItemColor.CODEC);
}
