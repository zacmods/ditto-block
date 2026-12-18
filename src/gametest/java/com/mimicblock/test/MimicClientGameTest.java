package com.mimicblock.test;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import com.mimicblock.MimicBlock;
import com.mimicblock.ModContent;

/**
 * Starts the real game and takes a screenshot: a bottom row of real blocks, and on top of each
 * a Mimic Block copying it. The two rows should look the same. Plain, clear Mimic Blocks sit at both ends.
 */
@SuppressWarnings("UnstableApiUsage")
public class MimicClientGameTest implements FabricClientGameTest {
	private static final Block[] SHOWCASE = {
			Blocks.STONE, Blocks.OAK_LOG, Blocks.GLASS, Blocks.GRASS_BLOCK,
			Blocks.OAK_LEAVES, Blocks.GLOWSTONE, Blocks.DIAMOND_ORE, Blocks.BRICKS
	};

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			singleplayer.getConnection().waitForChunksRender();
			singleplayer.getServer().runCommand("time set noon");
			singleplayer.getServer().runCommand("weather clear");

			BlockPos origin = context.computeOnClient(client -> client.player.blockPosition());
			BlockPos rowStart = origin.offset(-SHOWCASE.length + 1, 0, 9);

			singleplayer.getServer().runOnServer(server -> {
				ServerLevel level = singleplayer.getConnection().getServerLevel();

				for (int i = 0; i < SHOWCASE.length; i++) {
					BlockPos real = rowStart.offset(i * 2, 0, 0);
					BlockState realState = SHOWCASE[i].defaultBlockState();
					level.setBlockAndUpdate(real, realState);

					BlockPos copy = real.above();
					level.setBlockAndUpdate(copy, ModContent.MIMIC_BLOCK.defaultBlockState());
					MimicBlock.applyMimic(level, copy, realState);
				}

				// Plain Mimic Blocks, to show what they look like before they copy anything:
				// a 2x2 wall (should look like one clear piece) and one sitting on a real stone block.
				BlockPos wall = rowStart.offset(-4, 0, 0);
				for (int dx = 0; dx < 2; dx++) {
					for (int dy = 0; dy < 2; dy++) {
						level.setBlockAndUpdate(wall.offset(dx, dy, 0), ModContent.MIMIC_BLOCK.defaultBlockState());
					}
				}

				BlockPos onStone = rowStart.offset(SHOWCASE.length * 2, 0, 0);
				level.setBlockAndUpdate(onStone, Blocks.STONE.defaultBlockState());
				level.setBlockAndUpdate(onStone.above(), ModContent.MIMIC_BLOCK.defaultBlockState());
			});

			context.waitTicks(10);
			context.getInput().lookAt(rowStart.offset(SHOWCASE.length, 1, 0));
			context.waitTicks(5);
			singleplayer.getConnection().waitForChunksRender();
			context.takeScreenshot("mimic_blocks_vs_real_blocks");

			// Close-up of the plain blocks: the 2x2 clear wall, with a stone block and a copy behind it.
			BlockPos wall = rowStart.offset(-4, 0, 0);
			singleplayer.getServer().runOnServer(server -> {
				ServerLevel level = singleplayer.getConnection().getServerLevel();
				level.setBlockAndUpdate(wall.offset(0, 0, 2), Blocks.BRICKS.defaultBlockState());
				level.setBlockAndUpdate(wall.offset(1, 1, 2), Blocks.GOLD_BLOCK.defaultBlockState());
			});
			singleplayer.getServer().runCommand("tp @p " + (wall.getX() + 1) + " " + wall.getY() + " " + (wall.getZ() - 3));
			context.waitTicks(10);
			context.getInput().lookAt(wall.offset(1, 1, 0));
			context.waitTicks(5);
			singleplayer.getConnection().waitForChunksRender();
			context.takeScreenshot("plain_mimic_blocks_closeup");

			// Design comparison: a 2x2 wall of each clear design, with bricks and gold behind each one.
			// Facing south, higher x is further left, so the current design goes at the highest x.
			Block[] designs = {
					DesignPreviewBlocks.BLOCKS[3], DesignPreviewBlocks.BLOCKS[2], DesignPreviewBlocks.BLOCKS[1], ModContent.MIMIC_BLOCK
			};
			BlockPos designStart = origin.offset(-7, 0, 20);
			singleplayer.getServer().runOnServer(server -> {
				ServerLevel level = singleplayer.getConnection().getServerLevel();

				for (int i = 0; i < designs.length; i++) {
					BlockPos base = designStart.offset(i * 4, 0, 0);
					for (int dx = 0; dx < 2; dx++) {
						for (int dy = 0; dy < 2; dy++) {
							level.setBlockAndUpdate(base.offset(dx, dy, 0), designs[i].defaultBlockState());
						}
					}
					level.setBlockAndUpdate(base.offset(0, 0, 2), Blocks.BRICKS.defaultBlockState());
					level.setBlockAndUpdate(base.offset(1, 1, 2), Blocks.GOLD_BLOCK.defaultBlockState());
				}
			});
			BlockPos designCenter = designStart.offset(7, 1, 0);
			singleplayer.getServer().runCommand("tp @p " + designCenter.getX() + " " + designStart.getY() + " " + (designStart.getZ() - 7));
			context.waitTicks(10);
			context.getInput().lookAt(designCenter);
			context.waitTicks(5);
			singleplayer.getConnection().waitForChunksRender();
			context.takeScreenshot("design_options");

			// Close-up of the molded acrylic design (the wall at designStart).
			singleplayer.getServer().runCommand("tp @p " + (designStart.getX() + 1) + " " + designStart.getY() + " " + (designStart.getZ() - 3));
			context.waitTicks(10);
			context.getInput().lookAt(designStart.offset(1, 1, 0));
			context.waitTicks(5);
			singleplayer.getConnection().waitForChunksRender();
			context.takeScreenshot("molded_acrylic_closeup");
		}
	}
}
