package com.enderio.enderio.content.armory.workbench;

import com.enderio.core.common.menu.BaseBlockEntityMenu;
import com.enderio.enderio.api.armory.capacitor.SocketedCapacitor;
import com.enderio.enderio.api.armory.upgrades.DarkSteelUpgrade;
import com.enderio.enderio.content.armory.ItemDarkSteelUpgrades;
import com.enderio.enderio.foundation.inventory.MachineInventory;
import com.enderio.enderio.foundation.menu.MachineSlot;
import com.enderio.enderio.init.EIOBlockEntities;
import com.enderio.enderio.init.EIODataComponents;
import com.enderio.enderio.init.EIOMenus;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

import static com.enderio.enderio.content.armory.workbench.DarkSteelSmithingTableBlockEntity.*;

public class DarkSteelSmithingTableMenu extends BaseBlockEntityMenu<DarkSteelSmithingTableBlockEntity> {
    public static final int INSTALL = 0;

    public DarkSteelSmithingTableMenu(int containerId, Inventory inventory, DarkSteelSmithingTableBlockEntity blockEntity) {
        super(EIOMenus.DARK_STEEL_SMITHING_TABLE.get(), containerId, inventory, blockEntity);

        addSlots();
    }

    public DarkSteelSmithingTableMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        super(EIOMenus.DARK_STEEL_SMITHING_TABLE.get(), containerId, playerInventory, buf, EIOBlockEntities.DARK_STEEL_SMITHING_TABLE.get());

        addSlots();
    }

    private void addSlots() {
        addSlot(new MachineSlot(getMachineInventory(), DarkSteelSmithingTableBlockEntity.TOOL, 39, 21) {

            @Override
            public void onTake(Player player, ItemStack stack) {
                CAPACITOR.setStackInSlot(getMachineInventory(), ItemStack.EMPTY);
                OUTPUT.setStackInSlot(getMachineInventory(), ItemStack.EMPTY);
                super.onTake(player, stack);
            }

            @Override
            public void setByPlayer(ItemStack newStack, ItemStack oldStack) {
                var cap = newStack.get(EIODataComponents.SOCKETED_CAPACITOR);
                if (cap != null) {
                    CAPACITOR.setStackInSlot(getMachineInventory(), cap.capacitor());
                }
                super.setByPlayer(newStack, oldStack);
            }
        });
        addSlot(new MachineSlot(getMachineInventory(), CAPACITOR, 70, 21) {

            @Override
            public void onTake(Player player, ItemStack stack) {
                ItemStack tool = TOOL.getItemStack(getMachineInventory());
                if (!tool.isEmpty()) {
                    var cap = tool.get(EIODataComponents.SOCKETED_CAPACITOR);
                    if (cap != null) {
                        tool.remove(EIODataComponents.SOCKETED_CAPACITOR);
                        TOOL.setStackInSlot(getMachineInventory(), tool);
                    }
                }
                super.onTake(player, stack);
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return !TOOL.getItemStack(getMachineInventory()).isEmpty() && super.mayPlace(stack);
            }

            @Override
            public void setByPlayer(ItemStack newStack, ItemStack oldStack) {
                ItemStack tool = TOOL.getItemStack(getMachineInventory());
                if (!newStack.isEmpty() && !tool.isEmpty()) {
                    tool.set(EIODataComponents.SOCKETED_CAPACITOR, new SocketedCapacitor(newStack));
                    TOOL.setStackInSlot(getMachineInventory(), tool);
                }
                super.setByPlayer(newStack, oldStack);
            }
        });
        addSlot(new MachineSlot(getMachineInventory(), DarkSteelSmithingTableBlockEntity.INPUT, 39, 52) {

            @Override
            public ItemStack safeInsert(ItemStack stack) {
                OUTPUT.setStackInSlot(getMachineInventory(), ItemStack.EMPTY);
                return super.safeInsert(stack);
            }
        });
        addSlot(new MachineSlot(getMachineInventory(), OUTPUT, 70, 52) {

            @Override
            public ItemStack remove(int amount) {
                if (amount <= 0) {
                    return super.remove(amount);
                }
                ItemStack out = OUTPUT.getItemStack(getMachineInventory());
                var upgrade = out.get(EIODataComponents.DARK_STEEL_UPGRADE);
                if (upgrade != null) {
                    ItemStack tool = TOOL.getItemStack(getMachineInventory());
                    var upgrades = tool.get(EIODataComponents.DARK_STEEL_UPGRADES);
                    if (upgrades != null && upgrades.upgrades().contains(upgrade)) {
                        List<Holder<DarkSteelUpgrade>> list = new ArrayList<>(upgrades.upgrades());
                        list.remove(upgrade);
                        tool.set(EIODataComponents.DARK_STEEL_UPGRADES, new ItemDarkSteelUpgrades(list));
                        TOOL.setStackInSlot(getMachineInventory(), tool);
                    }
                }
                return super.remove(amount);
            }
        });

        addArmorSlots(6, 12);
        addPlayerInventorySlots(29, 84);
    }

    public MachineInventory getMachineInventory() {
        return getBlockEntity().getInventory();
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == INSTALL) {
            this.getBlockEntity().installUpgrade();
        }
        return super.clickMenuButton(player, id);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int i) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}
