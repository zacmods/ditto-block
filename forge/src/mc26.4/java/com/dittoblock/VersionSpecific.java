package com.dittoblock;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** The parts of the Ditto Block's settings that are written differently for Minecraft 26.4. */
public final class VersionSpecific {
	private VersionSpecific() {
	}

	/**
	 * In 26.4 block sounds are data: the set is data/dittoblock/block_sound_set/plastic.json, which names
	 * the sound events registered in {@link ModContent}.
	 */
	public static final ResourceKey<BlockSoundSet> PLASTIC_SOUNDS =
			ResourceKey.create(BlockSoundSets.GLASS.registryKey(), DittoBlockMod.id("plastic"));

	/** Adds the plastic sounds and the see-through rules to the block's settings. */
	public static BlockBehaviour.Properties blockProperties(BlockBehaviour.Properties properties) {
		return properties
				.sound(PLASTIC_SOUNDS)
				.isViewBlocking(VersionSpecific::isViewBlocking);
	}

	/**
	 * Whether the block blocks the view, used by smooth lighting and for the overlay you see with your
	 * head inside a block. Glass never does, so copies of it (and plain Ditto Blocks) don't either.
	 */
	private static boolean isViewBlocking(BlockState state, BlockGetter level, BlockPos pos, AABB box) {
		BlockState disguise = DittoBlock.disguiseAt(level, pos);

		if (disguise != null) {
			return disguise.isViewBlocking(level, pos, box);
		}

		return state.getValue(DittoBlock.OPAQUE);
	}
}
