package com.iafenvoy.random.economy.item;

import com.iafenvoy.random.economy.util.ThingWithPrice;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;

public class CoinItem extends Item implements ThingWithPrice {
    private static final List<CoinItem> COINS = new LinkedList<>();
    private final int value;

    public CoinItem(int value) {
        super(new Properties().rarity(Rarity.UNCOMMON));
        this.value = value;
        COINS.add(this);
    }

    public int getValue() {
        return this.value;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltipComponents, @NotNull TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        tooltipComponents.add(Component.translatable("item.random_economy.value", this.value));
    }

    public static int calculateValue(Container inv) {
        int value = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.getItem() instanceof CoinItem coinItem)
                value += coinItem.getValue() * stack.getCount();
        }
        return value;
    }

    public static List<ItemStack> calculateCoins(int value) {
        List<ItemStack> list = new LinkedList<>();
        for (CoinItem coinItem : COINS.stream().sorted(Comparator.comparingInt(CoinItem::getValue).reversed()).toList()) {
            int cnt = value / coinItem.getValue();
            value -= cnt * coinItem.getValue();
            while (cnt > 64) {
                list.add(new ItemStack(coinItem, 64));
                cnt -= 64;
            }
            if (cnt > 0) list.add(new ItemStack(coinItem, cnt));
        }
        return list;
    }
}
