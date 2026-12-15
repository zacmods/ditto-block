package com.dittoblock;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.fabricmc.fabric.api.block.v1.FabricBlock;
import net.fabricmc.fabric.api.blockgetter.v2.FabricBlockGetter;

/**
 * A block that looks like whatever full block it was placed against, until it is broken.
 * Breaking it always drops a Ditto Block (see the loot table), never the copied block.
 *
 * <p>The copied block lives in {@link DittoBlockEntity}. Two block state properties mirror the
 * parts of the copy that Minecraft needs per state: how much light it gives off, and whether
 * it hides the faces of blocks next to it (stone does, glass and leaves don't).
 */
public class DittoBlock extends Block implements EntityBlock, FabricBlock {
	public static final IntegerProperty LIGHT = IntegerProperty.create("light", 0, 15);
	public static final BooleanProperty OPAQUE = BooleanProperty.create("opaque");

	public DittoBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(LIGHT, 0).setValue(OPAQUE, true));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LIGHT, OPAQUE);
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new DittoBlockEntity(pos, state);
	}

	/**
	 * Gives the Ditto Block at {@code pos} a new disguise ({@code null} for a plain Ditto Block).
	 * Safe to call on both sides: the client does it too so the copy shows up without waiting
	 * for the server.
	 */
	public static void applyMimic(Level level, BlockPos pos, @Nullable BlockState mimic) {
		if (!(level.getBlockEntity(pos) instanceof DittoBlockEntity ditto)) {
			return;
		}

		ditto.setMimic(mimic);

		BlockState current = level.getBlockState(pos);
		BlockState updated = current
				.setValue(LIGHT, mimic == null ? 0 : mimic.getLightEmission())
				.setValue(OPAQUE, mimic == null || mimic.canOcclude());

		if (updated != current) {
			level.setBlock(pos, updated, Block.UPDATE_ALL);
		}

		if (level.isClientSide()) {
			level.sendBlockUpdated(pos, updated, updated, Block.UPDATE_ALL);
		}
	}

	private static @Nullable BlockState mimicAt(BlockGetter level, BlockPos pos) {
		return level.getBlockEntity(pos) instanceof DittoBlockEntity ditto ? ditto.getMimic() : null;
	}

	/** Breaks as fast (or as slowly) as the copied block would with the same tool. */
	@Override
	protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
		BlockState mimic = mimicAt(level, pos);

		if (mimic != null) {
			return mimic.getDestroyProgress(player, level, pos);
		}

		return super.getDestroyProgress(state, player, level, pos);
	}

	/** See-through copies (glass, leaves) must not hide the faces of the blocks behind them. */
	@Override
	protected VoxelShape getOcclusionShape(BlockState state) {
		return state.getValue(OPAQUE) ? Shapes.block() : Shapes.empty();
	}

	/** Lets sunlight through see-through copies the way real glass does. */
	@Override
	protected boolean propagatesSkylightDown(BlockState state) {
		return !state.getValue(OPAQUE);
	}

	/** Lets connected-texture mods (and Fabric's own systems) see the copied block instead. */
	@Override
	public BlockState getAppearance(BlockState state, BlockAndLightGetter renderView, BlockPos pos, Direction side, @Nullable BlockState sourceState, @Nullable BlockPos sourcePos) {
		if (((FabricBlockGetter) renderView).getBlockEntityRenderData(pos) instanceof BlockState mimic) {
			return mimic;
		}

		return state;
	}
}
