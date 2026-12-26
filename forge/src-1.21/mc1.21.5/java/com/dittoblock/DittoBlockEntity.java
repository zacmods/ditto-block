package com.dittoblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;

/**
 * Remembers which block a Ditto Block is pretending to be (its disguise).
 */
public class DittoBlockEntity extends BlockEntity {
	/** Hands the disguise to the block's model through Forge's model data. */
	public static final ModelProperty<BlockState> DISGUISE = new ModelProperty<>();

	private static final String DISGUISE_KEY = "disguise";
	/** Where blocks saved while the mod was called Mimic Block keep their disguise. */
	private static final String OLD_DISGUISE_KEY = "mimic";

	private BlockState disguise = null;

	public DittoBlockEntity(BlockPos pos, BlockState state) {
		super(ModContent.DITTO_BLOCK_ENTITY.get(), pos, state);
	}

	public BlockState getDisguise() {
		return this.disguise;
	}

	public void setDisguise(BlockState disguise) {
		if (disguise != null && disguise.isAir()) {
			disguise = null;
		}

		this.disguise = disguise;
		this.setChanged();
		this.requestModelDataUpdate();
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);

		BlockState loaded = readState(tag.get(DISGUISE_KEY));

		if (loaded == null) {
			loaded = readState(tag.get(OLD_DISGUISE_KEY));
		}

		this.disguise = (loaded == null || loaded.isAir()) ? null : loaded;

		if (this.level != null && this.level.isClientSide()) {
			this.requestModelDataUpdate();
			// Redraw the chunk section so the new disguise shows up.
			this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 0);
		}
	}

	private static BlockState readState(Tag tag) {
		return tag == null ? null : BlockState.CODEC.parse(NbtOps.INSTANCE, tag).result().orElse(null);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);

		// Always write something, otherwise clearing the disguise would never reach the client.
		BlockState saved = this.disguise != null ? this.disguise : Blocks.AIR.defaultBlockState();
		tag.put(DISGUISE_KEY, BlockState.CODEC.encodeStart(NbtOps.INSTANCE, saved).getOrThrow());
	}

	@Override
	public void setChanged() {
		super.setChanged();

		if (this.level != null && !this.level.isClientSide()) {
			((ServerLevel) this.level).getChunkSource().blockChanged(this.worldPosition);
		}
	}

	@Override
	public ModelData getModelData() {
		return this.disguise == null ? ModelData.EMPTY : ModelData.builder().with(DISGUISE, this.disguise).build();
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	/** Sends the disguise along with the chunk when a player first sees it. */
	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return this.saveCustomOnly(registries);
	}
}
