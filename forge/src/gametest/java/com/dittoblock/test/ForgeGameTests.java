package com.dittoblock.test;

import java.util.function.Consumer;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;

import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;

import com.dittoblock.DittoBlockMod;

/** Registers the shared game tests. Only compiled in with -Pgametest; {@link DittoBlockMod} calls it when present. */
public final class ForgeGameTests {
	private ForgeGameTests() {
	}

	private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS =
			DeferredRegister.create(Registries.TEST_FUNCTION, DittoBlockMod.MOD_ID);

	public static void register(BusGroup modBus) {
		DittoTests.all().forEach((name, test) -> FUNCTIONS.register(name, () -> test));
		FUNCTIONS.register(modBus);
	}
}
