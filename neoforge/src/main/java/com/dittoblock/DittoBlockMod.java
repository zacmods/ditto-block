package com.dittoblock;

import net.minecraft.resources.Identifier;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(DittoBlockMod.MOD_ID)
public class DittoBlockMod {
	public static final String MOD_ID = "dittoblock";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	public DittoBlockMod(IEventBus modBus) {
		ModContent.register(modBus);
	}
}
