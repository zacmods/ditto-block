package com.dittoblock;

import net.minecraft.resources.Identifier;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(DittoBlockMod.MOD_ID)
public class DittoBlockMod {
	public static final String MOD_ID = "dittoblock";

	public static Identifier id(String path) {
		return id(MOD_ID, path);
	}

	public static Identifier id(String namespace, String path) {
		return Identifier.fromNamespaceAndPath(namespace, path);
	}

	public DittoBlockMod(IEventBus modBus) {
		ModContent.register(modBus);
	}
}
