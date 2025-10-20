package com.iafenvoy.random.economy.registry;

import com.iafenvoy.random.economy.RandomEconomy;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedList;
import java.util.List;
import java.util.function.Supplier;

@SuppressWarnings("unused")
public final class NeeCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, RandomEconomy.MOD_ID);

    public static final List<Supplier<Item>> ITEMS = new LinkedList<>();
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.random_economy.main"))
            .icon(() -> new ItemStack(NeeItems.CHEQUE.get()))
            .displayItems((context, entries) -> ITEMS.stream().map(Supplier::get).forEach(entries::accept))
            .build());

    public static DeferredHolder<CreativeModeTab, CreativeModeTab> register(String id, Supplier<CreativeModeTab> group) {
        return REGISTRY.register(id, group);
    }
}
