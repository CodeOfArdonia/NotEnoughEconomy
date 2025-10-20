package com.iafenvoy.random.economy.item.block.entity;

import com.iafenvoy.random.economy.registry.NeeBlockEntities;
import com.iafenvoy.random.economy.screen.handler.SystemStationCustomerScreenHandler;
import com.iafenvoy.random.economy.screen.handler.SystemStationOwnerScreenHandler;
import com.iafenvoy.random.economy.screen.inventory.ImplementedInventory;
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
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class SystemStationBlockEntity extends BlockEntity implements MenuProvider {
    private static final String OWNER_KEY = "owner";
    private static final String OWNER_NAME_KEY = "owner_name";
    @Nullable
    private UUID owner;
    @Nullable
    private String ownerNameCache;
    private final NonNullList<ItemStack> left = NonNullList.withSize(12, ItemStack.EMPTY);
    private final NonNullList<ItemStack> right = NonNullList.withSize(12, ItemStack.EMPTY);
    private final NonNullList<ItemStack> display = NonNullList.withSize(1, ItemStack.EMPTY);

    public SystemStationBlockEntity(BlockPos pos, BlockState state) {
        super(NeeBlockEntities.SYSTEM_STATION.get(), pos, state);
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
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag nbt, HolderLookup.@NotNull Provider registries) {
        super.saveAdditional(nbt, registries);
        if (this.owner != null) nbt.putUUID(OWNER_KEY, this.owner);
        if (this.ownerNameCache != null) nbt.putString(OWNER_NAME_KEY, this.ownerNameCache);
        nbt.put("display", ContainerHelper.saveAllItems(new CompoundTag(), this.display, registries));
        nbt.put("left", ContainerHelper.saveAllItems(new CompoundTag(), this.left, registries));
        nbt.put("right", ContainerHelper.saveAllItems(new CompoundTag(), this.right, registries));
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("screen.random_economy.system_station");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int syncId, @NotNull Inventory playerInventory, Player player) {
        ContainerLevelAccess ctx = ContainerLevelAccess.create(this.level, this.worldPosition);
        if (player.hasPermissions(2) && player.isShiftKeyDown() && player.isCreative())
            return new SystemStationOwnerScreenHandler(syncId,
                    playerInventory,
                    ImplementedInventory.of(this.left, this::setChanged),
                    ImplementedInventory.of(this.right, () -> {
                        this.setChanged();
                        if (this.level != null)
                            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 0);
                    }),
                    ImplementedInventory.of(this.display, () -> {
                        this.setChanged();
                        if (this.level != null)
                            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 0);
                    }),
                    ctx);
        else return new SystemStationCustomerScreenHandler(syncId, playerInventory,
                ImplementedInventory.of(this.left),
                ImplementedInventory.of(this.right),
                ctx);
    }

    public ItemStack getDisplayStack() {
        return this.right.getFirst();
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
