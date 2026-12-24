package com.dittoblock;

import net.minecraft.resources.Identifier;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

import com.dittoblock.client.DittoBlockClient;

@Mod(DittoBlockMod.MOD_ID)
public final class DittoBlockMod {
	public static final String MOD_ID = "dittoblock";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	public DittoBlockMod(FMLJavaModLoadingContext context) {
		ModContent.register(context.getModBusGroup());

		if (FMLEnvironment.dist.isClient()) {
			DittoBlockClient.init();
		}
	}
}
