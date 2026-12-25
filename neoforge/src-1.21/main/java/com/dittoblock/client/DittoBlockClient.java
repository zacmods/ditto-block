package com.dittoblock.client;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

import com.dittoblock.DittoBlock;
import com.dittoblock.DittoBlockMod;
import com.dittoblock.ModContent;

@Mod(value = DittoBlockMod.MOD_ID, dist = Dist.CLIENT)
public class DittoBlockClient {
	static final Logger LOGGER = LogUtils.getLogger();

	public DittoBlockClient(IEventBus modBus) {
		ModelTypes.register(modBus);
		modBus.addListener(DittoBlockClient::registerColors);
	}

	/**
	 * The game colours grass, leaves and the like using the Ditto Block's own colours, which it doesn't
	 * have, so copies would come out grey. Hand it the copied block's colours for this spot instead.
	 */
	private static void registerColors(RegisterColorHandlersEvent.Block event) {
		event.register((state, level, pos, tintIndex) -> {
			if (level == null || pos == null) {
				return -1;
			}

			BlockState disguise = DittoBlock.disguiseAt(level, pos);
			return disguise == null ? -1 : Minecraft.getInstance().getBlockColors().getColor(disguise, level, pos, tintIndex);
		}, ModContent.DITTO_BLOCK.get());
	}
}
