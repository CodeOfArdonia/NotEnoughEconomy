package com.iafenvoy.random.economy.screen;

import com.iafenvoy.random.economy.registry.NeeSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.inventory.ContainerLevelAccess;

public class ScreenHandlerUtils {
    public static void playCheckedSound(ContainerLevelAccess context) {
        context.execute((world, pos) -> world.playSound(null, pos, NeeSounds.CHECKED.get(), SoundSource.BLOCKS));
    }

    public static void playCoinsSound(ContainerLevelAccess context) {
        context.execute((world, pos) -> world.playSound(null, pos, NeeSounds.COINS.get(), SoundSource.BLOCKS));
    }
}
