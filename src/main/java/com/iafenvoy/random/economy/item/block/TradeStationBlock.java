package com.iafenvoy.random.economy.item.block;

import com.iafenvoy.random.economy.item.block.entity.TradeStationBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public class TradeStationBlock extends WorkStationBlock implements EntityBlock {
    public TradeStationBlock() {
        super(Properties.ofFullCopy(Blocks.CRAFTING_TABLE));
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new TradeStationBlockEntity(pos, state);
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(@NotNull BlockState state, Level level, @NotNull BlockPos pos, @NotNull Player player, @NotNull BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof TradeStationBlockEntity blockEntity) {
            player.openMenu(blockEntity);
            return InteractionResult.SUCCESS;
        }
        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    public void setPlacedBy(@NotNull Level world, @NotNull BlockPos pos, @NotNull BlockState state, @Nullable LivingEntity placer, @NotNull ItemStack itemStack) {
        super.setPlacedBy(world, pos, state, placer, itemStack);
        CompoundTag compound = itemStack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY).copyTag();
        if (world.getBlockEntity(pos) instanceof TradeStationBlockEntity blockEntity)
            if (!compound.isEmpty()) blockEntity.loadAdditional(compound, world.registryAccess());
            else if (placer instanceof Player player) blockEntity.setOwner(player.getUUID());
    }

    @Override
    public @NotNull BlockState playerWillDestroy(Level world, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull Player player) {
        if (world.getBlockEntity(pos) instanceof TradeStationBlockEntity blockEntity) {
            if (Objects.equals(player.getUUID(), blockEntity.getOwner()))
                blockEntity.dropInventory();
            else if (player.hasPermissions(2) && player.isCreative())
                blockEntity.dropFullBlock(world.registryAccess());
        }
        super.playerWillDestroy(world, pos, state, player);
        return state;
    }
}
