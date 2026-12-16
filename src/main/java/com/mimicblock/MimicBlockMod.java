package com.mimicblock;

import net.minecraft.resources.Identifier;

import net.fabricmc.api.ModInitializer;

public class MimicBlockMod implements ModInitializer {
	public static final String MOD_ID = "mimicblock";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModContent.register();
	}
}
