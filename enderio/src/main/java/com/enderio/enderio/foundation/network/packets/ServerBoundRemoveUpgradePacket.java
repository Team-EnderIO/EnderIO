package com.enderio.enderio.foundation.network.packets;

import com.enderio.enderio.EnderIO;
import com.enderio.enderio.api.armory.upgrades.DarkSteelUpgrade;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ServerBoundRemoveUpgradePacket(Holder<DarkSteelUpgrade> upgrade) implements CustomPacketPayload {

    public static final Type<ServerBoundRemoveUpgradePacket> TYPE = new Type<>(EnderIO.rl("remove_upgrade"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerBoundRemoveUpgradePacket> STREAM_CODEC = StreamCodec.composite(
        DarkSteelUpgrade.STREAM_CODEC,
        ServerBoundRemoveUpgradePacket::upgrade,
        ServerBoundRemoveUpgradePacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
