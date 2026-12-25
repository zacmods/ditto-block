package com.dittoblock.client;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.renderer.v1.mesh.MutableQuadView;

/** Render layer handling, which is written differently in 1.21.5 and in 1.21.6 to 1.21.11. */
final class RenderLayers {
	private RenderLayers() {
	}

	static void makeTranslucent(Block block) {
		BlockRenderLayerMap.putBlock(block, ChunkSectionLayer.TRANSLUCENT);
	}

	/** Gives a quad of a copied block the copied block's render layer, unless its model already chose one. */
	static void useLayerOf(MutableQuadView quad, BlockState disguise) {
		if (quad.renderLayer() == null) {
			quad.renderLayer(ItemBlockRenderTypes.getChunkRenderType(disguise));
		}
	}
}
