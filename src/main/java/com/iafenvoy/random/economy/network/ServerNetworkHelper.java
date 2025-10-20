package com.iafenvoy.random.economy.network;

import com.iafenvoy.random.economy.network.payload.ChequeCheckInPayload;
import com.iafenvoy.random.economy.network.payload.ChequeCheckOutPayload;
import com.iafenvoy.random.economy.network.payload.TradeStateChangePayload;
import com.iafenvoy.random.economy.network.payload.TradeWithStationPayload;
import com.iafenvoy.random.economy.screen.handler.ChequeTableScreenHandler;
import com.iafenvoy.random.economy.screen.handler.SystemStationCustomerScreenHandler;
import com.iafenvoy.random.economy.screen.handler.TradeStationCustomerScreenHandler;
import com.iafenvoy.random.economy.trade.PlayerExchangeHolder;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ServerNetworkHelper {
    public static void onChequeCheckIn(ChequeCheckInPayload payload, IPayloadContext context) {
        if (context.player().containerMenu instanceof ChequeTableScreenHandler h)
            h.checkIn(context.player());
    }

    public static void onChequeCheckOut(ChequeCheckOutPayload payload, IPayloadContext context) {
        if (context.player().containerMenu instanceof ChequeTableScreenHandler h)
            h.checkOut(context.player());
    }

    public static void onTradeWithStation(TradeWithStationPayload payload, IPayloadContext context) {
        if (context.player().containerMenu instanceof TradeStationCustomerScreenHandler h)
            h.trade(context.player());
        if (context.player().containerMenu instanceof SystemStationCustomerScreenHandler h)
            h.trade(context.player());
    }

    public static void onTradeStateChange(TradeStateChangePayload payload, IPayloadContext context) {
        PlayerExchangeHolder.onTradeStateChange(payload, context);
    }
}
