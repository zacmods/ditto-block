package com.mimicblock;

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
 * Remembers which block a Mimic Block is pretending to be. The client reads that through
 * {@link #getRenderData()} to draw the disguise.
 */
public class MimicBlockEntity extends BlockEntity implements RenderDataBlockEntity {
	private static final String MIMIC_KEY = "mimic";

	private @Nullable BlockState mimic = null;

	public MimicBlockEntity(BlockPos pos, BlockState state) {
		super(ModContent.MIMIC_BLOCK_ENTITY, pos, state);
	}

	public @Nullable BlockState getMimic() {
		return this.mimic;
	}

	public void setMimic(@Nullable BlockState mimic) {
		if (mimic != null && mimic.isAir()) {
			mimic = null;
		}

		this.mimic = mimic;
		this.setChanged();
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);

		BlockState loaded = input.read(MIMIC_KEY, BlockState.CODEC).orElse(null);
		this.mimic = (loaded == null || loaded.isAir()) ? null : loaded;

		if (this.level != null && this.level.isClientSide()) {
			// Redraw the chunk section so the new disguise shows up.
			this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 0);
		}
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);

		// Always write something, otherwise clearing the disguise would never reach the client.
		output.store(MIMIC_KEY, BlockState.CODEC, this.mimic != null ? this.mimic : Blocks.AIR.defaultBlockState());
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
		return this.mimic;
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
