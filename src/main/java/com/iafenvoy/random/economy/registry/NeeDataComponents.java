package com.iafenvoy.random.economy.registry;

import com.iafenvoy.random.economy.RandomEconomy;
import com.iafenvoy.random.economy.item.component.ChequeComponent;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class NeeDataComponents {
    public static final DeferredRegister<DataComponentType<?>> REGISTRY = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, RandomEconomy.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ChequeComponent>> CHEQUE = register("cheque", () -> DataComponentType.<ChequeComponent>builder().persistent(ChequeComponent.CODEC).build());

    public static <T> DeferredHolder<DataComponentType<?>, DataComponentType<T>> register(String id, Supplier<DataComponentType<T>> group) {
        return REGISTRY.register(id, group);
    }
}
