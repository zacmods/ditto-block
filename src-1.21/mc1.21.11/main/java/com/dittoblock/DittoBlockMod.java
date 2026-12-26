package com.dittoblock;

import net.minecraft.resources.Identifier;

import net.fabricmc.api.ModInitializer;

public class DittoBlockMod implements ModInitializer {
	public static final String MOD_ID = "dittoblock";

	public static Identifier id(String path) {
		return id(MOD_ID, path);
	}

	public static Identifier id(String namespace, String path) {
		return Identifier.fromNamespaceAndPath(namespace, path);
	}

	@Override
	public void onInitialize() {
		ModContent.register();
	}
}
