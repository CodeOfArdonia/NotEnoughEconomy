package com.iafenvoy.random.economy.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.Nullable;

public record ChequeComponent(int value, @Nullable String owner) {
    public static final ChequeComponent EMPTY = new ChequeComponent(0, null);
    public static final Codec<ChequeComponent> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.fieldOf("value").forGetter(ChequeComponent::value),
            Codec.STRING.fieldOf("owner").forGetter(ChequeComponent::owner)
    ).apply(i, ChequeComponent::new));
}
