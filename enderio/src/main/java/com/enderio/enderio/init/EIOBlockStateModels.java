package com.enderio.enderio.init;

import com.enderio.enderio.EnderIO;
import com.enderio.enderio.client.content.conduits.model.bundle.port.ConduitBlockStateModel;
import com.enderio.enderio.client.content.machines.IOOverlayBlockStateModel;
import com.enderio.enderio.client.content.paint.model.port.PaintedBlockStateModel;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import net.neoforged.neoforge.registries.DeferredRegister;

public class EIOBlockStateModels {
    public static final DeferredRegister<MapCodec<? extends CustomUnbakedBlockStateModel>> BLOCK_MODEL_STATES =
        DeferredRegister.create(NeoForgeClientRegistries.Keys.BLOCK_STATE_MODEL_TYPE, EnderIO.MOD_ID);

    public static void register(IEventBus bus) {
        BLOCK_MODEL_STATES.register(bus);
    }

    public static final Holder<?> CONDUIT = BLOCK_MODEL_STATES.register("conduit", () -> ConduitBlockStateModel.Unbaked.CODEC);
    public static final Holder<?> IO_OVERLAY = BLOCK_MODEL_STATES.register("io_overlay", () -> IOOverlayBlockStateModel.Unbaked.MAP_CODEC);
    public static final Holder<?> PAINT = BLOCK_MODEL_STATES.register("paint", () -> PaintedBlockStateModel.Unbaked.MAP_CODEC);
}
