package com.dittoblock.client;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterBlockStateModels;

import com.dittoblock.DittoBlockMod;

/** Lets assets/dittoblock/blockstates/ditto_block.json use "type": "dittoblock:ditto". */
final class ModelTypes {
	private ModelTypes() {
	}

	static void register(IEventBus modBus) {
		modBus.addListener((RegisterBlockStateModels event) ->
				event.registerModel(DittoBlockMod.id("ditto"), DittoBlockStateModel.Unbaked.CODEC));
	}
}
