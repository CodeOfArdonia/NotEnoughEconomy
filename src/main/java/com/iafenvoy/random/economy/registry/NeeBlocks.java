package com.iafenvoy.random.economy.registry;

import com.iafenvoy.random.economy.RandomEconomy;
import com.iafenvoy.random.economy.item.block.ChequeTableBlock;
import com.iafenvoy.random.economy.item.block.ExchangeStationBlock;
import com.iafenvoy.random.economy.item.block.SystemStationBlock;
import com.iafenvoy.random.economy.item.block.TradeStationBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class NeeBlocks {
    public static final DeferredRegister.Blocks REGISTRY = DeferredRegister.createBlocks(RandomEconomy.MOD_ID);

    public static final DeferredBlock<ExchangeStationBlock> EXCHANGE_STATION = register("exchange_station", ExchangeStationBlock::new);
    public static final DeferredBlock<ChequeTableBlock> CHEQUE_TABLE = register("cheque_table", ChequeTableBlock::new);
    public static final DeferredBlock<TradeStationBlock> TRADE_STATION = register("trade_station", TradeStationBlock::new);
    public static final DeferredBlock<SystemStationBlock> SYSTEM_STATION = register("system_station", SystemStationBlock::new);

    public static <T extends Block> DeferredBlock<T> register(String id, Supplier<T> block) {
        DeferredBlock<T> r = REGISTRY.register(id, block);
        NeeItems.register(id, () -> new BlockItem(r.get(), new Item.Properties()));
        return r;
    }
}
