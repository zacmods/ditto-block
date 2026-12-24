package com.dittoblock.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.mojang.logging.LogUtils;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;

import com.dittoblock.DittoBlock;
import com.dittoblock.ModContent;

/** Client-only setup: swaps in the Ditto Block's model and lends copies the copied block's colours. */
public final class DittoBlockClient {
	private DittoBlockClient() {
	}

	private static final Logger LOGGER = LogUtils.getLogger();

	/** Grass, leaves and the like use at most a couple of colour layers. */
	private static final int TINT_LAYERS = 4;

	public static void init() {
		ModelEvent.ModifyBakingResult.BUS.addListener(DittoBlockClient::wrapModels);
		RegisterColorHandlersEvent.Block.BUS.addListener(DittoBlockClient::registerTints);
	}

	/** Wraps the plain Ditto Block model so it can draw whatever block a copy is pretending to be. */
	private static void wrapModels(ModelEvent.ModifyBakingResult event) {
		Map<BlockState, BlockStateModel> models = event.getResults().blockStateModels();
		int wrapped = 0;

		for (BlockState state : ModContent.DITTO_BLOCK.get().getStateDefinition().getPossibleStates()) {
			BlockStateModel base = models.get(state);

			if (base != null && !(base instanceof DittoBlockStateModel)) {
				models.put(state, new DittoBlockStateModel(base));
				wrapped++;
			}
		}

		LOGGER.info("Ditto Block model ready ({} block states)", wrapped);
	}

	/**
	 * The game colours grass, leaves and the like using the Ditto Block's own colours, which it doesn't
	 * have, so copies would come out grey. Each colour layer here hands over the copied block's colour instead.
	 */
	private static void registerTints(RegisterColorHandlersEvent.Block event) {
		List<BlockTintSource> layers = new ArrayList<>();

		for (int layer = 0; layer < TINT_LAYERS; layer++) {
			layers.add(new CopiedTint(layer));
		}

		event.register(layers, ModContent.DITTO_BLOCK.get());
	}

	private record CopiedTint(int layer) implements BlockTintSource {
		private static @Nullable BlockTintSource sourceFor(BlockState disguise, int layer) {
			return Minecraft.getInstance().getBlockColors().getTintSource(disguise, layer);
		}

		@Override
		public int color(BlockState state) {
			return -1;
		}

		@Override
		public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
			BlockState disguise = DittoBlock.disguiseAt(level, pos);
			BlockTintSource source = disguise == null ? null : sourceFor(disguise, this.layer);
			return source == null ? -1 : source.colorInWorld(disguise, level, pos);
		}

		@Override
		public int colorAsTerrainParticle(BlockState state, BlockAndTintGetter level, BlockPos pos) {
			BlockState disguise = DittoBlock.disguiseAt(level, pos);
			BlockTintSource source = disguise == null ? null : sourceFor(disguise, this.layer);
			return source == null ? -1 : source.colorAsTerrainParticle(disguise, level, pos);
		}
	}
}
