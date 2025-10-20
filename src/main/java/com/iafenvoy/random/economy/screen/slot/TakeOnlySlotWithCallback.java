package com.iafenvoy.random.economy.screen.slot;

import java.util.function.IntConsumer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class TakeOnlySlotWithCallback extends TakeOnlySlot {
    private final AbstractContainerMenu handler;
    private final IntConsumer onTake;

    public TakeOnlySlotWithCallback(AbstractContainerMenu handler, Container inventory, int index, int x, int y, IntConsumer onTake) {
        super(inventory, index, x, y);
        this.handler = handler;
        this.onTake = onTake;
    }

    @Override
    protected void onSwapCraft(int amount) {
        this.onTake.accept(amount);
    }

    @Override
    public void onTake(@NotNull Player player, @NotNull ItemStack stack) {
        super.onTake(player, stack);
        this.onSwapCraft(stack.getCount());
        this.handler.slotsChanged(this.container);
    }
}
