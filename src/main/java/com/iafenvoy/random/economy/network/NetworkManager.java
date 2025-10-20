package com.iafenvoy.random.economy.network;

import com.iafenvoy.random.economy.network.payload.ChequeCheckInPayload;
import com.iafenvoy.random.economy.network.payload.ChequeCheckOutPayload;
import com.iafenvoy.random.economy.network.payload.TradeStateChangePayload;
import com.iafenvoy.random.economy.network.payload.TradeWithStationPayload;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.DirectionalPayloadHandler;
import net.neoforged.neoforge.network.handling.MainThreadPayloadHandler;

@EventBusSubscriber
public final class NetworkManager {
    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
                .playToServer(ChequeCheckInPayload.TYPE, ChequeCheckInPayload.STREAM_CODEC, new MainThreadPayloadHandler<>(ServerNetworkHelper::onChequeCheckIn))
                .playToServer(ChequeCheckOutPayload.TYPE, ChequeCheckOutPayload.STREAM_CODEC, new MainThreadPayloadHandler<>(ServerNetworkHelper::onChequeCheckOut))
                .playToServer(TradeWithStationPayload.TYPE, TradeWithStationPayload.STREAM_CODEC, new MainThreadPayloadHandler<>(ServerNetworkHelper::onTradeWithStation))
                .playBidirectional(TradeStateChangePayload.TYPE, TradeStateChangePayload.STREAM_CODEC, new DirectionalPayloadHandler<>(
                        new MainThreadPayloadHandler<>(ClientNetworkHelper::onTradeStateChange),
                        new MainThreadPayloadHandler<>(ServerNetworkHelper::onTradeStateChange)
                ));
    }
}
