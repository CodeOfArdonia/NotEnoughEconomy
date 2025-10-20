package com.iafenvoy.random.economy.screen.gui;

import com.iafenvoy.random.economy.RandomEconomy;
import com.iafenvoy.random.economy.network.payload.ChequeCheckInPayload;
import com.iafenvoy.random.economy.network.payload.ChequeCheckOutPayload;
import com.iafenvoy.random.economy.screen.handler.ChequeTableScreenHandler;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class ChequeTableScreen extends AbstractContainerScreen<ChequeTableScreenHandler> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(RandomEconomy.MOD_ID, "textures/gui/cheque_table.png");

    public ChequeTableScreen(ChequeTableScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
        this.imageHeight++;
    }

    @Override
    protected void init() {
        super.init();
        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;
        this.addRenderableWidget(Button.builder(Component.literal("←"), button -> PacketDistributor.sendToServer(ChequeCheckOutPayload.INSTANCE)).pos(i + 104, j + 18).size(16, 16).build());
        this.addRenderableWidget(Button.builder(Component.literal("→"), button -> PacketDistributor.sendToServer(ChequeCheckInPayload.INSTANCE)).pos(i + 104, j + 54).size(16, 16).build());
    }

    @Override
    public void render(@NotNull GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        this.renderTooltip(context, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics context, float delta, int mouseX, int mouseY) {
        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;
        context.blit(TEXTURE, i, j, 0, 0, this.imageWidth, this.imageHeight);
    }
}
