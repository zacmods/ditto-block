package com.dittoblock.client;

import java.util.function.Consumer;

import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;

import com.dittoblock.ForgeBus;

/** Client event listeners, which are added differently in 1.21.5 and in 1.21.6 to 1.21.11 (this file). */
final class ClientBus {
	private ClientBus() {
	}

	@SuppressWarnings("deprecation") // 1.21.11 prefers a global bus, but this still works there.
	static void onModelBaking(Consumer<ModelEvent.ModifyBakingResult> listener) {
		ModelEvent.ModifyBakingResult.getBus(ForgeBus.modBus()).addListener(listener);
	}

	@SuppressWarnings("deprecation")
	static void onBlockColors(Consumer<RegisterColorHandlersEvent.Block> listener) {
		RegisterColorHandlersEvent.Block.getBus(ForgeBus.modBus()).addListener(listener);
	}
}
