package com.dittoblock.test;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.dittoblock.DittoBlock;
import com.dittoblock.DittoBlockEntity;
import com.dittoblock.DittoRules;
import com.dittoblock.ModContent;

/** Server-side checks of the copy rules, placing, light and drops. */
public class DittoGameTest {
	/** Uses a Ditto Block item on the block at {@code target} and returns where the new Ditto Block went. */
	private static BlockPos placeAgainst(GameTestHelper helper, BlockPos target, boolean sneaking) {
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		player.setShiftKeyDown(sneaking);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModContent.DITTO_ITEM, 4));
		helper.useBlock(target, player);

		for (Direction direction : Direction.values()) {
			BlockPos candidate = target.relative(direction);

			if (helper.getBlockState(candidate).is(ModContent.DITTO_BLOCK)) {
				return candidate;
			}
		}

		helper.assertTrue(false, Component.literal("No Ditto Block was placed next to " + target));
		return target;
	}

	private static @Nullable BlockState mimicAt(GameTestHelper helper, BlockPos relative) {
		if (helper.getBlockEntity(relative, DittoBlockEntity.class) instanceof DittoBlockEntity ditto) {
			return ditto.getMimic();
		}

		return null;
	}

	@GameTest
	public void copiesTheBlockItIsPlacedAgainst(GameTestHelper helper) {
		BlockPos stone = new BlockPos(3, 1, 3);
		helper.setBlock(stone, Blocks.STONE);

		BlockPos ditto = placeAgainst(helper, stone, false);
		BlockState mimic = mimicAt(helper, ditto);
		helper.assertTrue(mimic != null && mimic.is(Blocks.STONE), Component.literal("Expected a stone copy, got " + mimic));
		helper.succeed();
	}

	@GameTest
	public void sneakingPlacesAPlainDittoBlock(GameTestHelper helper) {
		BlockPos stone = new BlockPos(3, 1, 3);
		helper.setBlock(stone, Blocks.STONE);

		BlockPos ditto = placeAgainst(helper, stone, true);
		helper.assertTrue(mimicAt(helper, ditto) == null, Component.literal("Sneak-placed Ditto Block should be plain"));
		helper.succeed();
	}

	@GameTest
	public void copyingACopySharesTheLook(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos first = new BlockPos(3, 1, 3);
		helper.setBlock(first, ModContent.DITTO_BLOCK);
		DittoBlock.applyMimic(level, helper.absolutePos(first), Blocks.OAK_PLANKS.defaultBlockState());

		BlockPos second = placeAgainst(helper, first, false);
		BlockState mimic = mimicAt(helper, second);
		helper.assertTrue(mimic != null && mimic.is(Blocks.OAK_PLANKS), Component.literal("Expected oak planks, got " + mimic));
		helper.succeed();
	}

	@GameTest
	public void refusesBlocksItShouldNotCopy(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Block[] refused = {Blocks.CHEST, Blocks.BEACON, Blocks.SPAWNER, Blocks.BEDROCK, Blocks.OAK_STAIRS, Blocks.REINFORCED_DEEPSLATE, Blocks.TORCH};
		Block[] allowed = {Blocks.STONE, Blocks.GLASS, Blocks.DIAMOND_ORE, Blocks.OAK_LOG, Blocks.GLOWSTONE, Blocks.OAK_LEAVES};

		BlockPos pos = new BlockPos(3, 1, 3);

		for (Block block : refused) {
			helper.setBlock(pos, block);
			helper.assertTrue(!DittoRules.canCopy(helper.getBlockState(pos), level, helper.absolutePos(pos)),
					Component.literal("Should refuse to copy " + block));
		}

		for (Block block : allowed) {
			helper.setBlock(pos, block);
			helper.assertTrue(DittoRules.canCopy(helper.getBlockState(pos), level, helper.absolutePos(pos)),
					Component.literal("Should be able to copy " + block));
		}

		helper.succeed();
	}

	@GameTest
	public void copiesLightAndSeeThrough(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos glow = new BlockPos(2, 1, 2);
		BlockPos glass = new BlockPos(4, 1, 4);
		helper.setBlock(glow, ModContent.DITTO_BLOCK);
		helper.setBlock(glass, ModContent.DITTO_BLOCK);

		DittoBlock.applyMimic(level, helper.absolutePos(glow), Blocks.GLOWSTONE.defaultBlockState());
		DittoBlock.applyMimic(level, helper.absolutePos(glass), Blocks.GLASS.defaultBlockState());

		helper.assertValueEqual(helper.getBlockState(glow).getValue(DittoBlock.LIGHT), 15, Component.literal("glowstone copy light"));
		helper.assertValueEqual(helper.getBlockState(glass).getValue(DittoBlock.OPAQUE), false, Component.literal("glass copy opaque"));
		helper.assertValueEqual(helper.getBlockState(glow).getValue(DittoBlock.OPAQUE), true, Component.literal("glowstone copy opaque"));
		helper.succeed();
	}

	@GameTest
	public void breakingACopyDropsADittoBlockNotTheOre(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos pos = new BlockPos(3, 1, 3);
		helper.setBlock(pos, ModContent.DITTO_BLOCK);
		DittoBlock.applyMimic(level, helper.absolutePos(pos), Blocks.DIAMOND_ORE.defaultBlockState());

		level.destroyBlock(helper.absolutePos(pos), true);

		helper.assertItemEntityPresent(ModContent.DITTO_ITEM, pos, 2.0);
		helper.assertItemEntityNotPresent(Items.DIAMOND, pos, 2.0);
		helper.assertItemEntityNotPresent(Items.DIAMOND_ORE, pos, 2.0);
		helper.succeed();
	}
}
