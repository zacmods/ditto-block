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
		registerGameTests(context);

		if (FMLEnvironment.dist.isClient()) {
			DittoBlockClient.init();
		}
	}

	/** The game tests are only in builds made with -Pgametest (see forge/build.gradle), never in released jars. */
	private static void registerGameTests(FMLJavaModLoadingContext context) {
		try {
			Class.forName("com.dittoblock.test.ForgeGameTests")
					.getMethod("register", net.minecraftforge.eventbus.api.bus.BusGroup.class)
					.invoke(null, context.getModBusGroup());
		} catch (ClassNotFoundException notATestBuild) {
			// Normal: released jars have no tests.
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Couldn't register the Ditto Block game tests", e);
		}
	}
}
