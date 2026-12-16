package com.mimicblock.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;

import com.mimicblock.MimicBlockMod;

public class MimicBlockClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Lets assets/mimicblock/blockstates/mimic_block.json use "fabric:type": "mimicblock:mimic".
		CustomUnbakedBlockStateModel.register(MimicBlockMod.id("mimic"), MimicBlockStateModel.Unbaked.CODEC);
	}
}
