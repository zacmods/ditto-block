package com.dittoblock.client;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.renderer.v1.Renderer;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.mesh.MutableQuadView;

/** Render layer handling, which is written differently in 1.21.5 and in 1.21.6 to 1.21.11. */
final class RenderLayers {
	private RenderLayers() {
	}

	static void makeTranslucent(Block block) {
		BlockRenderLayerMap.INSTANCE.putBlock(block, RenderType.translucent());
	}

	/** Gives a quad of a copied block the copied block's render layer, unless its model already chose one. */
	static void useLayerOf(MutableQuadView quad, BlockState disguise) {
		if (quad.material().blendMode() == BlendMode.DEFAULT) {
			BlendMode blendMode = BlendMode.fromRenderLayer(ItemBlockRenderTypes.getChunkRenderType(disguise));
			quad.material(Renderer.get().materialFinder().copyFrom(quad.material()).blendMode(blendMode).find());
		}
	}
}
