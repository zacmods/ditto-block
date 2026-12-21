package com.dittoblock;

import net.minecraft.resources.Identifier;

import net.fabricmc.api.ModInitializer;

public class DittoBlockMod implements ModInitializer {
	public static final String MOD_ID = "dittoblock";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModContent.register();
	}
}
