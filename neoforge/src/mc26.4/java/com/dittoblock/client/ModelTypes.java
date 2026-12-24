package com.dittoblock.client;

import com.mojang.serialization.MapCodec;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import net.neoforged.neoforge.registries.DeferredRegister;

import com.dittoblock.DittoBlockMod;

/** Lets assets/dittoblock/blockstates/ditto_block.json use "type": "dittoblock:ditto". */
final class ModelTypes {
	private ModelTypes() {
	}

	private static final DeferredRegister<MapCodec<? extends CustomUnbakedBlockStateModel>> MODEL_TYPES =
			DeferredRegister.create(NeoForgeClientRegistries.Keys.BLOCK_STATE_MODEL_TYPE, DittoBlockMod.MOD_ID);

	static void register(IEventBus modBus) {
		MODEL_TYPES.register("ditto", () -> DittoBlockStateModel.Unbaked.CODEC);
		MODEL_TYPES.register(modBus);
	}
}
