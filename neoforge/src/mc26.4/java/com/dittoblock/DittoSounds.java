package com.dittoblock;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Gives the Ditto Block its plastic sounds. In 26.4 block sounds are data: the set is
 * data/dittoblock/block_sound_set/plastic.json, which names the sound events registered in {@link ModContent}.
 */
public final class DittoSounds {
	private DittoSounds() {
	}

	public static final ResourceKey<BlockSoundSet> PLASTIC =
			ResourceKey.create(BlockSoundSets.GLASS.registryKey(), DittoBlockMod.id("plastic"));

	public static BlockBehaviour.Properties apply(BlockBehaviour.Properties properties) {
		return properties.sound(PLASTIC);
	}
}
