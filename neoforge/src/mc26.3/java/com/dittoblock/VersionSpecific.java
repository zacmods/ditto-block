package com.dittoblock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import net.neoforged.neoforge.common.util.DeferredSoundType;

/** The parts of the Ditto Block's settings that are written differently for Minecraft 26.3. */
public final class VersionSpecific {
	private VersionSpecific() {
	}

	/** Adds the plastic sounds and the see-through rules to the block's settings. */
	public static BlockBehaviour.Properties blockProperties(BlockBehaviour.Properties properties) {
		return properties
				.sound(new DeferredSoundType(1.0F, 1.0F,
						ModContent.BREAK_SOUND, ModContent.STEP_SOUND, ModContent.PLACE_SOUND, ModContent.HIT_SOUND, ModContent.FALL_SOUND))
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
