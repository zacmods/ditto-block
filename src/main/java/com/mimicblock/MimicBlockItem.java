package com.mimicblock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Places a Mimic Block that copies the block it was placed against.
 * Sneak while placing to put down a plain Mimic Block instead.
 */
public class MimicBlockItem extends BlockItem {
	public MimicBlockItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	public InteractionResult place(BlockPlaceContext context) {
		Level level = context.getLevel();
		Player player = context.getPlayer();
		BlockState copy = null;

		boolean wantsPlain = player != null && player.isSecondaryUseActive();

		// If the clicked block is being replaced (tall grass, snow layers...) there is nothing to copy.
		if (!wantsPlain && !context.replacingClickedOnBlock()) {
			BlockPos targetPos = context.getClickedPos().relative(context.getClickedFace().getOpposite());
			copy = MimicRules.resolveCopy(level.getBlockState(targetPos), level, targetPos, context);
		}

		InteractionResult result = super.place(context);

		if (result.consumesAction() && copy != null) {
			BlockPos placedPos = context.getClickedPos();

			if (level.getBlockState(placedPos).is(ModContent.MIMIC_BLOCK)) {
				MimicBlock.applyMimic(level, placedPos, copy);
			}
		}

		return result;
	}
}
