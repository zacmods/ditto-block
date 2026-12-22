package com.dittoblock;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import net.fabricmc.fabric.api.blockgetter.v2.RenderDataBlockEntity;

/**
 * Remembers which block a Ditto Block is pretending to be (its disguise). The client reads that through
 * {@link #getRenderData()} to draw the disguise.
 */
public class DittoBlockEntity extends BlockEntity implements RenderDataBlockEntity {
	private static final String DISGUISE_KEY = "disguise";
	/** Where blocks saved while the mod was called Mimic Block keep their disguise. */
	private static final String OLD_DISGUISE_KEY = "mimic";

	private @Nullable BlockState disguise = null;

	public DittoBlockEntity(BlockPos pos, BlockState state) {
		super(ModContent.DITTO_BLOCK_ENTITY, pos, state);
	}

	public @Nullable BlockState getDisguise() {
		return this.disguise;
	}

	public void setDisguise(@Nullable BlockState disguise) {
		if (disguise != null && disguise.isAir()) {
			disguise = null;
		}

		this.disguise = disguise;
		this.setChanged();
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);

		BlockState loaded = input.read(DISGUISE_KEY, BlockState.CODEC)
				.or(() -> input.read(OLD_DISGUISE_KEY, BlockState.CODEC))
				.orElse(null);
		this.disguise = (loaded == null || loaded.isAir()) ? null : loaded;

		if (this.level != null && this.level.isClientSide()) {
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
	public @Nullable BlockState getRenderData() {
		return this.disguise;
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
		return this.saveCustomOnly(registries);
	}
}
