package com.dittoblock.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;

import com.dittoblock.DittoBlockMod;
import com.dittoblock.ModContent;

public class DittoBlockClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Lets assets/dittoblock/blockstates/ditto_block.json use "fabric:type": "dittoblock:ditto".
		CustomUnbakedBlockStateModel.register(DittoBlockMod.id("ditto"), DittoBlockStateModel.Unbaked.CODEC);

		// The plain block is clear, partly see-through plastic.
		RenderLayers.makeTranslucent(ModContent.DITTO_BLOCK);
	}
}
