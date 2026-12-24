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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.neoforged.neoforge.model.data.ModelProperty;

/**
 * A block that looks like whatever full block it was placed against, until it is broken.
 * Breaking it always drops a Ditto Block (see the loot table), never the copied block.
 *
 * <p>The copied block (the "disguise") lives in {@link DittoBlockEntity}. Minecraft works out some
 * things once per block state rather than per position, so those can't be looked up from the
 * block entity and are mirrored in block state properties instead:
 * <ul>
 * <li>{@link #LIGHT}: how much light the copy gives off.</li>
 * <li>{@link #OPAQUE}: whether the copy hides the faces of blocks next to it (stone does, glass and leaves don't).</li>
 * <li>{@link #LIGHT_DAMPENING}: how much light loses passing through the copy (glass 0, leaves and ice 1,
 * tinted glass 15).</li>
 * <li>{@link #PLAIN}: whether the block isn't copying anything, so plain ones can merge visually like glass.</li>
 * </ul>
 */
public class DittoBlock extends Block implements EntityBlock {
	public static final IntegerProperty LIGHT = IntegerProperty.create("light", 0, 15);
	public static final BooleanProperty OPAQUE = BooleanProperty.create("opaque");
	public static final IntegerProperty LIGHT_DAMPENING = IntegerProperty.create("light_dampening", 0, 15);
	/** True while the block isn't copying anything and shows its own clear plastic look. */
	public static final BooleanProperty PLAIN = BooleanProperty.create("plain");

	/**
	 * How the copied block reaches the client's chunk builders, which run on other threads and must not
	 * read block entities directly. {@link DittoBlockEntity#getModelData()} fills it in.
	 */
	public static final ModelProperty<BlockState> DISGUISE = new ModelProperty<>();

	public DittoBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
				.setValue(LIGHT, 0)
				.setValue(OPAQUE, false)
				.setValue(LIGHT_DAMPENING, 0)
				.setValue(PLAIN, true));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LIGHT, OPAQUE, LIGHT_DAMPENING, PLAIN);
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
	public static void applyDisguise(Level level, BlockPos pos, @Nullable BlockState disguise) {
		if (!(level.getBlockEntity(pos) instanceof DittoBlockEntity blockEntity)) {
			return;
		}

		blockEntity.setDisguise(disguise);

		BlockState current = level.getBlockState(pos);
		BlockState updated = current
				.setValue(LIGHT, disguise == null ? 0 : disguise.getLightEmission())
				.setValue(OPAQUE, disguise != null && disguise.canOcclude())
				.setValue(LIGHT_DAMPENING, disguise == null ? 0 : disguise.getLightDampening())
				.setValue(PLAIN, disguise == null);

		if (updated != current) {
			level.setBlock(pos, updated, Block.UPDATE_ALL);
		}

		if (level.isClientSide()) {
			level.sendBlockUpdated(pos, updated, updated, Block.UPDATE_ALL);
		}
	}

	/**
	 * The block a Ditto Block at {@code pos} is copying, or {@code null} if it's plain (or isn't a Ditto Block).
	 * In a real level (server or client main thread) this reads the block entity. Anywhere else, which mostly
	 * means the client's chunk builders, it reads the model data NeoForge copies for those threads.
	 */
	public static @Nullable BlockState disguiseAt(BlockGetter level, BlockPos pos) {
		if (level instanceof Level) {
			return level.getBlockEntity(pos) instanceof DittoBlockEntity blockEntity ? blockEntity.getDisguise() : null;
		}

		return level.getModelData(pos).get(DISGUISE);
	}

	/** Breaks as fast (or as slowly) as the copied block would with the same tool. */
	@Override
	protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
		BlockState disguise = disguiseAt(level, pos);

		if (disguise != null) {
			return disguise.getDestroyProgress(player, level, pos);
		}

		return super.getDestroyProgress(state, player, level, pos);
	}

	/** See-through copies (glass, leaves) must not hide the faces of the blocks behind them. */
	@Override
	protected VoxelShape getOcclusionShape(BlockState state) {
		return state.getValue(OPAQUE) ? Shapes.block() : Shapes.empty();
	}

	/**
	 * Plain Ditto Blocks next to each other look like one clear piece, the way glass does.
	 * Copies of glass next to each other are handled by the model (see {@code DittoBlockStateModel}),
	 * because telling what a neighbouring Ditto Block is copying needs its position, which this method doesn't get.
	 */
	@Override
	protected boolean skipRendering(BlockState state, BlockState adjacentState, Direction direction) {
		if (state.getValue(PLAIN) && adjacentState.is(this) && adjacentState.getValue(PLAIN)) {
			return true;
		}

		return super.skipRendering(state, adjacentState, direction);
	}

	/**
	 * Light passing through loses as much as it would going through the real block: nothing for glass,
	 * one level for leaves and ice, everything for tinted glass and solid blocks.
	 */
	@Override
	protected int getLightDampening(BlockState state) {
		// Blocks saved before light_dampening existed load with 0, so solid copies go by OPAQUE.
		return state.getValue(OPAQUE) ? 15 : state.getValue(LIGHT_DAMPENING);
	}

	/** Lets sunlight straight down through copies that don't dim light at all, the way real glass does. */
	@Override
	protected boolean propagatesSkylightDown(BlockState state) {
		return !state.getValue(OPAQUE) && state.getValue(LIGHT_DAMPENING) == 0;
	}

	/**
	 * How much this block darkens the corners of faces next to it with smooth lighting (ambient occlusion).
	 * Solid full blocks return 0.2, but glass returns 1.0 (no shadow). Without this, every copy of glass
	 * shaded the blocks around and behind it as if it were stone, so light didn't seem to get through.
	 */
	@Override
	protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
		BlockState disguise = disguiseAt(level, pos);

		if (disguise != null) {
			return disguise.getShadeBrightness(level, pos);
		}

		// A plain Ditto Block is clear plastic, which shades like glass.
		if (state.getValue(PLAIN)) {
			return 1.0F;
		}

		return super.getShadeBrightness(state, level, pos);
	}

	/**
	 * Whether the block blocks the view, used by smooth lighting and for the overlay you see with your
	 * head inside a block. Glass never does, so copies of it (and plain Ditto Blocks) don't either.
	 * Registered with {@code Properties#isViewBlocking} in {@link ModContent}.
	 */
	static boolean isViewBlocking(BlockState state, BlockGetter level, BlockPos pos, AABB box) {
		BlockState disguise = disguiseAt(level, pos);

		if (disguise != null) {
			return disguise.isViewBlocking(level, pos, box);
		}

		return state.getValue(OPAQUE);
	}

	/** Lets connected-texture mods see the copied block instead. */
	@Override
	public BlockState getAppearance(BlockState state, BlockAndLightGetter renderView, BlockPos pos, Direction side, @Nullable BlockState sourceState, @Nullable BlockPos sourcePos) {
		BlockState disguise = disguiseAt(renderView, pos);
		return disguise != null ? disguise : state;
	}

	/**
	 * Hides the faces of neighbouring blocks that the copied block would hide: a real glass block next to a
	 * copy of glass doesn't draw the face between them, so the two join up into one clear pane.
	 * (The copy's own faces are hidden by its model, see {@code DittoBlockStateModel}.)
	 */
	@Override
	public boolean hidesNeighborFace(BlockGetter level, BlockPos pos, BlockState state, BlockState neighborState, Direction dir) {
		BlockState disguise = disguiseAt(level, pos);

		if (disguise == null) {
			return false;
		}

		BlockState neighborLook = neighborState.is(this) ? disguiseAt(level, pos.relative(dir)) : neighborState;

		if (neighborLook == null || neighborLook.isAir()) {
			return false;
		}

		return !Block.shouldRenderFace(neighborLook, disguise, dir.getOpposite());
	}
}
