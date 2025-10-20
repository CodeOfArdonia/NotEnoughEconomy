package com.iafenvoy.random.economy.screen.slot;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class FakeItemSlot extends Slot {
    private final AbstractContainerMenu handler;

    public FakeItemSlot(AbstractContainerMenu handler, Container inventory, int index, int x, int y) {
        super(inventory, index, x, y);
        this.handler = handler;
    }

    @Override
    public boolean mayPickup(@NotNull Player playerEntity) {
        this.setByPlayer(ItemStack.EMPTY);
        this.handler.slotsChanged(this.container);
        return false;
    }

    @Override
    public @NotNull ItemStack safeInsert(ItemStack stack, int count) {
        this.setByPlayer(stack.copy());
        this.handler.slotsChanged(this.container);
        return stack;
    }
}
