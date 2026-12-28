package com.enderio.enderio.foundation.network.packets;

import com.enderio.enderio.EnderIO;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;

public record ServerboundSetItemFilterSlotPacket(int containerId, int slotIndex, ItemStack itemStack) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ServerboundSetItemFilterSlotPacket> TYPE = new CustomPacketPayload.Type<>(
        EnderIO.rl("set_item_filter_slot"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundSetItemFilterSlotPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, ServerboundSetItemFilterSlotPacket::containerId, ByteBufCodecs.INT, ServerboundSetItemFilterSlotPacket::slotIndex,
        ByteBufCodecs.fromCodec(ItemStack.CODEC, () -> new NbtAccounter(2097152L, 128)), ServerboundSetItemFilterSlotPacket::itemStack, //This ensures that the data send to the server is limited
        ServerboundSetItemFilterSlotPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
