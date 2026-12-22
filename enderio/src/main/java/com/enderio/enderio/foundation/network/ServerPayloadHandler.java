package com.enderio.enderio.foundation.network;

import com.enderio.enderio.api.travel.TravelTarget;
import com.enderio.enderio.api.travel.TravelTargetApi;
import com.enderio.enderio.compat.curios.CuriosCompat;
import com.enderio.enderio.config.base.BaseConfig;
import com.enderio.enderio.content.armory.DoubleJumpHandler;
import com.enderio.enderio.content.armory.toggles.DarkSteelToggleHelper;
import com.enderio.enderio.content.filters.FilterSlot;
import com.enderio.enderio.content.filters.fluid.FluidFilterSlot;
import com.enderio.enderio.content.tools.ElectromagnetItem;
import com.enderio.enderio.content.travel.TravelHandler;
import com.enderio.enderio.foundation.lang.EIOCommonLang;
import com.enderio.enderio.foundation.menu.GhostMachineSlot;
import com.enderio.enderio.foundation.network.packets.ServerboundDarkSteelTogglePacket;
import com.enderio.enderio.foundation.network.packets.ServerboundDoubleJumpPacket;
import com.enderio.enderio.foundation.network.packets.ServerboundRequestShortTravelPacket;
import com.enderio.enderio.foundation.network.packets.ServerboundRequestTravelPacket;
import com.enderio.enderio.foundation.network.packets.ServerboundSetFluidFilterSlotPacket;
import com.enderio.enderio.foundation.network.packets.ServerboundSetGhostSlotPacket;
import com.enderio.enderio.foundation.network.packets.ServerboundSetItemFilterSlotPacket;
import com.enderio.enderio.foundation.network.packets.ServerboundToggleMagnetPacket;
import com.enderio.enderio.foundation.network.packets.ServerboundUpdateCoordinateSelectionNameMenuPacket;
import com.enderio.enderio.init.EIODataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Optional;

public class ServerPayloadHandler {
    private static final ServerPayloadHandler INSTANCE = new ServerPayloadHandler();

    public static ServerPayloadHandler getInstance() {
        return INSTANCE;
    }

    public void handleCoordinateSelectionName(ServerboundUpdateCoordinateSelectionNameMenuPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer && packet.isValid(context)) {
                // Menu reads the name with a limit of 50 characters.
                String name = packet.name().length() > 50 ? packet.name().substring(0, 50) : packet.name();
                packet.getMenu(context).updateName(name, serverPlayer);
            }
        });
    }

    public void handleTravelRequest(ServerboundRequestTravelPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            var player = context.player();
            // For keybind anchor teleports
            ItemStack travelItemStack = TravelHandler.findTravelItem(player);

            Optional<TravelTarget> target = TravelTargetApi.INSTANCE.get(player.level(), packet.pos());

            boolean canBlockTeleport = TravelHandler.canBlockTeleport(player);

            // These errors should only ever be triggered if there's some form of desync
            if (!canBlockTeleport && travelItemStack.isEmpty()) {
                player.displayClientMessage(EIOCommonLang.ERROR_CANNOT_TELEPORT, true);
                return;
            }

            if (target.isEmpty()) {
                player.displayClientMessage(EIOCommonLang.ERROR_INVALID_DESTINATION, true);
                return;
            }

            if (!target.get().canTeleportTo() && !target.get().canJumpTo()) { //TODO future travel POI rework
                player.displayClientMessage(EIOCommonLang.ERROR_INVALID_DESTINATION, true);
                return;
            }

            // Standing on a teleport block uses the block range, otherwise the held item's range applies.
            int range = canBlockTeleport ? Math.max(target.get().block2BlockRange(), target.get().item2BlockRange()) : target.get().item2BlockRange();
            if (packet.pos().distSqr(player.getOnPos()) > (double) range * range) {
                player.displayClientMessage(EIOCommonLang.ERROR_TOO_FAR, true);
                return;
            }

            // Try to do teleport
            boolean successfulTeleport = TravelHandler.blockTeleportTo(player.level(), player, target.get(), false);
            if(successfulTeleport && !canBlockTeleport && !travelItemStack.isEmpty()){
                TravelHandler.consumeResources(travelItemStack);
                player.getCooldowns().addCooldown(travelItemStack.getItem(), BaseConfig.COMMON.ITEMS.TRAVELLING_BLINK_DISABLED_TIME.get());
            }
        });
    }

    public void handleShortTravelRequest(ServerboundRequestShortTravelPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            var player = context.player();
            if(player == null)
                return;

            // For keybind anchor teleports
            ItemStack travelItemStack = TravelHandler.findTravelItem(player);

            // These errors should only ever be triggered if there's some form of desync
            if (travelItemStack.isEmpty()) {
                player.displayClientMessage(EIOCommonLang.ERROR_CANNOT_TELEPORT, true);
                return;
            }

            if(TravelHandler.shortTeleport(player.level(), player, false)){
                TravelHandler.consumeResources(travelItemStack);
                player.getCooldowns().addCooldown(travelItemStack.getItem(), BaseConfig.COMMON.ITEMS.TRAVELLING_BLINK_DISABLED_TIME.get());
            }
        });
    }

    /**
     * Toggles first magnet it finds and displays message on action bar based on new active/inactive status of magnet
     */
    public void handleDoubleJump(ServerboundDoubleJumpPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                DoubleJumpHandler.handleServerDoubleJump(player);
            }
        });
    }

    public void handleDarkSteelToggle(ServerboundDarkSteelTogglePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> DarkSteelToggleHelper.onKeyPressed(context.player(), packet.key()));
    }

    public void handleMagnetToggle(ServerboundToggleMagnetPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            var player = context.player();

            var curios = CuriosCompat.getActiveCurios(player, stack -> stack.getItem() instanceof ElectromagnetItem);
            if(curios.isPresent()){
                for(ItemStack curioStack : curios.get()){
                    toggleMagnet(curioStack, player);
                    return;
                }
            }

            for(int i = 0; i < player.getInventory().getContainerSize(); i++){
                ItemStack stack = player.getInventory().getItem(i);
                if(stack.getItem() instanceof ElectromagnetItem){
                    toggleMagnet(stack, player);
                    return;
                }
            }

        });
    }

    private void toggleMagnet(ItemStack stack, Player player) {
        var magnetActive = stack.getComponents().get(EIODataComponents.TOGGLED);
        if(magnetActive != null && magnetActive){
            stack.set(EIODataComponents.TOGGLED, false);
            player.displayClientMessage(EIOCommonLang.ELECTROMAGNET_OFF, true);
        } else {
            stack.set(EIODataComponents.TOGGLED, true);
            player.displayClientMessage(EIOCommonLang.ELECTROMAGNET_ON, true);
        }
    }

    public void handleSetItemFilterSlot(ServerboundSetItemFilterSlotPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            var currentMenu = context.player().containerMenu;

            if (currentMenu == null || currentMenu.containerId != packet.containerId()
                || !currentMenu.stillValid(context.player())
                || packet.slotIndex() < 0
                || currentMenu.slots.size() <= packet.slotIndex()) {
                return;
            }

            if (currentMenu.getSlot(packet.slotIndex()) instanceof FilterSlot<?> filterSlot) {
                filterSlot.safeInsert(packet.itemStack());
            }
        });
    }

    //TODO should/can we have one general transfer packet?
    public void handleSetGhostSlot(ServerboundSetGhostSlotPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            var currentMenu = context.player().containerMenu;

            if (currentMenu == null || currentMenu.containerId != packet.containerId()
                || !currentMenu.stillValid(context.player())
                || packet.slotIndex() < 0
                || currentMenu.slots.size() <= packet.slotIndex()) {
                return;
            }

            if (currentMenu.getSlot(packet.slotIndex()) instanceof GhostMachineSlot slot) {
                slot.setGhost(packet.itemStack());
            }
        });
    }

    public void handleSetFluidFilterSlot(ServerboundSetFluidFilterSlotPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            var currentMenu = context.player().containerMenu;

            if (currentMenu == null || currentMenu.containerId != packet.containerId()
                || !currentMenu.stillValid(context.player())
                || packet.slotIndex() < 0
                || currentMenu.slots.size() <= packet.slotIndex()) {
                return;
            }

            if (currentMenu.getSlot(packet.slotIndex()) instanceof FluidFilterSlot filterSlot) {
                filterSlot.setResource(packet.fluidStack());
            }
        });
    }
}
