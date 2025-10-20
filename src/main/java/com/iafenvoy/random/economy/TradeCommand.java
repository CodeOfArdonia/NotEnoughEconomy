package com.iafenvoy.random.economy;

import com.iafenvoy.random.economy.trade.PlayerExchangeHolder;
import it.unimi.dsi.fastutil.objects.Object2LongLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

@EventBusSubscriber
public class TradeCommand {
    private static final Map<Player, Player> REQUESTS = new HashMap<>();
    private static final Object2LongMap<Player> REQUEST_TIME = new Object2LongLinkedOpenHashMap<>();
    private static final long EXPIRE_TIME = (long) 60 * 1000;

    @SubscribeEvent
    public static void registerCommand(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("trade")
                .requires(CommandSourceStack::isPlayer)
                .then(Commands.argument("target", EntityArgument.player())
                        .executes(ctx -> {
                            ServerPlayer self = ctx.getSource().getPlayerOrException(), target = EntityArgument.getPlayer(ctx, "target");
                            if (self.distanceToSqr(target) > 5 * 5) {
                                self.sendSystemMessage(Component.translatable("command.random_economy.trade_too_far"));
                                return 1;
                            }
                            if (REQUESTS.get(target) == self) {
                                PlayerExchangeHolder.launchTrade(self, target);
                                REQUESTS.remove(self);
                                REQUESTS.remove(target);
                                return 1;
                            }
                            REQUESTS.put(self, target);
                            REQUEST_TIME.put(self, System.currentTimeMillis());
                            self.sendSystemMessage(Component.translatable("command.random_economy.trade_request_sent"));
                            target.sendSystemMessage(Component.translatable("command.random_economy.trade_request", self.getDisplayName()).withStyle(Style.EMPTY.withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/trade " + self.getGameProfile().getName()))));
                            return 1;
                        })
                ));
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        List<Player> forRemoval = new LinkedList<>();
        long cur = System.currentTimeMillis();
        for (Object2LongMap.Entry<Player> entry : REQUEST_TIME.object2LongEntrySet())
            if (entry.getLongValue() + EXPIRE_TIME < cur)
                forRemoval.add(entry.getKey());
        forRemoval.forEach(REQUESTS::remove);
        forRemoval.forEach(REQUEST_TIME::removeLong);
    }
}
