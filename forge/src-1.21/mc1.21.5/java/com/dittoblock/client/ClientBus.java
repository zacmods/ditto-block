package com.dittoblock.client;

import java.util.function.Consumer;

import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.EventPriority;

import com.dittoblock.ForgeBus;

/** Client event listeners, which are added differently in 1.21.5 (this file) and in 1.21.6 to 1.21.11. */
final class ClientBus {
	private ClientBus() {
	}

	static void onModelBaking(Consumer<ModelEvent.ModifyBakingResult> listener) {
		ForgeBus.modBus().addListener(EventPriority.NORMAL, false, ModelEvent.ModifyBakingResult.class, listener);
	}

	static void onBlockColors(Consumer<RegisterColorHandlersEvent.Block> listener) {
		ForgeBus.modBus().addListener(EventPriority.NORMAL, false, RegisterColorHandlersEvent.Block.class, listener);
	}
}
