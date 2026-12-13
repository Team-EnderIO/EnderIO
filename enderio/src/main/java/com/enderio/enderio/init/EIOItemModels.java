package com.enderio.enderio.init;

import com.enderio.enderio.EnderIO;
import com.enderio.enderio.client.content.conduits.model.bundle.port.ConduitBlockStateModel;
import com.enderio.enderio.client.content.conduits.model.bundle.port.ConduitItemModel;
import com.enderio.enderio.client.content.conduits.model.facades.port.FacadeItemModel;
import com.enderio.enderio.client.content.paint.model.port.PaintedItemModel;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.core.Holder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class EIOItemModels {
    private static final DeferredRegister<MapCodec<? extends ItemModel.Unbaked>> ITEM_MODELS =
        DeferredRegister.create(ClientRegistries.ITEM_MODEL_TYPE, EnderIO.MOD_ID);

    public static void register(IEventBus bus) {
        ITEM_MODELS.register(bus);
    }

    public static Holder<?> CONDUIT = ITEM_MODELS.register("conduit", () -> ConduitItemModel.Unbaked.CODEC);
    public static Holder<?> FACADE = ITEM_MODELS.register("facade", () -> FacadeItemModel.Unbaked.CODEC);
    public static Holder<?> PAINTED = ITEM_MODELS.register("painted", () -> PaintedItemModel.Unbaked.CODEC);

}
