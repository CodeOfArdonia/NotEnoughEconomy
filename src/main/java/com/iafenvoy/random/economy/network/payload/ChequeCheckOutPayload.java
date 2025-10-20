package com.iafenvoy.random.economy.network.payload;

import com.iafenvoy.random.economy.RandomEconomy;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public enum ChequeCheckOutPayload implements CustomPacketPayload {
    INSTANCE;
    public static final Type<ChequeCheckOutPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(RandomEconomy.MOD_ID, "cheque_check_out"));
    public static final StreamCodec<ByteBuf, ChequeCheckOutPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
