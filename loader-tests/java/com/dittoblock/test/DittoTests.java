package com.dittoblock.test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import com.dittoblock.DittoBlock;
import com.dittoblock.DittoBlockEntity;
import com.dittoblock.DittoBlockMod;
import com.dittoblock.DittoRules;
import com.dittoblock.ModContent;

/**
 * Server-side checks of the copy rules, placing, light, drops and recipe, shared by the NeoForge and Forge
 * builds. Each test is a test function plus a file in data/dittoblock/test_instance. They are only
 * compiled in when building with -Pgametest, so they never end up in the released jars.
 */
public final class DittoTests {
	private DittoTests() {
	}

	/** Every test, by name. The names match the files in data/dittoblock/test_instance. */
	public static Map<String, Consumer<GameTestHelper>> all() {
		Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
		tests.put("copies_the_block_it_is_placed_against", DittoTests::copiesTheBlockItIsPlacedAgainst);
		tests.put("sneaking_places_a_plain_ditto_block", DittoTests::sneakingPlacesAPlainDittoBlock);
		tests.put("copying_a_copy_shares_the_look", DittoTests::copyingACopySharesTheLook);
		tests.put("refuses_blocks_it_should_not_copy", DittoTests::refusesBlocksItShouldNotCopy);
		tests.put("copies_light_and_see_through", DittoTests::copiesLightAndSeeThrough);
		tests.put("copies_how_light_gets_through", DittoTests::copiesHowLightGetsThrough);
		tests.put("breaking_a_copy_drops_a_ditto_block_not_the_ore", DittoTests::breakingACopyDropsADittoBlockNotTheOre);
		tests.put("recipe_loads", DittoTests::recipeLoads);
		return tests;
	}

	private static void check(GameTestHelper helper, boolean condition, String message) {
		helper.assertTrue(condition, Component.literal(message));
	}

	/** Uses a Ditto Block item on the block at {@code target} and returns where the new Ditto Block went. */
	private static BlockPos placeAgainst(GameTestHelper helper, BlockPos target, boolean sneaking) {
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		player.setShiftKeyDown(sneaking);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModContent.DITTO_ITEM.get(), 4));
		helper.useBlock(target, player);

		for (Direction direction : Direction.values()) {
			BlockPos candidate = target.relative(direction);

			if (helper.getBlockState(candidate).is(ModContent.DITTO_BLOCK.get())) {
				return candidate;
			}
		}

		check(helper, false, "No Ditto Block was placed next to " + target);
		return target;
	}

	private static @Nullable BlockState disguiseAt(GameTestHelper helper, BlockPos relative) {
		if (helper.getLevel().getBlockEntity(helper.absolutePos(relative)) instanceof DittoBlockEntity blockEntity) {
			return blockEntity.getDisguise();
		}

		return null;
	}

	private static void copiesTheBlockItIsPlacedAgainst(GameTestHelper helper) {
		BlockPos stone = new BlockPos(3, 1, 3);
		helper.setBlock(stone, Blocks.STONE);

		BlockPos placed = placeAgainst(helper, stone, false);
		BlockState disguise = disguiseAt(helper, placed);
		check(helper, disguise != null && disguise.is(Blocks.STONE), "Expected a stone copy, got " + disguise);
		helper.succeed();
	}

	private static void sneakingPlacesAPlainDittoBlock(GameTestHelper helper) {
		BlockPos stone = new BlockPos(3, 1, 3);
		helper.setBlock(stone, Blocks.STONE);

		BlockPos placed = placeAgainst(helper, stone, true);
		check(helper, disguiseAt(helper, placed) == null, "Sneak-placed Ditto Block should be plain");
		helper.succeed();
	}

	private static void copyingACopySharesTheLook(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos first = new BlockPos(3, 1, 3);
		helper.setBlock(first, ModContent.DITTO_BLOCK.get());
		DittoBlock.applyDisguise(level, helper.absolutePos(first), Blocks.OAK_PLANKS.defaultBlockState());

		BlockPos second = placeAgainst(helper, first, false);
		BlockState disguise = disguiseAt(helper, second);
		check(helper, disguise != null && disguise.is(Blocks.OAK_PLANKS), "Expected oak planks, got " + disguise);
		helper.succeed();
	}

	private static void refusesBlocksItShouldNotCopy(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Block[] refused = {Blocks.CHEST, Blocks.BEACON, Blocks.SPAWNER, Blocks.BEDROCK, Blocks.OAK_STAIRS, Blocks.REINFORCED_DEEPSLATE, Blocks.TORCH};
		Block[] allowed = {Blocks.STONE, Blocks.GLASS, Blocks.DIAMOND_ORE, Blocks.OAK_LOG, Blocks.GLOWSTONE, Blocks.OAK_LEAVES};

		BlockPos pos = new BlockPos(3, 1, 3);

		for (Block block : refused) {
			helper.setBlock(pos, block);
			check(helper, !DittoRules.canCopy(helper.getBlockState(pos), level, helper.absolutePos(pos)), "Should refuse to copy " + block);
		}

		for (Block block : allowed) {
			helper.setBlock(pos, block);
			check(helper, DittoRules.canCopy(helper.getBlockState(pos), level, helper.absolutePos(pos)), "Should be able to copy " + block);
		}

		helper.succeed();
	}

	private static void copiesLightAndSeeThrough(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos glow = new BlockPos(2, 1, 2);
		BlockPos glass = new BlockPos(4, 1, 4);
		helper.setBlock(glow, ModContent.DITTO_BLOCK.get());
		helper.setBlock(glass, ModContent.DITTO_BLOCK.get());

		DittoBlock.applyDisguise(level, helper.absolutePos(glow), Blocks.GLOWSTONE.defaultBlockState());
		DittoBlock.applyDisguise(level, helper.absolutePos(glass), Blocks.GLASS.defaultBlockState());

		check(helper, helper.getBlockState(glow).getValue(DittoBlock.LIGHT) == 15, "glowstone copy should give light 15");
		check(helper, !helper.getBlockState(glass).getValue(DittoBlock.OPAQUE), "glass copy should not be opaque");
		check(helper, helper.getBlockState(glow).getValue(DittoBlock.OPAQUE), "glowstone copy should be opaque");
		check(helper, !helper.getBlockState(glow).getValue(DittoBlock.PLAIN), "glowstone copy should not be plain");

		BlockPos plain = new BlockPos(6, 1, 6);
		helper.setBlock(plain, ModContent.DITTO_BLOCK.get());
		check(helper, !helper.getBlockState(plain).getValue(DittoBlock.OPAQUE), "plain block should not be opaque");
		check(helper, helper.getBlockState(plain).getValue(DittoBlock.PLAIN), "plain block should be plain");
		helper.succeed();
	}

	/** Copies let light through (and shade with smooth lighting) exactly like the real block does. */
	private static void copiesHowLightGetsThrough(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Block[] blocks = {Blocks.GLASS, Blocks.TINTED_GLASS, Blocks.OAK_LEAVES, Blocks.ICE, Blocks.STONE, Blocks.GLOWSTONE};

		for (int i = 0; i < blocks.length; i++) {
			BlockPos realPos = new BlockPos(1 + i, 1, 2);
			BlockPos copyPos = new BlockPos(1 + i, 1, 5);
			helper.setBlock(realPos, blocks[i]);
			helper.setBlock(copyPos, ModContent.DITTO_BLOCK.get());
			DittoBlock.applyDisguise(level, helper.absolutePos(copyPos), helper.getBlockState(realPos));

			BlockState real = helper.getBlockState(realPos);
			BlockState copy = helper.getBlockState(copyPos);
			String name = blocks[i].getName().getString();

			check(helper, copy.getLightDampening() == real.getLightDampening(), name + ": light dampening differs");
			check(helper, copy.propagatesSkylightDown() == real.propagatesSkylightDown(), name + ": skylight differs");
			check(helper, copy.getShadeBrightness(level, helper.absolutePos(copyPos)) == real.getShadeBrightness(level, helper.absolutePos(realPos)),
					name + ": smooth lighting shade differs");
		}

		// Plain Ditto Blocks are clear plastic and treat light like glass.
		BlockPos plain = new BlockPos(1, 1, 7);
		helper.setBlock(plain, ModContent.DITTO_BLOCK.get());
		BlockState plainState = helper.getBlockState(plain);
		check(helper, plainState.getLightDampening() == 0, "plain block should not dim light");
		check(helper, plainState.getShadeBrightness(level, helper.absolutePos(plain)) == 1.0F, "plain block should shade like glass");
		helper.succeed();
	}

	private static void breakingACopyDropsADittoBlockNotTheOre(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos pos = new BlockPos(3, 1, 3);
		helper.setBlock(pos, ModContent.DITTO_BLOCK.get());
		DittoBlock.applyDisguise(level, helper.absolutePos(pos), Blocks.DIAMOND_ORE.defaultBlockState());

		level.destroyBlock(helper.absolutePos(pos), true);

		helper.assertItemEntityPresent(ModContent.DITTO_ITEM.get(), pos, 2.0);
		helper.assertItemEntityNotPresent(Items.DIAMOND, pos, 2.0);
		helper.assertItemEntityNotPresent(Items.DIAMOND_ORE, pos, 2.0);
		helper.succeed();
	}

	private static void recipeLoads(GameTestHelper helper) {
		boolean present = helper.getLevel().getServer().getRecipeManager()
				.byKey(ResourceKey.create(Registries.RECIPE, DittoBlockMod.id("ditto_block")))
				.isPresent();
		check(helper, present, "The dittoblock:ditto_block crafting recipe didn't load");
		helper.succeed();
	}
}
