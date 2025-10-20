package com.iafenvoy.random.economy.item.block.entity;

import com.iafenvoy.random.economy.registry.NeeBlockEntities;
import com.iafenvoy.random.economy.registry.NeeBlocks;
import com.iafenvoy.random.economy.screen.handler.TradeStationCustomerScreenHandler;
import com.iafenvoy.random.economy.screen.handler.TradeStationOwnerScreenHandler;
import com.iafenvoy.random.economy.screen.inventory.ImplementedInventory;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class TradeStationBlockEntity extends BlockEntity implements MenuProvider {
    private static final String OWNER_KEY = "owner";
    private static final String OWNER_NAME_KEY = "owner_name";
    @Nullable
    private UUID owner;
    @Nullable
    private String ownerNameCache;
    private final NonNullList<ItemStack> left = NonNullList.withSize(12, ItemStack.EMPTY);
    private final NonNullList<ItemStack> right = NonNullList.withSize(12, ItemStack.EMPTY);
    private final NonNullList<ItemStack> inventory = NonNullList.withSize(21, ItemStack.EMPTY);
    private final NonNullList<ItemStack> display = NonNullList.withSize(1, ItemStack.EMPTY);

    public TradeStationBlockEntity(BlockPos pos, BlockState state) {
        super(NeeBlockEntities.TRADE_STATION.get(), pos, state);
    }

    @Override
    public void loadAdditional(@NotNull CompoundTag nbt, HolderLookup.@NotNull Provider registries) {
        super.loadAdditional(nbt, registries);
        if (nbt.contains(OWNER_KEY, Tag.TAG_INT_ARRAY)) this.owner = nbt.getUUID(OWNER_KEY);
        if (nbt.contains(OWNER_NAME_KEY, Tag.TAG_STRING)) this.ownerNameCache = nbt.getString(OWNER_NAME_KEY);
        this.display.clear();
        ContainerHelper.loadAllItems(nbt.getCompound("display"), this.display, registries);
        ContainerHelper.loadAllItems(nbt.getCompound("left"), this.left, registries);
        ContainerHelper.loadAllItems(nbt.getCompound("right"), this.right, registries);
        ContainerHelper.loadAllItems(nbt.getCompound("inventory"), this.inventory, registries);
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag nbt, HolderLookup.@NotNull Provider registries) {
        super.saveAdditional(nbt, registries);
        if (this.owner != null) nbt.putUUID(OWNER_KEY, this.owner);
        if (this.ownerNameCache != null) nbt.putString(OWNER_NAME_KEY, this.ownerNameCache);
        nbt.put("display", ContainerHelper.saveAllItems(new CompoundTag(), this.display, registries));
        nbt.put("left", ContainerHelper.saveAllItems(new CompoundTag(), this.left, registries));
        nbt.put("right", ContainerHelper.saveAllItems(new CompoundTag(), this.right, registries));
        nbt.put("inventory", ContainerHelper.saveAllItems(new CompoundTag(), this.inventory, registries));
    }

    public @Nullable UUID getOwner() {
        return this.owner;
    }

    public void setOwner(@Nullable UUID owner) {
        this.owner = owner;
        this.ownerNameCache = Optional.ofNullable(this.getLevel()).map(x -> x.getPlayerByUUID(owner)).map(Player::getGameProfile).map(GameProfile::getName).orElse(null);
        this.setChanged();
        if (this.level != null)
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 0);
    }

    public Component getFloatingName() {
        String ownerName = this.getOwnerName();
        if (ownerName != null)
            return Component.translatable("screen.random_economy.trade_station_float", ownerName);
        return Component.translatable("screen.random_economy.trade_station_empty");
    }

    @Override
    public @NotNull Component getDisplayName() {
        String ownerName = this.getOwnerName();
        if (ownerName != null)
            return Component.translatable("screen.random_economy.trade_station", ownerName);
        return Component.translatable("screen.random_economy.trade_station_empty");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int syncId, @NotNull Inventory playerInventory, Player player) {
        ContainerLevelAccess ctx = ContainerLevelAccess.create(this.level, this.worldPosition);
        if (Objects.equals(this.getOwner(), player.getUUID())) return new TradeStationOwnerScreenHandler(syncId,
                playerInventory,
                ImplementedInventory.of(this.left, this::setChanged),
                ImplementedInventory.of(this.right, this::setChanged),
                ImplementedInventory.of(this.inventory, this::setChanged),
                ImplementedInventory.of(this.display, () -> {
                    this.setChanged();
                    if (this.level != null)
                        this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 0);
                }),
                ctx);
        else return new TradeStationCustomerScreenHandler(syncId, playerInventory,
                ImplementedInventory.of(this.left),
                ImplementedInventory.of(this.right),
                ImplementedInventory.of(this.inventory, this::setChanged),
                ctx);
    }

    public ItemStack getDisplayStack() {
        return this.display.getFirst();
    }

    @Nullable
    public String getOwnerName() {
        if (this.getOwner() == null) return this.ownerNameCache;
        return Optional.ofNullable(this.getLevel()).map(x -> x.getPlayerByUUID(this.getOwner())).map(Player::getGameProfile).map(GameProfile::getName).orElse(this.ownerNameCache);
    }

    public void dropInventory() {
        assert this.level != null;
        for (ItemStack stack : this.inventory) {
            ItemEntity itemEntity = new ItemEntity(this.level, (double) this.worldPosition.getX() + 0.5, (double) this.worldPosition.getY() + 0.5, (double) this.worldPosition.getZ() + 0.5, stack);
            itemEntity.setDefaultPickUpDelay();
            this.level.addFreshEntity(itemEntity);
        }
    }

    public void dropFullBlock(HolderLookup.Provider registries) {
        assert this.level != null;
        ItemStack stack = new ItemStack(NeeBlocks.TRADE_STATION.get());
        CompoundTag compound = new CompoundTag();
        this.saveAdditional(compound, registries);
        BlockItem.setBlockEntityData(stack, NeeBlockEntities.TRADE_STATION.get(), compound);
        ItemEntity itemEntity = new ItemEntity(this.level, (double) this.worldPosition.getX() + 0.5, (double) this.worldPosition.getY() + 0.5, (double) this.worldPosition.getZ() + 0.5, stack);
        itemEntity.setDefaultPickUpDelay();
        this.level.addFreshEntity(itemEntity);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.@NotNull Provider registries) {
        return this.saveWithoutMetadata(registries);
    }
}
