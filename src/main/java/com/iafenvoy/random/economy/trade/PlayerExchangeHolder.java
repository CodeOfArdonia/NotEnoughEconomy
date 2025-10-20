package com.iafenvoy.random.economy.trade;

import com.iafenvoy.random.economy.network.payload.TradeStateChangePayload;
import com.iafenvoy.random.economy.screen.InventoryUtil;
import com.iafenvoy.random.economy.screen.handler.TradeCommandScreenHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public final class PlayerExchangeHolder {
    private static final List<PlayerExchangeHolder> PENDING = new LinkedList<>();
    private static final Map<ServerPlayer, PlayerExchangeHolder> HOLDER_BY_PLAYER = new HashMap<>();
    private static final Map<ServerPlayer, Single> SINGLE_BY_PLAYER = new HashMap<>();
    private final Single user1, user2;

    private PlayerExchangeHolder(ServerPlayer user1, ServerPlayer user2) {
        this.user1 = new Single(user1, new SimpleContainer(20));
        this.user2 = new Single(user2, new SimpleContainer(20));
        PENDING.add(this);
        HOLDER_BY_PLAYER.put(user1, this);
        HOLDER_BY_PLAYER.put(user2, this);
        SINGLE_BY_PLAYER.put(user1, this.user1);
        SINGLE_BY_PLAYER.put(user2, this.user2);
    }

    public void onCancel(Component canceller) {
        InventoryUtil.insertItems(this.user1.player.getInventory(), this.user1.inventory);
        InventoryUtil.insertItems(this.user2.player.getInventory(), this.user2.inventory);
        this.user1.player.sendSystemMessage(Component.translatable("command.random_economy.trade_cancel", canceller));
        this.user2.player.sendSystemMessage(Component.translatable("command.random_economy.trade_cancel", canceller));
        this.close();
    }

    public void onConfirm() {
        InventoryUtil.insertItems(this.user1.player.getInventory(), this.user2.inventory);
        InventoryUtil.insertItems(this.user2.player.getInventory(), this.user1.inventory);
        this.user1.player.sendSystemMessage(Component.translatable("command.random_economy.trade_success"));
        this.user2.player.sendSystemMessage(Component.translatable("command.random_economy.trade_success"));
        this.close();
    }

    public void close() {
        PENDING.remove(this);
        this.closeInternal();
    }

    private void closeInternal() {
        HOLDER_BY_PLAYER.remove(this.user1.player);
        HOLDER_BY_PLAYER.remove(this.user2.player);
        SINGLE_BY_PLAYER.remove(this.user1.player);
        SINGLE_BY_PLAYER.remove(this.user2.player);
        closeTradeScreen(this.user1.player);
        closeTradeScreen(this.user2.player);
    }

    public void checkTrade() {
        if (this.user1.accepted && this.user2.accepted) this.onConfirm();
    }

    public void openScreen() {
        this.openScreen(this.user1, this.user2);
        this.openScreen(this.user2, this.user1);
    }

    private void openScreen(Single current, Single another) {
        Component anotherName = another.player.getDisplayName();
        current.player.openMenu(new MenuProvider() {
            @Override
            public @NotNull Component getDisplayName() {
                return Component.translatable("screen.random_economy.trade");
            }

            @Override
            public @NotNull AbstractContainerMenu createMenu(int syncId, @NotNull Inventory inventory, @NotNull Player player) {
                return new TradeCommandScreenHandler(syncId, inventory, current.inventory, another.inventory, anotherName);
            }
        }, buf -> ComponentSerialization.STREAM_CODEC.encode(buf, anotherName));
    }

    private Single getAnother(Single self) {
        return self == this.user1 ? this.user2 : this.user1;
    }

    private boolean isIn(Single single) {
        return single == this.user1 || single == this.user2;
    }

    public static void closeTradeScreen(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new TradeStateChangePayload(TradeMessageType.ANOTHER_CLOSE_SCREEN));
    }

    public static void sendAcceptState(ServerPlayer player, boolean accepted) {
        PacketDistributor.sendToPlayer(player, new TradeStateChangePayload(accepted ? TradeMessageType.ANOTHER_ACCEPT : TradeMessageType.ANOTHER_CANCEL_ACCEPT));
    }

    public static void launchTrade(ServerPlayer user1, ServerPlayer user2) {
        new PlayerExchangeHolder(user1, user2).openScreen();
    }

    public static void onTradeStateChange(TradeStateChangePayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;
        PlayerExchangeHolder holder = HOLDER_BY_PLAYER.get(player);
        PlayerExchangeHolder.Single single = SINGLE_BY_PLAYER.get(player);
        if (holder == null || !holder.isIn(single)) return;
        PlayerExchangeHolder.Single another = holder.getAnother(single);
        TradeMessageType type = payload.message();
        switch (type) {
            case SELF_ACCEPT -> {
                single.accepted = true;
                sendAcceptState(another.player, true);
                holder.checkTrade();
            }
            case SELF_CANCEL_ACCEPT -> {
                single.accepted = false;
                sendAcceptState(another.player, false);
            }
            case SELF_CLOSE_SCREEN ->
                    holder.onCancel(single.player.getDisplayName().plainCopy().withStyle(ChatFormatting.RED));
        }
    }

    private static class Single {
        private final ServerPlayer player;
        private final Container inventory;
        private boolean accepted;

        private Single(ServerPlayer player, Container inventory) {
            this.player = player;
            this.inventory = inventory;
        }
    }
}
