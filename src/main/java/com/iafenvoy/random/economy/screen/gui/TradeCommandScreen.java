package com.iafenvoy.random.economy.screen.gui;

import com.iafenvoy.random.economy.RandomEconomy;
import com.iafenvoy.random.economy.network.payload.TradeStateChangePayload;
import com.iafenvoy.random.economy.screen.handler.TradeCommandScreenHandler;
import com.iafenvoy.random.economy.trade.TradeMessageType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class TradeCommandScreen extends AbstractContainerScreen<TradeCommandScreenHandler> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(RandomEconomy.MOD_ID, "textures/gui/trade_command.png");
    private Button self, another;
    private boolean accepted;

    public TradeCommandScreen(TradeCommandScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
        this.imageWidth = 175;
        this.imageHeight = 221;
        this.inventoryLabelY = 128;
    }

    @Override
    protected void init() {
        super.init();
        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;
        this.self = this.addRenderableWidget(Button.builder(Component.translatable("screen.random_economy.trade.button.accept"), button -> {
            this.accepted ^= true;
            PacketDistributor.sendToServer(new TradeStateChangePayload(this.accepted ? TradeMessageType.SELF_ACCEPT : TradeMessageType.SELF_CANCEL_ACCEPT));
            this.self.setMessage(Component.translatable("screen.random_economy.trade.button." + (this.accepted ? "accepted" : "accept")));
        }).pos(i + 7, j + 110).size(72, 16).build());
        this.another = this.addRenderableWidget(Button.builder(Component.translatable("screen.random_economy.trade.button.waiting"), button -> {
        }).pos(i + 97, j + 110).size(72, 16).build());
        this.another.active = false;
    }

    @Override
    public void render(@NotNull GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        this.renderTooltip(context, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(@NotNull GuiGraphics context, int mouseX, int mouseY) {
        super.renderLabels(context, mouseX, mouseY);
        context.drawString(this.font, this.menu.getAnotherPlayerName(), this.titleLabelX + 90, this.titleLabelY, 4210752, false);
    }

    @Override
    protected void renderBg(GuiGraphics context, float delta, int mouseX, int mouseY) {
        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;
        context.blit(TEXTURE, i, j, 0, 0, this.imageWidth, this.imageHeight);
    }

    @Override
    public void onClose() {
        super.onClose();
        PacketDistributor.sendToServer(new TradeStateChangePayload(TradeMessageType.SELF_CLOSE_SCREEN));
    }

    public static void onTradeStateChange(TradeStateChangePayload payload, IPayloadContext context) {
        TradeMessageType type = payload.message();
        Minecraft client = Minecraft.getInstance();
        if (!(client.screen instanceof TradeCommandScreen trade)) return;
        client.execute(switch (type) {
            case ANOTHER_ACCEPT ->
                    (Runnable) () -> trade.another.setMessage(Component.translatable("screen.random_economy.trade.button.accepted"));
            case ANOTHER_CANCEL_ACCEPT ->
                    (Runnable) () -> trade.another.setMessage(Component.translatable("screen.random_economy.trade.button.waiting"));
            case ANOTHER_CLOSE_SCREEN -> (Runnable) () -> client.setScreen(null);
            default -> TradeMessageType.EMPTY;
        });
    }
}
