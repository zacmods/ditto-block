package com.mimicblock;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;

/**
 * Everything the mod registers: the block, its item, its block entity type and its tags.
 */
public final class ModContent {
	private ModContent() {
	}

	public static final ResourceKey<Block> MIMIC_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, MimicBlockMod.id("mimic_block"));
	public static final ResourceKey<Item> MIMIC_ITEM_KEY = ResourceKey.create(Registries.ITEM, MimicBlockMod.id("mimic_block"));

	/** Blocks a Mimic Block refuses to copy, on top of the built-in rules in {@link MimicRules}. */
	public static final TagKey<Block> CANNOT_COPY =
			TagKey.create(Registries.BLOCK, MimicBlockMod.id("cannot_copy"));

	/** The Mimic Block's own plastic sounds: data/mimicblock/block_sound_set/plastic.json. */
	public static final ResourceKey<BlockSoundSet> PLASTIC_SOUNDS =
			ResourceKey.create(BlockSoundSets.GLASS.registryKey(), MimicBlockMod.id("plastic"));

	// A plain Mimic Block is clear acrylic plastic and breaks about as fast as clay. Once it copies something it uses that block's
	// breaking speed instead (see MimicBlock#getDestroyProgress).
	public static final MimicBlock MIMIC_BLOCK = new MimicBlock(
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.NONE)
					.strength(0.6F)
					.sound(PLASTIC_SOUNDS)
					.lightLevel(state -> state.getValue(MimicBlock.LIGHT))
					.setId(MIMIC_BLOCK_KEY));

	public static final Item MIMIC_ITEM = new MimicBlockItem(
			MIMIC_BLOCK,
			new Item.Properties().useBlockDescriptionPrefix().setId(MIMIC_ITEM_KEY));

	public static final BlockEntityType<MimicBlockEntity> MIMIC_BLOCK_ENTITY =
			FabricBlockEntityTypeBuilder.create(MimicBlockEntity::new, MIMIC_BLOCK).build();

	private static void registerSound(String name) {
		Identifier id = MimicBlockMod.id("block.mimic_block." + name);
		Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	public static void register() {
		for (String sound : new String[] {"break", "step", "place", "hit", "fall"}) {
			registerSound(sound);
		}

		Registry.register(BuiltInRegistries.BLOCK, MIMIC_BLOCK_KEY, MIMIC_BLOCK);
		Registry.register(BuiltInRegistries.ITEM, MIMIC_ITEM_KEY, MIMIC_ITEM);
		Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, MimicBlockMod.id("mimic_block"), MIMIC_BLOCK_ENTITY);

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS)
				.register(output -> output.accept(MIMIC_ITEM));
	}
}
