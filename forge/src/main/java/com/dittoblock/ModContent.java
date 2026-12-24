package com.dittoblock;

import java.util.Set;
import java.util.function.Supplier;

import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.registries.RegistryObject;

/**
 * Everything the mod registers: the block, its item, its block entity type, its sounds and its tags.
 */
public final class ModContent {
	private ModContent() {
	}

	private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, DittoBlockMod.MOD_ID);
	private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, DittoBlockMod.MOD_ID);
	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, DittoBlockMod.MOD_ID);
	private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
			DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, DittoBlockMod.MOD_ID);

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
	public static final RegistryObject<DittoBlock> DITTO_BLOCK = BLOCKS.register("ditto_block", () -> new DittoBlock(
			VersionSpecific.blockProperties(BlockBehaviour.Properties.of()
					.setId(BLOCKS.key("ditto_block"))
					.mapColor(MapColor.NONE)
					.strength(0.6F)
					.lightLevel(state -> state.getValue(DittoBlock.LIGHT)))));

	public static final RegistryObject<DittoBlockItem> DITTO_ITEM = ITEMS.register("ditto_block", () -> new DittoBlockItem(
			DITTO_BLOCK.get(),
			new Item.Properties().useBlockDescriptionPrefix().setId(ITEMS.key("ditto_block"))));

	public static final RegistryObject<BlockEntityType<DittoBlockEntity>> DITTO_BLOCK_ENTITY =
			BLOCK_ENTITY_TYPES.register("ditto_block", () -> new BlockEntityType<>(DittoBlockEntity::new, Set.of(DITTO_BLOCK.get())));

	private static Supplier<SoundEvent> sound(String name) {
		Identifier id = DittoBlockMod.id("block.ditto_block." + name);
		return SOUNDS.register(id.getPath(), () -> SoundEvent.createVariableRangeEvent(id));
	}

	public static void register(BusGroup modBus) {
		SOUNDS.register(modBus);
		BLOCKS.register(modBus);
		ITEMS.register(modBus);
		BLOCK_ENTITY_TYPES.register(modBus);

		RegisterEvent.getBus(modBus).addListener(ModContent::addOldNames);
		BuildCreativeModeTabContentsEvent.BUS.addListener(ModContent::addToCreativeTab);
	}

	/**
	 * The mod used to be called Mimic Block. Point the old IDs at the new ones so blocks and items
	 * in worlds saved before the rename turn into Ditto Blocks instead of disappearing.
	 */
	private static void addOldNames(RegisterEvent event) {
		var key = event.getRegistryKey();

		if (key.equals(ForgeRegistries.Keys.BLOCKS) || key.equals(ForgeRegistries.Keys.ITEMS) || key.equals(ForgeRegistries.Keys.BLOCK_ENTITY_TYPES)) {
			if (event.getForgeRegistry() instanceof ForgeRegistry<?> registry) {
				registry.addAlias(Identifier.fromNamespaceAndPath("mimicblock", "mimic_block"), DittoBlockMod.id("ditto_block"));
			}
		}
	}

	private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
			event.accept(DITTO_ITEM);
		}
	}
}
