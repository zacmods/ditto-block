package com.dittoblock;

import net.minecraft.resources.ResourceLocation;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(DittoBlockMod.MOD_ID)
public class DittoBlockMod {
	public static final String MOD_ID = "dittoblock";

	public static ResourceLocation id(String path) {
		return id(MOD_ID, path);
	}

	public static ResourceLocation id(String namespace, String path) {
		return ResourceLocation.fromNamespaceAndPath(namespace, path);
	}

	public DittoBlockMod(IEventBus modBus) {
		ModContent.register(modBus);
	}
}
