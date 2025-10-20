package com.iafenvoy.random.economy.network;

import com.iafenvoy.random.economy.network.payload.TradeStateChangePayload;
import com.iafenvoy.random.economy.screen.gui.TradeCommandScreen;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ClientNetworkHelper {
    public static void onTradeStateChange(TradeStateChangePayload payload, IPayloadContext context) {
        TradeCommandScreen.onTradeStateChange(payload, context);
    }
}
