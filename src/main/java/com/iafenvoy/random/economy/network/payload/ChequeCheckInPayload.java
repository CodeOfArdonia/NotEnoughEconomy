package com.iafenvoy.random.economy.network.payload;

import com.iafenvoy.random.economy.RandomEconomy;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public enum ChequeCheckInPayload implements CustomPacketPayload {
    INSTANCE;
    public static final Type<ChequeCheckInPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(RandomEconomy.MOD_ID, "cheque_check_in"));
    public static final StreamCodec<ByteBuf, ChequeCheckInPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
