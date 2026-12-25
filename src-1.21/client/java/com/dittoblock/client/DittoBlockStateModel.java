package com.dittoblock.client;

import java.util.List;
import java.util.function.Predicate;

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

import net.fabricmc.fabric.api.block.v1.FabricBlockState;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;

import com.dittoblock.DittoBlock;

/**
 * Draws a Ditto Block. With no disguise it draws its own clear plastic model ({@code base_model} in the
 * blockstate file). With a disguise it draws the copied block's model in its place, baked into
 * the chunk like any normal block, so large builds made of Ditto Blocks stay cheap to render.
 */
public class DittoBlockStateModel implements BlockStateModel {
	private static final Direction[] DIRECTIONS = Direction.values();

	private final BlockStateModel baseModel;

	public DittoBlockStateModel(BlockStateModel baseModel) {
		this.baseModel = baseModel;
	}

	private static BlockStateModel modelFor(BlockState disguise) {
		return Minecraft.getInstance().getBlockRenderer().getBlockModel(disguise);
	}

	@Override
	public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, Predicate<Direction> cullTest) {
		BlockState disguise = DittoBlock.disguiseAt(level, pos);

		if (disguise == null) {
			this.baseModel.emitQuads(emitter, level, pos, state, random, cullTest);
			return;
		}

		int hiddenFaces = hiddenFaces(level, pos, disguise);
		Predicate<Direction> cull = hiddenFaces == 0
				? cullTest
				: face -> isHidden(hiddenFaces, face) || cullTest.test(face);

		emitter.pushTransform(quad -> {
			if (isHidden(hiddenFaces, quad.cullFace())) {
				return false;
			}

			// The game tints quads using the Ditto Block's colours, which it doesn't have, so grass,
			// leaves and the like would come out grey. Apply the copied block's tint here instead.
			int tintIndex = quad.tintIndex();

			if (tintIndex != -1) {
				int tint = Minecraft.getInstance().getBlockColors().getColor(disguise, level, pos, tintIndex);

				if (tint != -1) {
					for (int vertex = 0; vertex < 4; vertex++) {
						quad.color(vertex, multiply(quad.color(vertex), tint));
					}
				}

				quad.tintIndex(-1);
			}

			// In 1.21 the game picks the render layer (solid, cut-out, translucent) per block, and the block
			// here is a Ditto Block. Use the copied block's layer so glass and ice stay see-through.
			RenderLayers.useLayerOf(quad, disguise);
			return true;
		});

		modelFor(disguise).emitQuads(emitter, level, pos, disguise, random, cull);
		emitter.popTransform();
	}

	/** Multiplies an ARGB vertex colour by an RGB tint, keeping the vertex's alpha. */
	private static int multiply(int color, int tint) {
		int a = color >>> 24;
		int r = ((color >> 16) & 0xFF) * ((tint >> 16) & 0xFF) / 255;
		int g = ((color >> 8) & 0xFF) * ((tint >> 8) & 0xFF) / 255;
		int b = (color & 0xFF) * (tint & 0xFF) / 255;
		return (a << 24) | (r << 16) | (g << 8) | b;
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

			BlockState appearance = ((FabricBlockState) neighbor).getAppearance(level, neighborPos, face.getOpposite(), disguise, pos);

			if (!Block.shouldRenderFace(disguise, appearance, face)) {
				hidden |= 1 << face.ordinal();
			}
		}

		return hidden;
	}

	private static boolean isHidden(int hiddenFaces, Direction face) {
		return face != null && (hiddenFaces & (1 << face.ordinal())) != 0;
	}

	@Override
	public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
		// Copies bake their tint and their neighbours' looks into the geometry, and both change from
		// place to place, so don't let the game reuse a copy's geometry between positions.
		if (DittoBlock.disguiseAt(level, pos) != null) {
			return null;
		}

		return this.baseModel.createGeometryKey(level, pos, state, random);
	}

	@Override
	public TextureAtlasSprite particleSprite(BlockAndTintGetter level, BlockPos pos, BlockState state) {
		BlockState disguise = DittoBlock.disguiseAt(level, pos);

		if (disguise == null) {
			return this.baseModel.particleSprite(level, pos, state);
		}

		return modelFor(disguise).particleSprite(level, pos, disguise);
	}

	@Override
	public void collectParts(RandomSource random, List<BlockModelPart> parts) {
		// Used where there's no level to look at (falling block, moving piston...). Show the plain clear block.
		this.baseModel.collectParts(random, parts);
	}

	@Override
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
			return new DittoBlockStateModel(this.baseModel.bake(baker));
		}
	}
}
