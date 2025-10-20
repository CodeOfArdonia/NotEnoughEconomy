package com.iafenvoy.random.economy.network.payload;

import com.iafenvoy.random.economy.RandomEconomy;
import com.iafenvoy.random.economy.trade.TradeMessageType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record TradeStateChangePayload(TradeMessageType message) implements CustomPacketPayload {
    public static final Type<TradeStateChangePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(RandomEconomy.MOD_ID, "trade_state_change"));
    public static final StreamCodec<ByteBuf, TradeStateChangePayload> STREAM_CODEC = StreamCodec.composite(
            TradeMessageType.STREAM_CODEC, TradeStateChangePayload::message,
            TradeStateChangePayload::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
