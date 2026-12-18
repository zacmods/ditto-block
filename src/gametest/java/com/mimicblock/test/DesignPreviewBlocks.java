package com.mimicblock.test;

import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import net.fabricmc.api.ModInitializer;

/**
 * Test-only blocks with alternate clear plastic textures, so the client test can screenshot
 * them next to the real Mimic Block. They never ship in the mod jar.
 */
public class DesignPreviewBlocks implements ModInitializer {
	public static final String[] NAMES = {"frosted", "acrylic", "molded", "molded_acrylic"};
	public static final Block[] BLOCKS = new Block[NAMES.length];

	@Override
	public void onInitialize() {
		for (int i = 0; i < NAMES.length; i++) {
			ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mimicpreview", NAMES[i]));
			BLOCKS[i] = Registry.register(BuiltInRegistries.BLOCK, key,
					new ClearBlock(BlockBehaviour.Properties.of().noOcclusion().setId(key)));
		}
	}

	/** Like glass: touching blocks of the same kind hide the faces between them. */
	static class ClearBlock extends Block {
		ClearBlock(Properties properties) {
			super(properties);
		}

		@Override
		protected boolean skipRendering(BlockState state, BlockState adjacentState, Direction direction) {
			return adjacentState.is(this) || super.skipRendering(state, adjacentState, direction);
		}
	}
}
