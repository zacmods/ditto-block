package com.mimicblock.client;

import java.util.List;
import java.util.function.Predicate;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jspecify.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

import net.fabricmc.fabric.api.blockgetter.v2.FabricBlockGetter;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;

/**
 * Draws a Mimic Block. With no disguise it draws its own clear plastic model ({@code base_model} in the
 * blockstate file). With a disguise it draws the copied block's model in its place, baked into
 * the chunk like any normal block, so large builds made of Mimic Blocks stay cheap to render.
 */
public class MimicBlockStateModel implements BlockStateModel {
	private final BlockStateModel baseModel;

	public MimicBlockStateModel(BlockStateModel baseModel) {
		this.baseModel = baseModel;
	}

	private static @Nullable BlockState mimicAt(BlockAndTintGetter level, BlockPos pos) {
		// Use the block entity's immutable render data; touching the block entity directly
		// from here isn't thread safe.
		return ((FabricBlockGetter) level).getBlockEntityRenderData(pos) instanceof BlockState mimic ? mimic : null;
	}

	private static BlockStateModel modelFor(BlockState mimic) {
		return Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(mimic);
	}

	@Override
	public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, Predicate<@Nullable Direction> cullTest) {
		BlockState mimic = mimicAt(level, pos);

		if (mimic == null) {
			this.baseModel.emitQuads(emitter, level, pos, state, random, cullTest);
			return;
		}

		// The game tints quads using the Mimic Block's colours, which it doesn't have, so grass,
		// leaves and the like would come out grey. Apply the copied block's tint here instead.
		emitter.pushTransform(quad -> {
			int tintIndex = quad.tintIndex();

			if (tintIndex != -1) {
				BlockTintSource tintSource = Minecraft.getInstance().getBlockColors().getTintSource(mimic, tintIndex);

				if (tintSource != null) {
					quad.multiplyColor(tintSource.colorInWorld(mimic, level, pos));
				}

				quad.tintIndex(-1);
			}

			return true;
		});

		modelFor(mimic).emitQuads(emitter, level, pos, mimic, random, cullTest);
		emitter.popTransform();
	}

	@Override
	public @Nullable Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
		// Copies bake their tint into the geometry, and tint changes with the biome,
		// so don't let the game reuse a copy's geometry between positions.
		if (mimicAt(level, pos) != null) {
			return null;
		}

		return this.baseModel.createGeometryKey(level, pos, state, random);
	}

	@Override
	public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
		BlockState mimic = mimicAt(level, pos);

		if (mimic == null) {
			return this.baseModel.particleMaterial(level, pos, state);
		}

		return modelFor(mimic).particleMaterial(level, pos, mimic);
	}

	@Override
	@BakedQuad.MaterialFlags
	public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
		BlockState mimic = mimicAt(level, pos);

		if (mimic == null) {
			return this.baseModel.materialFlags(level, pos, state, random);
		}

		return modelFor(mimic).materialFlags(level, pos, mimic, random);
	}

	@Override
	public void collectParts(RandomSource random, List<BlockStateModelPart> parts) {
		// Used where there's no level to look at (held item, falling block...). Show the plain clear block.
		this.baseModel.collectParts(random, parts);
	}

	@Override
	public Material.Baked particleMaterial() {
		return this.baseModel.particleMaterial();
	}

	@Override
	@BakedQuad.MaterialFlags
	public int materialFlags() {
		// A Mimic Block can copy any block, including see-through and animated ones.
		return BakedQuad.FLAG_ANIMATED | BakedQuad.FLAG_TRANSLUCENT;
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
		public void resolveDependencies(Resolver resolver) {
			this.baseModel.resolveDependencies(resolver);
		}

		@Override
		public BlockStateModel bake(ModelBaker baker) {
			return new MimicBlockStateModel(this.baseModel.bake(baker));
		}
	}
}
