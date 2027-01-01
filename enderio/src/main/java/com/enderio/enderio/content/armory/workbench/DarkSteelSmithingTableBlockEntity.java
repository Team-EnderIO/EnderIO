package com.enderio.enderio.content.armory.workbench;

import com.enderio.enderio.api.armory.capacitor.CapacitorSocket;
import com.enderio.enderio.api.armory.capacitor.SocketedCapacitor;
import com.enderio.enderio.api.armory.upgrades.DarkSteelUpgradableItem;
import com.enderio.enderio.api.armory.upgrades.DarkSteelUpgrade;
import com.enderio.enderio.content.armory.IDarkSteelItem;
import com.enderio.enderio.content.armory.ItemDarkSteelUpgrades;
import com.enderio.enderio.foundation.MachineNBTKeys;
import com.enderio.enderio.foundation.block.EIOBlockEntity;
import com.enderio.enderio.foundation.inventory.MachineInventory;
import com.enderio.enderio.foundation.inventory.MachineInventoryLayout;
import com.enderio.enderio.foundation.inventory.SingleSlotAccess;
import com.enderio.enderio.foundation.io.DumbIOConfigurable;
import com.enderio.enderio.init.EIOBlockEntities;
import com.enderio.enderio.init.EIODataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class DarkSteelSmithingTableBlockEntity extends EIOBlockEntity implements MenuProvider {

    public static final SingleSlotAccess TOOL = new SingleSlotAccess();
    public static final SingleSlotAccess CAPACITOR = new SingleSlotAccess();
    public static final SingleSlotAccess INPUT = new SingleSlotAccess();
    public static final SingleSlotAccess OUTPUT = new SingleSlotAccess();

    private final MachineInventory inventory;

    public DarkSteelSmithingTableBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super(EIOBlockEntities.DARK_STEEL_SMITHING_TABLE.get(), worldPosition, blockState);

        inventory = createInventory();
    }

    public boolean canInstallUpgrade() {
        ItemStack tool = TOOL.getItemStack(inventory);
        if (tool.isEmpty() || !(tool.getItem() instanceof DarkSteelUpgradableItem) || !tool.has(EIODataComponents.SOCKETED_CAPACITOR)) {
            return false;
        }
        ItemStack upgrade = INPUT.getItemStack(inventory);
        if (!upgrade.has(EIODataComponents.DARK_STEEL_UPGRADE)) {
            return false;

        }
        return true;
    }

    public void installUpgrade() {
        if (canInstallUpgrade()) {
            ItemStack tool = TOOL.getItemStack(inventory);
            var upgrades = tool.get(EIODataComponents.DARK_STEEL_UPGRADES);
            List<Holder<DarkSteelUpgrade>> list = new ArrayList<>();
            if (upgrades != null) {
                list.addAll(upgrades.upgrades());
            }
            ItemStack input = INPUT.getItemStack(inventory);
            var upgrade = input.get(EIODataComponents.DARK_STEEL_UPGRADE);
            if (list.contains(upgrade)) {
                return;
            }
            list.add(upgrade);
            tool.set(EIODataComponents.DARK_STEEL_UPGRADES, new ItemDarkSteelUpgrades(list));
            TOOL.setStackInSlot(inventory, tool);
            INPUT.setStackInSlot(inventory, ItemStack.EMPTY);
        }
    }

    public void setRemoveSlot(Holder<DarkSteelUpgrade> upgrade) {

    }

    private MachineInventoryLayout getInventoryLayout() {
        return MachineInventoryLayout.builder()
            .inputSlot((i, s) -> s.getItem() instanceof IDarkSteelItem)
            .slotAccess(TOOL)
            .inputSlot((i, s) -> CapacitorSocket.isCapacitor(s))
            .slotAccess(CAPACITOR)
            .inputSlot((i, s) -> s.has(EIODataComponents.DARK_STEEL_UPGRADE))
            .slotAccess(INPUT)
            .outputSlot((i, s) -> s.has(EIODataComponents.DARK_STEEL_UPGRADE))
            .slotAccess(OUTPUT)
            .build();
    }

    private MachineInventory createInventory() {
        // Custom behaviour as this works more like a crafting table than a machine.
        return new MachineInventory(DumbIOConfigurable.DISABLED, getInventoryLayout()) {

            protected void onContentsChanged(int slot) {
                setChanged();
            }
        };
    }

    public MachineInventory getInventory() {
        return inventory;
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        return new DarkSteelSmithingTableMenu(i, inventory, this);
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider lookupProvider) {
        super.loadAdditional(tag, lookupProvider);
        inventory.deserializeNBT(lookupProvider, tag.getCompound(MachineNBTKeys.ITEMS));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookupProvider) {
        super.saveAdditional(tag, lookupProvider);
        tag.put(MachineNBTKeys.ITEMS, inventory.serializeNBT(lookupProvider));
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput components) {
        super.applyImplicitComponents(components);
        inventory.copyFromItem(components.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY));
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.CONTAINER, inventory.toItemContents());
    }

    @SuppressWarnings("deprecation")
    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove(MachineNBTKeys.ITEMS);
    }

}
