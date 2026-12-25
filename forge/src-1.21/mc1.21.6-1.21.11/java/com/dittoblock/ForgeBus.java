package com.dittoblock;

import java.util.function.Consumer;

import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegisterEvent;

/** Forge's mod event bus, which works differently in 1.21.5 and in 1.21.6 to 1.21.11 (this file). */
public final class ForgeBus {
	private ForgeBus() {
	}

	private static BusGroup modBus;

	public static void init(FMLJavaModLoadingContext context) {
		modBus = context.getModBusGroup();
	}

	public static BusGroup modBus() {
		return modBus;
	}

	public static void register(DeferredRegister<?> register) {
		register.register(modBus);
	}

	public static void onRegister(Consumer<RegisterEvent> listener) {
		RegisterEvent.getBus(modBus).addListener(listener);
	}

	@SuppressWarnings("deprecation") // 1.21.11 prefers a global bus, but this still works there.
	public static void onCreativeTabs(Consumer<BuildCreativeModeTabContentsEvent> listener) {
		BuildCreativeModeTabContentsEvent.getBus(modBus).addListener(listener);
	}
}
