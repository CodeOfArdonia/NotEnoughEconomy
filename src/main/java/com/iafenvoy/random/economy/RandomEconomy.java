package com.iafenvoy.random.economy;

import com.iafenvoy.random.economy.item.block.entity.TradeStationBlockEntity;
import com.iafenvoy.random.economy.registry.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.Objects;

@Mod(RandomEconomy.MOD_ID)
@EventBusSubscriber
public final class RandomEconomy {
    public static final String MOD_ID = "random_economy";

    public RandomEconomy(ModContainer container, IEventBus bus) {
        NeeBlocks.REGISTRY.register(bus);
        NeeBlockEntities.REGISTRY.register(bus);
        NeeCreativeTabs.REGISTRY.register(bus);
        NeeDataComponents.REGISTRY.register(bus);
        NeeItems.REGISTRY.register(bus);
        NeeScreenHandlers.REGISTRY.register(bus);
        NeeSounds.REGISTRY.register(bus);
    }

    @SubscribeEvent
    public static void process(FMLCommonSetupEvent event) {
        event.enqueueWork(NeeItems::init);
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        LevelAccessor world = event.getLevel();
        BlockPos pos = event.getPos();
        Player player = event.getPlayer();
        if (world.getBlockState(pos).is(NeeBlocks.TRADE_STATION.get()) && world.getBlockEntity(pos) instanceof TradeStationBlockEntity be) {
            if (player.hasPermissions(2) && player.isCreative()) return;
            if (!Objects.equals(player.getUUID(), be.getOwner())) event.setCanceled(true);
        }
    }
}
