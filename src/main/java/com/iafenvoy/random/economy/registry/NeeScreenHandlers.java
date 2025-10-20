package com.iafenvoy.random.economy.registry;

import com.iafenvoy.random.economy.RandomEconomy;
import com.iafenvoy.random.economy.screen.handler.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class NeeScreenHandlers {
    public static final DeferredRegister<MenuType<?>> REGISTRY = DeferredRegister.create(Registries.MENU, RandomEconomy.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<ExchangeStationScreenHandler>> EXCHANGE_STATION = register("exchange_station", () -> new MenuType<>(ExchangeStationScreenHandler::new, FeatureFlags.VANILLA_SET));
    public static final DeferredHolder<MenuType<?>, MenuType<ChequeTableScreenHandler>> CHEQUE_TABLE = register("cheque_table", () -> new MenuType<>(ChequeTableScreenHandler::new, FeatureFlags.VANILLA_SET));
    public static final DeferredHolder<MenuType<?>, MenuType<TradeStationOwnerScreenHandler>> TRADE_STATION_OWNER = register("trade_station_owner", () -> new MenuType<>(TradeStationOwnerScreenHandler::new, FeatureFlags.VANILLA_SET));
    public static final DeferredHolder<MenuType<?>, MenuType<TradeStationCustomerScreenHandler>> TRADE_STATION_CUSTOMER = register("trade_station_customer", () -> new MenuType<>(TradeStationCustomerScreenHandler::new, FeatureFlags.VANILLA_SET));
    public static final DeferredHolder<MenuType<?>, MenuType<SystemStationOwnerScreenHandler>> SYSTEM_STATION_OWNER = register("system_station_owner", () -> new MenuType<>(SystemStationOwnerScreenHandler::new, FeatureFlags.VANILLA_SET));
    public static final DeferredHolder<MenuType<?>, MenuType<SystemStationCustomerScreenHandler>> SYSTEM_STATION_CUSTOMER = register("system_station_customer", () -> new MenuType<>(SystemStationCustomerScreenHandler::new, FeatureFlags.VANILLA_SET));
    public static final DeferredHolder<MenuType<?>, MenuType<TradeCommandScreenHandler>> TRADE_COMMAND = register("trade_command", () -> IMenuTypeExtension.create(TradeCommandScreenHandler::new));

    public static <T extends AbstractContainerMenu> DeferredHolder<MenuType<?>, MenuType<T>> register(String id, Supplier<MenuType<T>> handler) {
        return REGISTRY.register(id, handler);
    }
}
