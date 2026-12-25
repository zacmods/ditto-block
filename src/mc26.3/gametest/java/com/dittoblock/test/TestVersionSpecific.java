package com.dittoblock.test;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import com.dittoblock.ModContent;

/** The parts of the game tests that are written differently for Minecraft 26.3. */
final class TestVersionSpecific {
	private TestVersionSpecific() {
	}

	static boolean isViewBlocking(BlockState state, ServerLevel level, BlockPos pos) {
		return state.isViewBlocking(level, pos, new AABB(pos));
	}

	/** Before 26.4 block sounds are set in code: check the Ditto Block got its own plastic ones. */
	static void checkPlasticSounds(GameTestHelper helper) {
		boolean plastic = ModContent.DITTO_BLOCK.defaultBlockState().getSoundType().getBreakSound() == ModContent.BREAK_SOUND;
		helper.assertTrue(plastic, Component.literal("The Ditto Block doesn't use its plastic sounds"));
	}
}
