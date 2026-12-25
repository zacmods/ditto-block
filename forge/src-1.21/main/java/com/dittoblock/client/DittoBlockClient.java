package com.dittoblock.client;

import java.util.Map;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BlockStateModel;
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

	public static void init() {
		ClientBus.onModelBaking(DittoBlockClient::wrapModels);
		ClientBus.onBlockColors(DittoBlockClient::registerColors);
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
	 * have, so copies would come out grey. Hand it the copied block's colours for this spot instead.
	 */
	private static void registerColors(RegisterColorHandlersEvent.Block event) {
		event.register((state, level, pos, tintIndex) -> {
			if (level == null || pos == null) {
				return -1;
			}

			BlockState disguise = DittoBlock.disguiseAt(level, pos);
			return disguise == null ? -1 : Minecraft.getInstance().getBlockColors().getColor(disguise, level, pos, tintIndex);
		}, ModContent.DITTO_BLOCK.get());
	}
}
