package com.dittoblock.client;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;


import com.dittoblock.DittoBlock;

/**
 * Draws a Ditto Block. With no disguise it draws its own clear plastic model (the one the blockstate file
 * names, which {@link DittoBlockClient} wraps in this). With a disguise it draws the copied block's model in
 * its place, baked into the chunk like any normal block, so large builds made of Ditto Blocks stay cheap
 * to render. The copied block's colours (grass, leaves) are handed over in {@link DittoBlockClient}.
 */
public class DittoBlockStateModel implements BlockStateModel {
	private static final Direction[] DIRECTIONS = Direction.values();

	private final BlockStateModel baseModel;

	public DittoBlockStateModel(BlockStateModel baseModel) {
		this.baseModel = baseModel;
	}

	private static BlockStateModel modelFor(BlockState disguise) {
		return Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(disguise);
	}

	@Override
	public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts) {
		BlockState disguise = DittoBlock.disguiseAt(level, pos);

		if (disguise == null) {
			this.baseModel.collectParts(level, pos, state, random, parts);
			return;
		}

		int hiddenFaces = hiddenFaces(level, pos, disguise);

		if (hiddenFaces == 0) {
			modelFor(disguise).collectParts(level, pos, disguise, random, parts);
			return;
		}

		List<BlockStateModelPart> disguiseParts = new ArrayList<>();
		modelFor(disguise).collectParts(level, pos, disguise, random, disguiseParts);

		for (BlockStateModelPart part : disguiseParts) {
			parts.add(new HiddenFacesPart(part, hiddenFaces));
		}
	}

	/**
	 * Works out which faces of a copy the real block would hide here, as a bit per direction.
	 *
	 * <p>The game decides which faces to draw by asking the block in the world, and for a copy that's a
	 * Ditto Block, so on its own it would draw every face of a copied glass block even where it touches
	 * more glass. Real glass hides those inner faces, which is why a row of it looks like one clear pane
	 * instead of a stack of framed cubes. Here each neighbour is asked what it looks like (a Ditto Block
	 * answers with its own disguise), and the copied block's own rule decides whether the face shows.
	 */
	private static int hiddenFaces(BlockAndTintGetter level, BlockPos pos, BlockState disguise) {
		int hidden = 0;

		for (Direction face : DIRECTIONS) {
			BlockPos neighborPos = pos.relative(face);
			BlockState neighbor = level.getBlockState(neighborPos);

			if (neighbor.isAir()) {
				continue;
			}

			BlockState appearance = appearanceOf(level, neighborPos, neighbor, face.getOpposite(), disguise, pos);

			if (!Block.shouldRenderFace(disguise, appearance, face)) {
				hidden |= 1 << face.ordinal();
			}
		}

		return hidden;
	}

	/** What the neighbour looks like from here: a copy's disguise, or whatever a facade from another mod reports. */
	private static BlockState appearanceOf(BlockAndTintGetter level, BlockPos neighborPos, BlockState neighbor, Direction side, BlockState disguise, BlockPos pos) {
		if (neighbor.getBlock() instanceof DittoBlock) {
			BlockState neighborDisguise = DittoBlock.disguiseAt(level, neighborPos);
			return neighborDisguise != null ? neighborDisguise : neighbor;
		}

		return neighbor.getAppearance(level, neighborPos, side, disguise, pos);
	}

	private static boolean isHidden(int hiddenFaces, @Nullable Direction face) {
		return face != null && (hiddenFaces & (1 << face.ordinal())) != 0;
	}

	@Override
	public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
		BlockState disguise = DittoBlock.disguiseAt(level, pos);

		if (disguise == null) {
			return this.baseModel.particleMaterial(level, pos, state);
		}

		return modelFor(disguise).particleMaterial(level, pos, disguise);
	}

	/** Used where there's no level to look at (falling block, moving piston...). Shows the plain clear block. */
	@Override
	@Deprecated
	public void collectParts(RandomSource random, List<BlockStateModelPart> parts) {
		this.baseModel.collectParts(random, parts);
	}

	@Override
	@Deprecated
	public Material.Baked particleMaterial() {
		return this.baseModel.particleMaterial();
	}

	@Override
	@Deprecated
	@BakedQuad.MaterialFlags
	public int materialFlags() {
		// A Ditto Block can copy any block, including see-through and animated ones.
		return BakedQuad.FLAG_ANIMATED | BakedQuad.FLAG_TRANSLUCENT;
	}

	/** One part of a copied block's model, minus the faces the real block wouldn't draw here. */
	private record HiddenFacesPart(BlockStateModelPart part, int hiddenFaces) implements BlockStateModelPart {
		@Override
		public List<BakedQuad> getQuads(@Nullable Direction direction) {
			return isHidden(this.hiddenFaces, direction) ? List.of() : this.part.getQuads(direction);
		}

		@Override
		@Deprecated
		public boolean useAmbientOcclusion() {
			return this.part.useAmbientOcclusion();
		}

		@Override
		public Material.Baked particleMaterial() {
			return this.part.particleMaterial();
		}

		@Override
		@BakedQuad.MaterialFlags
		public int materialFlags() {
			return this.part.materialFlags();
		}
	}
}
