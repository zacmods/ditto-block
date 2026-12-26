package com.dittoblock;

import java.util.function.Consumer;

import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegisterEvent;

/** Forge's mod event bus, which works differently in 1.21.5 (this file) and in 1.21.6 to 1.21.11. */
public final class ForgeBus {
	private ForgeBus() {
	}

	private static IEventBus modBus;

	public static void init(FMLJavaModLoadingContext context) {
		modBus = context.getModEventBus();
	}

	public static IEventBus modBus() {
		return modBus;
	}

	public static void register(DeferredRegister<?> register) {
		register.register(modBus);
	}

	public static void onRegister(Consumer<RegisterEvent> listener) {
		modBus.addListener(EventPriority.NORMAL, false, RegisterEvent.class, listener);
	}

	public static void onCreativeTabs(Consumer<BuildCreativeModeTabContentsEvent> listener) {
		modBus.addListener(EventPriority.NORMAL, false, BuildCreativeModeTabContentsEvent.class, listener);
	}
}
