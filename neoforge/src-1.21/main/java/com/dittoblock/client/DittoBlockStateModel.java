package com.dittoblock.client;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;

import com.dittoblock.DittoBlock;

/**
 * Draws a Ditto Block. With no disguise it draws its own clear plastic model ({@code base_model} in the
 * blockstate file). With a disguise it draws the copied block's model in its place, baked into
 * the chunk like any normal block, so large builds made of Ditto Blocks stay cheap to render.
 * The copied block's colours (grass, leaves) are handed over in {@link DittoBlockClient}.
 */
public class DittoBlockStateModel implements DynamicBlockStateModel {
	private static final Direction[] DIRECTIONS = Direction.values();

	private final BlockStateModel baseModel;

	public DittoBlockStateModel(BlockStateModel baseModel) {
		this.baseModel = baseModel;
	}

	private static BlockStateModel modelFor(BlockState disguise) {
		return Minecraft.getInstance().getBlockRenderer().getBlockModel(disguise);
	}

	@Override
	public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockModelPart> parts) {
		BlockState disguise = DittoBlock.disguiseAt(level, pos);

		if (disguise == null) {
			this.baseModel.collectParts(level, pos, state, random, parts);
			return;
		}

		int hiddenFaces = hiddenFaces(level, pos, disguise);
		List<BlockModelPart> disguiseParts = new ArrayList<>();
		modelFor(disguise).collectParts(level, pos, disguise, random, disguiseParts);

		// Always wrapped: besides hiding faces, the wrapper gives each part the copied block's render layer.
		for (BlockModelPart part : disguiseParts) {
			parts.add(new CopiedPart(part, disguise, hiddenFaces));
		}
	}

	/**
	 * Works out which faces of a copy the real block would hide here, as a bit per direction.
	 *
	 * <p>The game decides which faces to draw by asking the block in the world, and for a copy that's a
	 * Ditto Block, so on its own it would draw every face of a copied glass block even where it touches
	 * more glass. Here each neighbour is asked what it looks like (a Ditto Block answers with its own
	 * disguise), and the copied block's own rule decides whether the face shows.
	 */
	private static int hiddenFaces(BlockAndTintGetter level, BlockPos pos, BlockState disguise) {
		int hidden = 0;

		for (Direction face : DIRECTIONS) {
			BlockPos neighborPos = pos.relative(face);
			BlockState neighbor = level.getBlockState(neighborPos);

			if (neighbor.isAir()) {
				continue;
			}

			BlockState appearance = neighbor.getAppearance(level, neighborPos, face.getOpposite(), disguise, pos);

			if (!Block.shouldRenderFace(disguise, appearance, face)) {
				hidden |= 1 << face.ordinal();
			}
		}

		return hidden;
	}

	static boolean isHidden(int hiddenFaces, Direction face) {
		return face != null && (hiddenFaces & (1 << face.ordinal())) != 0;
	}

	@Override
	public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
		// A copy's look depends on its neighbours, so never let the game reuse it between positions.
		if (DittoBlock.disguiseAt(level, pos) != null) {
			return null;
		}

		return this.baseModel.createGeometryKey(level, pos, state, random);
	}

	@Override
	public TextureAtlasSprite particleIcon(BlockAndTintGetter level, BlockPos pos, BlockState state) {
		BlockState disguise = DittoBlock.disguiseAt(level, pos);

		if (disguise == null) {
			return this.baseModel.particleIcon(level, pos, state);
		}

		return modelFor(disguise).particleIcon(level, pos, disguise);
	}

	@Override
	@Deprecated
	public TextureAtlasSprite particleIcon() {
		return this.baseModel.particleIcon();
	}

	public record Unbaked(BlockStateModel.Unbaked baseModel) implements CustomUnbakedBlockStateModel {
		public static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				BlockStateModel.Unbaked.CODEC.fieldOf("base_model").forGetter(Unbaked::baseModel)
		).apply(instance, Unbaked::new));

		@Override
		public MapCodec<? extends CustomUnbakedBlockStateModel> codec() {
			return CODEC;
		}

		@Override
		public void resolveDependencies(ResolvableModel.Resolver resolver) {
			this.baseModel.resolveDependencies(resolver);
		}

		@Override
		public BlockStateModel bake(ModelBaker baker) {
			DittoBlockClient.LOGGER.info("Ditto Block model ready");
			return new DittoBlockStateModel(this.baseModel.bake(baker));
		}
	}
}
