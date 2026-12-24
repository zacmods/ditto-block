package com.dittoblock;

import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Everything the mod registers: the block, its item, its block entity type, its sounds and its tags.
 */
public final class ModContent {
	private ModContent() {
	}

	private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, DittoBlockMod.MOD_ID);
	private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(DittoBlockMod.MOD_ID);
	private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DittoBlockMod.MOD_ID);
	private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
			DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, DittoBlockMod.MOD_ID);

	/** Blocks a Ditto Block refuses to copy, on top of the built-in rules in {@link DittoRules}. */
	public static final TagKey<Block> CANNOT_COPY =
			TagKey.create(Registries.BLOCK, DittoBlockMod.id("cannot_copy"));

	public static final Supplier<SoundEvent> BREAK_SOUND = sound("break");
	public static final Supplier<SoundEvent> STEP_SOUND = sound("step");
	public static final Supplier<SoundEvent> PLACE_SOUND = sound("place");
	public static final Supplier<SoundEvent> HIT_SOUND = sound("hit");
	public static final Supplier<SoundEvent> FALL_SOUND = sound("fall");

	// A plain Ditto Block is clear acrylic plastic and breaks about as fast as clay. Once it copies something it uses that block's
	// breaking speed instead (see DittoBlock#getDestroyProgress).
	public static final DeferredBlock<DittoBlock> DITTO_BLOCK = BLOCKS.registerBlock("ditto_block", DittoBlock::new,
			properties -> DittoSounds.apply(properties
					.mapColor(MapColor.NONE)
					.strength(0.6F)
					.lightLevel(state -> state.getValue(DittoBlock.LIGHT))
					.isViewBlocking(DittoBlock::isViewBlocking)));

	public static final DeferredItem<DittoBlockItem> DITTO_ITEM = ITEMS.registerItem("ditto_block",
			properties -> new DittoBlockItem(DITTO_BLOCK.get(), properties),
			properties -> properties.useBlockDescriptionPrefix());

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DittoBlockEntity>> DITTO_BLOCK_ENTITY =
			BLOCK_ENTITY_TYPES.register("ditto_block", () -> new BlockEntityType<>(DittoBlockEntity::new, DITTO_BLOCK.get()));

	private static Supplier<SoundEvent> sound(String name) {
		Identifier id = DittoBlockMod.id("block.ditto_block." + name);
		return SOUNDS.register(id.getPath(), () -> SoundEvent.createVariableRangeEvent(id));
	}

	public static void register(IEventBus modBus) {
		// The mod used to be called Mimic Block. Point the old IDs at the new ones so blocks and items
		// in worlds saved before the rename turn into Ditto Blocks instead of disappearing.
		Identifier oldId = Identifier.fromNamespaceAndPath("mimicblock", "mimic_block");
		BLOCKS.addAlias(oldId, DittoBlockMod.id("ditto_block"));
		ITEMS.addAlias(oldId, DittoBlockMod.id("ditto_block"));
		BLOCK_ENTITY_TYPES.addAlias(oldId, DittoBlockMod.id("ditto_block"));

		SOUNDS.register(modBus);
		BLOCKS.register(modBus);
		ITEMS.register(modBus);
		BLOCK_ENTITY_TYPES.register(modBus);

		modBus.addListener(ModContent::addToCreativeTab);
	}

	private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
			event.accept(DITTO_ITEM);
		}
	}
}
