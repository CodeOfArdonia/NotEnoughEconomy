package com.iafenvoy.random.economy.trade;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.function.IntFunction;

public enum TradeMessageType implements StringRepresentable {
    ANOTHER_ACCEPT, ANOTHER_CANCEL_ACCEPT, ANOTHER_CLOSE_SCREEN, SELF_ACCEPT, SELF_CANCEL_ACCEPT, SELF_CLOSE_SCREEN;
    public static final Runnable EMPTY = () -> {
    };
    public static final IntFunction<TradeMessageType> BY_ID = ByIdMap.continuous(TradeMessageType::ordinal, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
    public static final StreamCodec<ByteBuf, TradeMessageType> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, TradeMessageType::ordinal);

    @Override
    public @NotNull String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
