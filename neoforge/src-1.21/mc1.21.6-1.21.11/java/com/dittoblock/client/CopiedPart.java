package com.dittoblock.client;

import java.util.List;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.TriState;
import net.minecraft.world.level.block.state.BlockState;

/**
 * One part of a copied block's model: drawn in the copied block's render layer (in 1.21 the game picks the
 * layer per block, and the block here is a Ditto Block), minus the faces the real block wouldn't draw here.
 */
record CopiedPart(BlockModelPart part, BlockState disguise, int hiddenFaces) implements BlockModelPart {
	@Override
	public List<BakedQuad> getQuads(Direction direction) {
		return DittoBlockStateModel.isHidden(this.hiddenFaces, direction) ? List.of() : this.part.getQuads(direction);
	}

	@Override
	public boolean useAmbientOcclusion() {
		return this.part.useAmbientOcclusion();
	}

	@Override
	public TriState ambientOcclusion() {
		return this.part.ambientOcclusion();
	}

	@Override
	public TextureAtlasSprite particleIcon() {
		return this.part.particleIcon();
	}

	@Override
	public ChunkSectionLayer getRenderType(BlockState state) {
		return this.part.getRenderType(this.disguise);
	}
}
