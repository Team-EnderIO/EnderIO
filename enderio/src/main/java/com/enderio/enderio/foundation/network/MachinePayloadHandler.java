package com.enderio.enderio.foundation.network;

import com.enderio.enderio.api.io.IOConfigurable;
import com.enderio.enderio.content.enderface.EnderfaceBlockEntity;
import com.enderio.enderio.content.storage.crafter.CrafterMenu;
import com.enderio.enderio.foundation.menu.GhostMachineSlot;
import com.enderio.enderio.foundation.network.packets.ClientboundFarmStationSoulPacket;
import com.enderio.enderio.foundation.network.packets.ClientboundPoweredSpawnerSoulPacket;
import com.enderio.enderio.foundation.network.packets.ClientboundSolarSoulPacket;
import com.enderio.enderio.foundation.network.packets.ClientboundSoulEngineSoulPacket;
import com.enderio.enderio.foundation.network.packets.ServerboundCycleIOConfigPacket;
import com.enderio.enderio.foundation.network.packets.ServerboundEnderfaceInteractPacket;
import com.enderio.enderio.foundation.network.packets.ServerboundTransferItemsPacket;
import com.enderio.enderio.foundation.network.packets.ServerboundUpdateCrafterTemplatePacket;
import com.enderio.enderio.foundation.souldata.EngineSoul;
import com.enderio.enderio.foundation.souldata.FarmSoul;
import com.enderio.enderio.foundation.souldata.SolarSoul;
import com.enderio.enderio.foundation.souldata.SpawnerSoul;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class MachinePayloadHandler {
    public static class Client {
        private static final Client INSTANCE = new Client();

        public static Client getInstance() {
            return INSTANCE;
        }

        public void handlePoweredSpawnerSoul(ClientboundPoweredSpawnerSoulPacket packet, IPayloadContext context) {
            context.enqueueWork(() -> SpawnerSoul.SPAWNER.map = packet.map());
        }

        public void handleSoulEngineSoul(ClientboundSoulEngineSoulPacket packet, IPayloadContext context) {
            context.enqueueWork(() -> EngineSoul.ENGINE.map = packet.map());
        }

        public void handleFarmingStationSoul(ClientboundFarmStationSoulPacket packet, IPayloadContext context) {
            context.enqueueWork(() -> FarmSoul.FARM.map = packet.map());
        }

        public void handleSolarSoul(ClientboundSolarSoulPacket packet, IPayloadContext context) {
            context.enqueueWork(() -> SolarSoul.SOLAR.map = packet.map());
        }
    }

    public static class Server {
        private static final Server INSTANCE = new Server();

        public static Server getInstance() {
            return INSTANCE;
        }

        public void updateCrafterTemplate(ServerboundUpdateCrafterTemplatePacket packet, IPayloadContext context) {
            context.enqueueWork(() -> {
                if (context.player().containerMenu instanceof CrafterMenu crafterMenu
                    && crafterMenu.stillValid(context.player())
                    && packet.recipeInputs().size() <= CrafterMenu.INPUT_COUNT) {
                    for (int i = 0; i < packet.recipeInputs().size(); i++) {
                        // Only the ghost template slots may be written to.
                        if (crafterMenu.slots.get(CrafterMenu.INPUTS_INDEX + i) instanceof GhostMachineSlot ghostSlot) {
                            ghostSlot.setGhost(packet.recipeInputs().get(i));
                        }
                    }
                }
            });
        }

        public void handleCycleIOConfigPacket(ServerboundCycleIOConfigPacket packet, IPayloadContext context) {
            context.enqueueWork(() -> {
                var player = context.player();
                var level = player.level();

                // Never load chunks
                if (!level.hasChunkAt(packet.pos())) {
                    return;
                }

                BlockEntity be = level.getBlockEntity(packet.pos());

                if (be instanceof IOConfigurable ioConfigurable) {
                    ioConfigurable.cycleIOMode(packet.side());
                }
            });
        }

        public void handleEnderfaceInteract(ServerboundEnderfaceInteractPacket packet, IPayloadContext context) {
            context.enqueueWork(() -> {
                var pos = packet.getHitResult().getBlockPos();
                var level = context.player().level();

                // Don't act on unloaded chunks, and make sure the hit location actually lies on the targeted block.
                if (!level.hasChunkAt(pos)
                    || !level.isInWorldBounds(pos)
                    || packet.getHitResult().getType() != HitResult.Type.BLOCK
                    || packet.getHitResult().getLocation().distanceToSqr(Vec3.atCenterOf(pos)) > 3.0) {
                    return;
                }

                if (EnderfaceBlockEntity.canPlayerInteractWithBlock(context.player(), level, pos)) {
                    var state = level.getBlockState(pos);
                    state.useWithoutItem(level, context.player(), packet.getHitResult());
                }
            });
        }

        public void handleTransferItems(ServerboundTransferItemsPacket packet, IPayloadContext context) {
            context.enqueueWork(() -> {
                Player player = context.player();
                AbstractContainerMenu menu = player.containerMenu;
                for (int i = packet.endslot(); i < menu.slots.size(); i++) {
                    for (int j = packet.startslot(); j < packet.endslot(); j++) {
                        int relative = j - packet.startslot();
                        Slot recipeSlot = menu.getSlot(j);
                        Slot invSlot = menu.getSlot(i);

                        if (recipeSlot.getItem().isEmpty()) {
                            continue;
                        }

                        if (!invSlot.mayPickup(player)) { //ignore slots that can not be taken from
                            continue;
                        }

                        if ((recipeSlot.getItem().isEmpty() && packet.stacks().get(relative).test(invSlot.getItem()))
                                || ItemStack.isSameItemSameComponents(invSlot.getItem(), recipeSlot.getItem())) {
                            if (packet.maxTransfer()) {
                                int toTransfer = invSlot.getItem().getMaxStackSize() - recipeSlot.getItem().getCount();
                                int actual = Math.min(invSlot.getItem().getCount(), toTransfer);

                                if (actual == 0) {
                                    break;
                                }

                                var invItem = invSlot.safeTake(actual, Integer.MAX_VALUE, player); //Try to take the item
                                if (invItem.isEmpty()) {
                                    break;
                                }
                                actual = Math.min(invItem.getCount(), toTransfer); //update the count

                                var result = recipeSlot.safeInsert(invItem.copyWithCount(actual)); //Insert the item
                                actual -= result.getCount(); //update the count again
                                invSlot.safeInsert(result); //return the leftover items

                                if (actual == toTransfer) {
                                    break;
                                }
                            } else if (recipeSlot.getItem().isEmpty()) {
                                var invItem = invSlot.safeTake(1, Integer.MAX_VALUE, player);  //Try to take the item
                                if (invItem.isEmpty()) {
                                    break;
                                }
                                var result = recipeSlot.safeInsert(invItem.copyWithCount(1)); //Insert the item
                                invSlot.safeInsert(result); //return the leftover items
                                break;
                            }
                        }
                    }
                }
            });
        }
    }
}
