package com.iafenvoy.random.economy.registry;

import com.iafenvoy.random.economy.render.SystemStationBlockEntityRenderer;
import com.iafenvoy.random.economy.render.TradeStationBlockEntityRenderer;
import com.iafenvoy.random.economy.screen.gui.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(Dist.CLIENT)
public final class NeeRenderers {
    @SubscribeEvent
    public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(NeeBlockEntities.TRADE_STATION.get(), TradeStationBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(NeeBlockEntities.SYSTEM_STATION.get(), SystemStationBlockEntityRenderer::new);
    }

    @SubscribeEvent
    public static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(NeeScreenHandlers.EXCHANGE_STATION.get(), ExchangeStationScreen::new);
        event.register(NeeScreenHandlers.CHEQUE_TABLE.get(), ChequeTableScreen::new);
        event.register(NeeScreenHandlers.TRADE_STATION_OWNER.get(), TradeStationOwnerScreen::new);
        event.register(NeeScreenHandlers.TRADE_STATION_CUSTOMER.get(), TradeStationCustomerScreen::new);
        event.register(NeeScreenHandlers.SYSTEM_STATION_OWNER.get(), SystemStationOwnerScreen::new);
        event.register(NeeScreenHandlers.SYSTEM_STATION_CUSTOMER.get(), SystemStationCustomerScreen::new);
        event.register(NeeScreenHandlers.TRADE_COMMAND.get(), TradeCommandScreen::new);
    }
}
