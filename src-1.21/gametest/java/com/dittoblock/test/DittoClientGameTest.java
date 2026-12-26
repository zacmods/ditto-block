package com.dittoblock.test;

import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import com.dittoblock.DittoBlock;
import com.dittoblock.ModContent;

/**
 * Starts the real game and takes screenshots. The first: a bottom row of real blocks, and on top of each
 * a Ditto Block copying it. The two rows should look the same. Plain, clear Ditto Blocks sit at both ends.
 * Then a close-up of plain Ditto Blocks, and a row of real glass next to a row of copied glass.
 */
@SuppressWarnings("UnstableApiUsage")
public class DittoClientGameTest implements FabricClientGameTest {
	private static final Block[] SHOWCASE = {
			Blocks.STONE, Blocks.OAK_LOG, Blocks.GLASS, Blocks.GRASS_BLOCK,
			Blocks.OAK_LEAVES, Blocks.GLOWSTONE, Blocks.DIAMOND_ORE, Blocks.BRICKS
	};

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			singleplayer.getClientWorld().waitForChunksRender();
			singleplayer.getServer().runCommand("time set noon");
			singleplayer.getServer().runCommand("weather clear");

			BlockPos origin = context.computeOnClient(client -> client.player.blockPosition());
			BlockPos rowStart = origin.offset(-SHOWCASE.length + 1, 0, 9);

			singleplayer.getServer().runOnServer(server -> {
				ServerLevel level = server.overworld();

				for (int i = 0; i < SHOWCASE.length; i++) {
					BlockPos real = rowStart.offset(i * 2, 0, 0);
					BlockState realState = SHOWCASE[i].defaultBlockState();
					level.setBlockAndUpdate(real, realState);

					BlockPos copy = real.above();
					level.setBlockAndUpdate(copy, ModContent.DITTO_BLOCK.defaultBlockState());
					DittoBlock.applyDisguise(level, copy, realState);
				}

				// Plain Ditto Blocks, to show what they look like before they copy anything:
				// a 2x2 wall (should look like one clear piece) and one sitting on a real stone block.
				BlockPos wall = rowStart.offset(-4, 0, 0);
				for (int dx = 0; dx < 2; dx++) {
					for (int dy = 0; dy < 2; dy++) {
						level.setBlockAndUpdate(wall.offset(dx, dy, 0), ModContent.DITTO_BLOCK.defaultBlockState());
					}
				}

				BlockPos onStone = rowStart.offset(SHOWCASE.length * 2, 0, 0);
				level.setBlockAndUpdate(onStone, Blocks.STONE.defaultBlockState());
				level.setBlockAndUpdate(onStone.above(), ModContent.DITTO_BLOCK.defaultBlockState());
			});

			context.waitTicks(10);
			lookAt(context, rowStart.offset(SHOWCASE.length, 1, 0));
			context.waitTicks(5);
			singleplayer.getClientWorld().waitForChunksRender();
			context.takeScreenshot("ditto_blocks_vs_real_blocks");

			// Close-up of the plain blocks: the 2x2 clear wall, with a stone block and a copy behind it.
			BlockPos wall = rowStart.offset(-4, 0, 0);
			singleplayer.getServer().runOnServer(server -> {
				ServerLevel level = server.overworld();
				level.setBlockAndUpdate(wall.offset(0, 0, 2), Blocks.BRICKS.defaultBlockState());
				level.setBlockAndUpdate(wall.offset(1, 1, 2), Blocks.GOLD_BLOCK.defaultBlockState());
			});
			singleplayer.getServer().runCommand("tp @p " + (wall.getX() + 1) + " " + wall.getY() + " " + (wall.getZ() - 3));
			context.waitTicks(10);
			lookAt(context, wall.offset(1, 1, 0));
			context.waitTicks(5);
			singleplayer.getClientWorld().waitForChunksRender();
			context.takeScreenshot("plain_ditto_blocks_closeup");

			// Looking along a row of real glass (left) and a row of copied glass (right), two blocks high.
			// The two should look the same: no lines between the blocks inside each row, and no dark
			// smooth-lighting shadows on the ground beside the copies.
			BlockPos rows = origin.offset(12, 0, 3);
			singleplayer.getServer().runOnServer(server -> {
				ServerLevel level = server.overworld();

				for (int dz = 0; dz < 6; dz++) {
					for (int dy = 0; dy < 2; dy++) {
						level.setBlockAndUpdate(rows.offset(0, dy, dz), Blocks.GLASS.defaultBlockState());

						BlockPos copy = rows.offset(2, dy, dz);
						level.setBlockAndUpdate(copy, ModContent.DITTO_BLOCK.defaultBlockState());
						DittoBlock.applyDisguise(level, copy, Blocks.GLASS.defaultBlockState());
					}
				}

				// Something solid at the far end of each row, to look at through the glass.
				level.setBlockAndUpdate(rows.offset(0, 0, 6), Blocks.GOLD_BLOCK.defaultBlockState());
				level.setBlockAndUpdate(rows.offset(2, 0, 6), Blocks.GOLD_BLOCK.defaultBlockState());
			});
			singleplayer.getServer().runCommand("tp @p " + (rows.getX() + 1) + " " + (rows.getY() + 2) + " " + (rows.getZ() - 3));
			context.waitTicks(10);
			lookAt(context, rows.offset(1, 0, 4));
			context.waitTicks(5);
			singleplayer.getClientWorld().waitForChunksRender();
			context.takeScreenshot("glass_rows_real_vs_ditto");
		}
	}

	/** Turns the player to look at the middle of a block. (1.21's test tools have no lookAt.) */
	private static void lookAt(ClientGameTestContext context, BlockPos target) {
		context.runOnClient(client -> client.player.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(target)));
	}
}
