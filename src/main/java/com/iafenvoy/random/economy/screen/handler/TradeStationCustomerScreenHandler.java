package com.iafenvoy.random.economy.screen.handler;

import com.iafenvoy.random.economy.registry.NeeBlocks;
import com.iafenvoy.random.economy.registry.NeeScreenHandlers;
import com.iafenvoy.random.economy.screen.InventoryUtil;
import com.iafenvoy.random.economy.screen.ScreenHandlerUtils;
import com.iafenvoy.random.economy.screen.slot.DisplayOnlySlot;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class TradeStationCustomerScreenHandler extends AbstractContainerMenu {
    private final Container left, right;
    private final ContainerLevelAccess context;
    private final Container inventory;

    public TradeStationCustomerScreenHandler(int syncId, Inventory playerInventory) {
        this(syncId, playerInventory, new SimpleContainer(12), new SimpleContainer(12), new SimpleContainer(1), ContainerLevelAccess.NULL);
    }

    public TradeStationCustomerScreenHandler(int syncId, Inventory playerInventory, Container left, Container right, Container inventory, ContainerLevelAccess context) {
        super(NeeScreenHandlers.TRADE_STATION_CUSTOMER.get(), syncId);
        checkContainerSize(left, 12);
        checkContainerSize(right, 12);
        this.left = left;
        this.right = right;
        this.inventory = inventory;
        this.context = context;
        for (int i = 0; i < 3; ++i)
            for (int j = 0; j < 4; ++j)
                this.addSlot(new DisplayOnlySlot(this.left, j + i * 4, 8 + j * 18, 18 + i * 18));
        for (int i = 0; i < 3; ++i)
            for (int j = 0; j < 4; ++j)
                this.addSlot(new DisplayOnlySlot(this.right, j + i * 4, 98 + j * 18, 18 + i * 18));
        for (int i = 0; i < 3; ++i)
            for (int j = 0; j < 9; ++j)
                this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
        for (int i = 0; i < 9; ++i)
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return stillValid(this.context, player, NeeBlocks.TRADE_STATION.get());
    }

    public void trade(Player player) {
        Inventory inventory = player.getInventory();
        if (!InventoryUtil.hasAllItems(this.inventory, this.right)) {
            player.sendSystemMessage(Component.translatable("screen.random_economy.failure.no_enough_goods"));
            return;
        }
        if (!InventoryUtil.hasAllItems(inventory, this.left)) {
            player.sendSystemMessage(Component.translatable("screen.random_economy.failure.no_enough_money"));
            return;
        }
        if (!InventoryUtil.canFitItems(this.inventory, this.left, this.right)) {
            player.sendSystemMessage(Component.translatable("screen.random_economy.failure.no_enough_space"));
            return;
        }
        InventoryUtil.removeItems(inventory, this.left);
        InventoryUtil.removeItems(this.inventory, this.right);
        InventoryUtil.insertItems(inventory, this.right);
        InventoryUtil.insertItems(this.inventory, this.left);
        ScreenHandlerUtils.playCheckedSound(this.context);
    }
}
