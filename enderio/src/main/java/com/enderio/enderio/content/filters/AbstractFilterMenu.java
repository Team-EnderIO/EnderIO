package com.enderio.enderio.content.filters;

import com.enderio.core.annotations.UseOnly;
import com.enderio.core.common.menu.BaseEnderMenu;
import com.enderio.core.common.network.menu.IntSyncSlot;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.function.Function;

public abstract class AbstractFilterMenu<T> extends BaseEnderMenu {

    public static final int BACK_BUTTON_ID = 0;

    @Nullable
    private final FilterAccess filterAccess;

    private final IntSyncSlot playerInventorySlot;

    /**
     * Server menu constructor
     */
    protected AbstractFilterMenu(@Nullable MenuType<?> menuType, int containerId, Inventory playerInventory,
            FilterAccess filterAccess) {
        super(menuType, containerId, playerInventory);
        this.filterAccess = filterAccess;

        this.playerInventorySlot = addSyncSlot(IntSyncSlot.readOnly(this::getPlayerInventorySlot));
    }

    /**
     * Client menu constructor.
     * Filter access should be created from the network buffer available in the client constructors.
     */
    protected AbstractFilterMenu(@Nullable MenuType<?> menuType, int containerId, Inventory playerInventory) {
        super(menuType, containerId, playerInventory);
        this.filterAccess = null;

        this.playerInventorySlot = addSyncSlot(IntSyncSlot.standalone());
    }

    protected abstract DataComponentType<T> dataComponentType();
    protected abstract T defaultFilter();

    @UseOnly(LogicalSide.SERVER)
    protected T getFilter() {
        return getFilterStack().getOrDefault(dataComponentType(), defaultFilter());
    }

    @UseOnly(LogicalSide.SERVER)
    protected void setFilter(T filter) {
        var stack = getFilterStack().copy();
        stack.set(dataComponentType(), filter);
        setFilterStack(stack);
    }

    @UseOnly(LogicalSide.SERVER)
    protected void modifyFilter(Function<T, T> modifier) {
        setFilter(modifier.apply(getFilter()));
    }

    @UseOnly(LogicalSide.SERVER)
    protected ItemStack getFilterStack() {
        return Objects.requireNonNull(filterAccess).getFilterItem();
    }

    @UseOnly(LogicalSide.SERVER)
    protected void setFilterStack(ItemStack stack) {
        Objects.requireNonNull(filterAccess).setFilterItem(stack);
    }

    @UseOnly(LogicalSide.SERVER)
    protected void modifyFilterStack(Function<ItemStack, ItemStack> modifier) {
        setFilterStack(modifier.apply(getFilterStack()));
    }

    @Override
    public boolean stillValid(Player player) {
        return player.level().isClientSide() || Objects.requireNonNull(filterAccess).stillValid(player);
    }

    @Override
    protected Slot createPlayerInventorySlot(Inventory inventory, int slot, int x, int y, Slot.Section section) {
        return new Slot(inventory, slot, x, y, section) {
            @Override
            public boolean mayPickup(Player player) {
                return slot != playerInventorySlot.get();
            }
        };
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == BACK_BUTTON_ID) {
            if (filterAccess == null || !filterAccess.goBack()) {
                this.getPlayerInventory().player.closeContainer();
            }
            return true;
        }

        return super.clickMenuButton(player, id);
    }

    @UseOnly(LogicalSide.SERVER)
    private int getPlayerInventorySlot() {
        if (filterAccess instanceof HandFilterAccess) {
            return getPlayerInventory().getSelectedSlot();
        }

        return -1;
    }

    @Override
    public void clicked(int slotIndex, int buttonNum, ContainerInput containerInput, Player player) {
        if (slotIndex >= 0 && slotIndex < slots.size() && getSlot(slotIndex) instanceof FilterSlot<?> filterSlot) {
            // Only allow PICKUP (click) or QUICK_MOVE (shift + click) events.
            if (containerInput != ContainerInput.PICKUP && containerInput != ContainerInput.QUICK_MOVE) {
                return;
            }

            ItemStack carriedItem = this.getCarried();
            if (carriedItem.isEmpty() && !filterSlot.isEmpty()) {
                filterSlot.clearResource();
                return;
            }
        }

        super.clicked(slotIndex, buttonNum, containerInput, player);
    }

    public sealed interface FilterAccess {
        ItemStack getFilterItem();

        void setFilterItem(ItemStack stack);

        boolean stillValid(Player player);

        boolean goBack();
    }

    public static final class HandFilterAccess implements FilterAccess {
        private final Player player;
        private ItemStack stack;

        public HandFilterAccess(Player player, ItemStack stack) {
            this.player = player;
            this.stack = stack;
        }

        @Override
        public ItemStack getFilterItem() {
            return stack.copy();
        }

        @Override
        public void setFilterItem(ItemStack stack) {
            player.setItemSlot(EquipmentSlot.MAINHAND, stack);
            this.stack = stack;
        }

        @Override
        public boolean stillValid(Player player) {
            return player.getMainHandItem().equals(stack);
        }

        @Override
        public boolean goBack() {
            return false;
        }
    }

    public static final class InventoryFilterAccess implements FilterAccess {
        private ItemStack stack;
        private final ItemAccess itemAccess;
        private final @Nullable Runnable goBackRunnable;

        public InventoryFilterAccess(ItemStack stack, ItemAccess itemAccess, @Nullable Runnable goBackRunnable) {
            this.stack = stack;
            this.itemAccess = itemAccess;
            this.goBackRunnable = goBackRunnable;
        }

        @Override
        public ItemStack getFilterItem() {
            return stack.copy();
        }

        @Override
        public void setFilterItem(ItemStack stack) {
            // Mainly just to deal with handlers that either return a copy or need to
            // setChanged.
            // TODO: Need to expose transaction awareness.
            try (Transaction transaction = Transaction.openRoot()) {
                itemAccess.exchange(ItemResource.of(stack), stack.count(), transaction);
                transaction.commit();
            }

            this.stack = stack;
        }

        @Override
        public boolean stillValid(Player player) {
            return itemAccess.getResource().equals(ItemResource.of(stack));
        }

        @Override
        public boolean goBack() {
            if (goBackRunnable != null) {
                goBackRunnable.run();
                return true;
            } else {
                return false;
            }
        }
    }
}
