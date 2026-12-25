package com.dittoblock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Places a Ditto Block that copies the block it was placed against.
 * Sneak while placing to put down a plain Ditto Block instead.
 */
public class DittoBlockItem extends BlockItem {
	public DittoBlockItem(Block block, Properties properties) {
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
			copy = DittoRules.resolveCopy(level.getBlockState(targetPos), level, targetPos, context);
		}

		InteractionResult result = super.place(context);

		if (result.consumesAction() && copy != null) {
			BlockPos placedPos = context.getClickedPos();

			if (level.getBlockState(placedPos).is(ModContent.DITTO_BLOCK.get())) {
				DittoBlock.applyDisguise(level, placedPos, copy);
			}
		}

		return result;
	}
}
