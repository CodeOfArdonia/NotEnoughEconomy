package com.iafenvoy.random.economy.registry;

import com.iafenvoy.random.economy.RandomEconomy;
import com.iafenvoy.random.economy.item.block.entity.SystemStationBlockEntity;
import com.iafenvoy.random.economy.item.block.entity.TradeStationBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

@SuppressWarnings("DataFlowIssue")
public final class NeeBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> REGISTRY = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RandomEconomy.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TradeStationBlockEntity>> TRADE_STATION = register("trade_station", () -> BlockEntityType.Builder.of(TradeStationBlockEntity::new, NeeBlocks.TRADE_STATION.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SystemStationBlockEntity>> SYSTEM_STATION = register("system_station", () -> BlockEntityType.Builder.of(SystemStationBlockEntity::new, NeeBlocks.SYSTEM_STATION.get()).build(null));

    public static <T extends BlockEntity> DeferredHolder<BlockEntityType<?>, BlockEntityType<T>> register(String id, Supplier<BlockEntityType<T>> type) {
        return REGISTRY.register(id, type);
    }
}
