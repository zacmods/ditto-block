package com.dittoblock;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Decides what a Ditto Block will turn into when it is placed against a block.
 */
public final class DittoRules {
	private DittoRules() {
	}

	/**
	 * Works out the look a new Ditto Block should take when placed against {@code target}.
	 *
	 * @return the block state to copy, or {@code null} to stay a plain Ditto Block
	 */
	public static @Nullable BlockState resolveCopy(BlockState target, Level level, BlockPos targetPos, BlockPlaceContext placeContext) {
		// Placed against another Ditto Block: copy whatever that one currently looks like.
		// This never "chains" into a real block, it only shares the disguise.
		if (target.is(ModContent.DITTO_BLOCK.get())) {
			if (level.getBlockEntity(targetPos) instanceof DittoBlockEntity other) {
				return other.getDisguise();
			}

			return null;
		}

		if (!canCopy(target, level, targetPos)) {
			return null;
		}

		// Face the same way the real block would if the player had placed it here (logs, pumpkins, etc.).
		BlockState placed = null;

		try {
			placed = target.getBlock().getStateForPlacement(placeContext);
		} catch (RuntimeException ignored) {
			// Some blocks expect their own item in the context. Fall back to the target's look.
		}

		if (placed == null || !placed.is(target.getBlock())) {
			placed = target;
		}

		return placed;
	}

	/** Whether a Ditto Block is allowed to copy this block at all. */
	public static boolean canCopy(BlockState target, Level level, BlockPos pos) {
		if (target.isAir() || target.is(ModContent.DITTO_BLOCK.get())) {
			return false;
		}

		// Chests, furnaces, beacons, spawners, shulker boxes... anything that stores data or runs code.
		if (target.hasBlockEntity()) {
			return false;
		}

		// Bedrock, barriers, end portal frames and anything else that can't be broken.
		// A copy of those could never be broken back into a Ditto Block.
		if (target.getDestroySpeed(level, pos) < 0.0F) {
			return false;
		}

		// Liquids, air-like blocks and blocks drawn some other way.
		if (target.getRenderShape() != RenderShape.MODEL) {
			return false;
		}

		// Version 1 only copies full cubes: stone, logs, wool, glass, ores, planks, concrete and so on.
		// Stairs, slabs, fences and plants are left out because the Ditto Block is always a full cube.
		if (!target.isCollisionShapeFullBlock(level, pos)) {
			return false;
		}

		return !target.is(ModContent.CANNOT_COPY);
	}
}
