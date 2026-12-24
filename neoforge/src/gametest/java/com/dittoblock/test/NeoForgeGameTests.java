package com.dittoblock.test;

import java.util.function.Consumer;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;

import com.dittoblock.DittoBlockMod;

/** Registers the shared game tests. Only compiled in with -Pgametest. */
@Mod(DittoBlockMod.MOD_ID)
public class NeoForgeGameTests {
	private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS =
			DeferredRegister.create(Registries.TEST_FUNCTION, DittoBlockMod.MOD_ID);

	public NeoForgeGameTests(IEventBus modBus) {
		DittoTests.all().forEach((name, test) -> FUNCTIONS.register(name, () -> test));
		FUNCTIONS.register(modBus);
	}
}
