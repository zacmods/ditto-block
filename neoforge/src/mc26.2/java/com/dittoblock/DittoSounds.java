package com.dittoblock;

import net.minecraft.world.level.block.state.BlockBehaviour;

import net.neoforged.neoforge.common.util.DeferredSoundType;

/** Gives the Ditto Block its plastic sounds, the sound events registered in {@link ModContent}. */
public final class DittoSounds {
	private DittoSounds() {
	}

	public static BlockBehaviour.Properties apply(BlockBehaviour.Properties properties) {
		return properties.sound(new DeferredSoundType(1.0F, 1.0F,
				ModContent.BREAK_SOUND, ModContent.STEP_SOUND, ModContent.PLACE_SOUND, ModContent.HIT_SOUND, ModContent.FALL_SOUND));
	}
}
