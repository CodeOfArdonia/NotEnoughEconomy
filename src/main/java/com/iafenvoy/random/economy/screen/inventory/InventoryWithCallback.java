package com.iafenvoy.random.economy.screen.inventory;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class InventoryWithCallback extends SimpleContainer {
    private final AbstractContainerMenu handler;

    public InventoryWithCallback(int size, AbstractContainerMenu handler) {
        super(size);
        this.handler = handler;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        this.handler.slotsChanged(this);
    }
}
