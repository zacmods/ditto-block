package com.dittoblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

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
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);

		BlockState loaded = input.read(DISGUISE_KEY, BlockState.CODEC)
				.or(() -> input.read(OLD_DISGUISE_KEY, BlockState.CODEC))
				.orElse(null);
		this.disguise = (loaded == null || loaded.isAir()) ? null : loaded;

		if (this.level != null && this.level.isClientSide()) {
			this.requestModelDataUpdate();
			// Redraw the chunk section so the new disguise shows up.
			this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 0);
		}
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);

		// Always write something, otherwise clearing the disguise would never reach the client.
		output.store(DISGUISE_KEY, BlockState.CODEC, this.disguise != null ? this.disguise : Blocks.AIR.defaultBlockState());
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
