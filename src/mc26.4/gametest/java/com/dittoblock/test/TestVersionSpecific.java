package com.dittoblock.test;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import com.dittoblock.VersionSpecific;

/** The parts of the game tests that are written differently for Minecraft 26.4. */
final class TestVersionSpecific {
	private TestVersionSpecific() {
	}

	static boolean isViewBlocking(BlockState state, ServerLevel level, BlockPos pos) {
		return state.isViewBlocking(level, pos, new AABB(pos));
	}

	/** In 26.4 block sounds are data: check data/dittoblock/block_sound_set/plastic.json loaded. */
	static void checkPlasticSounds(GameTestHelper helper) {
		boolean present = helper.getLevel().registryAccess()
				.lookupOrThrow(VersionSpecific.PLASTIC_SOUNDS.registryKey())
				.get(VersionSpecific.PLASTIC_SOUNDS)
				.isPresent();
		helper.assertTrue(present, Component.literal("dittoblock:plastic block sound set is missing"));
	}
}
