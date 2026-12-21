package com.dittoblock;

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
import net.fabricmc.fabric.api.event.registry.FabricRegistry;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;

/**
 * Everything the mod registers: the block, its item, its block entity type and its tags.
 */
public final class ModContent {
	private ModContent() {
	}

	public static final ResourceKey<Block> DITTO_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, DittoBlockMod.id("ditto_block"));
	public static final ResourceKey<Item> DITTO_ITEM_KEY = ResourceKey.create(Registries.ITEM, DittoBlockMod.id("ditto_block"));

	/** Blocks a Ditto Block refuses to copy, on top of the built-in rules in {@link DittoRules}. */
	public static final TagKey<Block> CANNOT_COPY =
			TagKey.create(Registries.BLOCK, DittoBlockMod.id("cannot_copy"));

	/** The Ditto Block's own plastic sounds: data/dittoblock/block_sound_set/plastic.json. */
	public static final ResourceKey<BlockSoundSet> PLASTIC_SOUNDS =
			ResourceKey.create(BlockSoundSets.GLASS.registryKey(), DittoBlockMod.id("plastic"));

	// A plain Ditto Block is clear acrylic plastic and breaks about as fast as clay. Once it copies something it uses that block's
	// breaking speed instead (see DittoBlock#getDestroyProgress).
	public static final DittoBlock DITTO_BLOCK = new DittoBlock(
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.NONE)
					.strength(0.6F)
					.sound(PLASTIC_SOUNDS)
					.lightLevel(state -> state.getValue(DittoBlock.LIGHT))
					.isViewBlocking(DittoBlock::isViewBlocking)
					.setId(DITTO_BLOCK_KEY));

	public static final Item DITTO_ITEM = new DittoBlockItem(
			DITTO_BLOCK,
			new Item.Properties().useBlockDescriptionPrefix().setId(DITTO_ITEM_KEY));

	public static final BlockEntityType<DittoBlockEntity> DITTO_BLOCK_ENTITY =
			FabricBlockEntityTypeBuilder.create(DittoBlockEntity::new, DITTO_BLOCK).build();

	private static void registerSound(String name) {
		Identifier id = DittoBlockMod.id("block.ditto_block." + name);
		Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	public static void register() {
		for (String sound : new String[] {"break", "step", "place", "hit", "fall"}) {
			registerSound(sound);
		}

		Registry.register(BuiltInRegistries.BLOCK, DITTO_BLOCK_KEY, DITTO_BLOCK);
		Registry.register(BuiltInRegistries.ITEM, DITTO_ITEM_KEY, DITTO_ITEM);
		Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, DittoBlockMod.id("ditto_block"), DITTO_BLOCK_ENTITY);

		// The mod used to be called Mimic Block. Point the old IDs at the new ones so blocks and items
		// in worlds saved before the rename turn into Ditto Blocks instead of disappearing.
		Identifier oldId = Identifier.fromNamespaceAndPath("mimicblock", "mimic_block");
		((FabricRegistry) BuiltInRegistries.BLOCK).addAlias(oldId, DittoBlockMod.id("ditto_block"));
		((FabricRegistry) BuiltInRegistries.ITEM).addAlias(oldId, DittoBlockMod.id("ditto_block"));
		((FabricRegistry) BuiltInRegistries.BLOCK_ENTITY_TYPE).addAlias(oldId, DittoBlockMod.id("ditto_block"));

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS)
				.register(output -> output.accept(DITTO_ITEM));
	}
}
