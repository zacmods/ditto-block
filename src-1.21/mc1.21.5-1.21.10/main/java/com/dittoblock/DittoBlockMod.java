package com.dittoblock;

import net.minecraft.resources.ResourceLocation;

import net.fabricmc.api.ModInitializer;

public class DittoBlockMod implements ModInitializer {
	public static final String MOD_ID = "dittoblock";

	public static ResourceLocation id(String path) {
		return id(MOD_ID, path);
	}

	public static ResourceLocation id(String namespace, String path) {
		return ResourceLocation.fromNamespaceAndPath(namespace, path);
	}

	@Override
	public void onInitialize() {
		ModContent.register();
	}
}
