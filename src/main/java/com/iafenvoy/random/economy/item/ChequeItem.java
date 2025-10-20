package com.iafenvoy.random.economy.item;

import com.iafenvoy.random.economy.item.component.ChequeComponent;
import com.iafenvoy.random.economy.registry.NeeDataComponents;
import com.iafenvoy.random.economy.registry.NeeItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ChequeItem extends Item {
    private static final String VALUE_KEY = "cheque_value";
    private static final String OWNER_KEY = "cheque_owner";

    public ChequeItem() {
        super(new Properties().rarity(Rarity.RARE).component(NeeDataComponents.CHEQUE, ChequeComponent.EMPTY));
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltipComponents, @NotNull TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        int value = getValue(stack);
        String owner = getOwner(stack);
        if (value > 0) tooltipComponents.add(Component.translatable("item.random_economy.value", value));
        if (owner != null) tooltipComponents.add(Component.translatable("item.random_economy.owner", owner));
    }

    public static int getValue(ItemStack stack) {
        return stack.getOrDefault(NeeDataComponents.CHEQUE, ChequeComponent.EMPTY).value();
    }

    @Nullable
    public static String getOwner(ItemStack stack) {
        return stack.getOrDefault(NeeDataComponents.CHEQUE, ChequeComponent.EMPTY).owner();
    }

    public static ItemStack create(int value, String owner) {
        ItemStack stack = new ItemStack(NeeItems.CHEQUE.get());
        stack.set(NeeDataComponents.CHEQUE, new ChequeComponent(value, owner));
        return stack;
    }
}
