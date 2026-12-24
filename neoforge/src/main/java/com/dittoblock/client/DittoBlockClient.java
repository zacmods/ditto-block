package com.dittoblock.client;

import java.util.List;

import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.ints.IntList;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import net.neoforged.neoforge.registries.DeferredRegister;

import com.dittoblock.DittoBlock;
import com.dittoblock.DittoBlockMod;
import com.dittoblock.ModContent;

@Mod(value = DittoBlockMod.MOD_ID, dist = Dist.CLIENT)
public class DittoBlockClient {
	private static final DeferredRegister<MapCodec<? extends CustomUnbakedBlockStateModel>> MODEL_TYPES =
			DeferredRegister.create(NeoForgeClientRegistries.Keys.BLOCK_STATE_MODEL_TYPE, DittoBlockMod.MOD_ID);

	public DittoBlockClient(IEventBus modBus) {
		// Lets assets/dittoblock/blockstates/ditto_block.json use "type": "dittoblock:ditto".
		MODEL_TYPES.register("ditto", () -> DittoBlockStateModel.Unbaked.CODEC);
		MODEL_TYPES.register(modBus);

		modBus.addListener(DittoBlockClient::registerClientExtensions);
	}

	private static void registerClientExtensions(RegisterClientExtensionsEvent event) {
		event.registerBlock(new IClientBlockExtensions() {
			/**
			 * The game colours grass, leaves and the like using the Ditto Block's own colours, which it doesn't
			 * have, so copies would come out grey. Hand it the copied block's colours for this spot instead.
			 */
			@Override
			public void collectDynamicTintValues(BlockState state, BlockAndTintGetter level, BlockPos pos, IntList tintValues) {
				BlockState disguise = DittoBlock.disguiseAt(level, pos);

				if (disguise == null) {
					return;
				}

				List<BlockTintSource> sources = Minecraft.getInstance().getBlockColors().getTintSources(disguise);

				for (BlockTintSource source : sources) {
					tintValues.add(source == null ? -1 : source.colorInWorld(disguise, level, pos));
				}
			}
		}, ModContent.DITTO_BLOCK.get());
	}
}
