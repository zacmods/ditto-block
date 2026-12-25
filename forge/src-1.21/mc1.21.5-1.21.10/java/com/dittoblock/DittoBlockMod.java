package com.dittoblock;

import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

import com.dittoblock.client.DittoBlockClient;

@Mod(DittoBlockMod.MOD_ID)
public final class DittoBlockMod {
	public static final String MOD_ID = "dittoblock";

	public static ResourceLocation id(String path) {
		return id(MOD_ID, path);
	}

	public static ResourceLocation id(String namespace, String path) {
		return ResourceLocation.fromNamespaceAndPath(namespace, path);
	}

	public DittoBlockMod(FMLJavaModLoadingContext context) {
		ForgeBus.init(context);
		ModContent.register();
		registerGameTests();

		if (FMLEnvironment.dist.isClient()) {
			DittoBlockClient.init();
		}
	}

	/** The game tests are only in builds made with -Pgametest (see forge/build.gradle), never in released jars. */
	private static void registerGameTests() {
		try {
			Class.forName("com.dittoblock.test.ForgeGameTests").getMethod("register").invoke(null);
		} catch (ClassNotFoundException notATestBuild) {
			// Normal: released jars have no tests.
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Couldn't register the Ditto Block game tests", e);
		}
	}
}
