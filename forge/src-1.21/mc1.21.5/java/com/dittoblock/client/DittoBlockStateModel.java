package com.dittoblock.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.client.ChunkRenderTypeSet;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;

import com.dittoblock.DittoBlock;
import com.dittoblock.DittoBlockEntity;

/**
 * Draws a Ditto Block. With no disguise it draws its own clear plastic model (the one the blockstate file
 * names, which {@link DittoBlockClient} wraps in this). With a disguise it draws the copied block's model in
 * its place, baked into the chunk like any normal block, in the copied block's render layers (in 1.21 the
 * game picks layers per block, and the block here is a Ditto Block).
 */
public class DittoBlockStateModel implements BlockStateModel {
	private static final Direction[] DIRECTIONS = Direction.values();

	/** Which faces of a copy to leave out, worked out where the level can be seen. See {@link #hiddenFaces}. */
	private static final ModelProperty<Integer> HIDDEN_FACES = new ModelProperty<>();

	private final BlockStateModel baseModel;

	public DittoBlockStateModel(BlockStateModel baseModel) {
		this.baseModel = baseModel;
	}

	private static BlockStateModel modelFor(BlockState disguise) {
		return Minecraft.getInstance().getBlockRenderer().getBlockModel(disguise);
	}

	/**
	 * Called on the chunk builder with the block entity's model data (the disguise) before the parts are
	 * collected. This is the only place the model can look at the level, so the faces to hide are worked
	 * out here and passed along.
	 */
	@Override
	public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
		BlockState disguise = modelData.get(DittoBlockEntity.DISGUISE);

		if (disguise == null) {
			disguise = DittoBlock.disguiseAt(level, pos);
		}

		if (disguise == null) {
			return modelData;
		}

		return modelData.derive()
				.with(DittoBlockEntity.DISGUISE, disguise)
				.with(HIDDEN_FACES, hiddenFaces(level, pos, disguise))
				.build();
	}

	@Override
	public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data) {
		BlockState disguise = data.get(DittoBlockEntity.DISGUISE);

		if (disguise == null) {
			// The plain block is clear, partly see-through plastic.
			return ChunkRenderTypeSet.of(RenderType.translucent());
		}

		return modelFor(disguise).getRenderTypes(disguise, random, ModelData.EMPTY);
	}

	@Override
	public void collectParts(RandomSource random, List<BlockModelPart> parts, ModelData data, RenderType renderType) {
		BlockState disguise = data.get(DittoBlockEntity.DISGUISE);

		if (disguise == null) {
			this.baseModel.collectParts(random, parts);
			return;
		}

		Integer hidden = data.get(HIDDEN_FACES);
		int hiddenFaces = hidden == null ? 0 : hidden;
		List<BlockModelPart> disguiseParts = new ArrayList<>();
		modelFor(disguise).collectParts(random, disguiseParts, ModelData.EMPTY, renderType);

		for (BlockModelPart part : disguiseParts) {
			parts.add(hiddenFaces == 0 ? part : new HiddenFacesPart(part, hiddenFaces));
		}
	}

	/**
	 * Works out which faces of a copy the real block would hide here, as a bit per direction.
	 *
	 * <p>The game decides which faces to draw by asking the block in the world, and for a copy that's a
	 * Ditto Block, so on its own it would draw every face of a copied glass block even where it touches
	 * more glass. Here each neighbour's look (a copy's disguise) is checked against the copied block's own rule.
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

	private static boolean isHidden(int hiddenFaces, Direction face) {
		return face != null && (hiddenFaces & (1 << face.ordinal())) != 0;
	}

	@Override
	public TextureAtlasSprite particleIcon(ModelData data) {
		BlockState disguise = data.get(DittoBlockEntity.DISGUISE);
		return disguise == null ? this.baseModel.particleIcon() : modelFor(disguise).particleIcon(ModelData.EMPTY);
	}

	/** Used where there's no level to look at (falling block, moving piston...). Shows the plain clear block. */
	@Override
	public void collectParts(RandomSource random, List<BlockModelPart> parts) {
		this.baseModel.collectParts(random, parts);
	}

	@Override
	public TextureAtlasSprite particleIcon() {
		return this.baseModel.particleIcon();
	}

	/** One part of a copied block's model, minus the faces the real block wouldn't draw here. */
	private record HiddenFacesPart(BlockModelPart part, int hiddenFaces) implements BlockModelPart {
		@Override
		public List<BakedQuad> getQuads(Direction direction) {
			return isHidden(this.hiddenFaces, direction) ? List.of() : this.part.getQuads(direction);
		}

		@Override
		public boolean useAmbientOcclusion() {
			return this.part.useAmbientOcclusion();
		}

		@Override
		public TextureAtlasSprite particleIcon() {
			return this.part.particleIcon();
		}
	}
}
