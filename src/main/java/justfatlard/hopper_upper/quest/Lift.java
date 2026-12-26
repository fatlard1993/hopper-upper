package justfatlard.hopper_upper.quest;

import java.util.List;
import java.util.Optional;

import justfatlard.hopper_upper.Main;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

/** Goods kept low down, and whether hoppers carry them to somewhere higher. */
public final class Lift {
	/** Near enough to a villager's bed or workplace to be what they keep their things in. */
	private static final int THEIRS = 5;
	private static final int TALLEST = 12;

	private Lift() {}

	/** A chest or barrel by one of these places with something in it, room above for a hopper and a chest, and nothing lifting from it yet. */
	public static Optional<BlockPos> wanted(ServerLevel level, List<BlockPos> places) {
		for (BlockPos place : places) {
			for (int x = place.getX() - THEIRS >> 4; x <= place.getX() + THEIRS >> 4; x++) {
				for (int z = place.getZ() - THEIRS >> 4; z <= place.getZ() + THEIRS >> 4; z++) {
					LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
					if (chunk == null) continue;
					for (BlockEntity kept : chunk.getBlockEntities().values()) {
						BlockPos at = kept.getBlockPos();
						if (at.distChessboard(place) <= THEIRS && holdsGoods(kept) && level.isEmptyBlock(at.above()) && level.isEmptyBlock(at.above(2))
							&& !isLifted(level, at)) return Optional.of(at.immutable());
					}
				}
			}
		}
		return Optional.empty();
	}

	/** Whether upward hoppers run from this chest or barrel, or its other half, up into another. */
	public static boolean isLifted(ServerLevel level, BlockPos from) {
		return List.of(from, from.north(), from.south(), from.east(), from.west()).stream().anyMatch(at -> isStore(level, at) && runsUpFrom(level, at));
	}

	private static boolean runsUpFrom(ServerLevel level, BlockPos from) {
		BlockPos at = from.above();
		int hoppers = 0;
		while (hoppers < TALLEST && level.isLoaded(at) && level.getBlockState(at).is(Main.UPWARD_HOPPER_BLOCK)) {
			at = at.above();
			hoppers++;
		}
		return hoppers > 0 && isStore(level, at);
	}

	private static boolean isStore(ServerLevel level, BlockPos at) {
		return level.isLoaded(at) && isStore(level.getBlockEntity(at));
	}

	private static boolean isStore(BlockEntity block) {
		return block instanceof ChestBlockEntity || block instanceof BarrelBlockEntity;
	}

	/** One nobody has opened yet is left alone: looking inside it would settle what is in it. */
	private static boolean holdsGoods(BlockEntity block) {
		return isStore(block) && block instanceof RandomizableContainerBlockEntity store && store.getLootTable() == null && !store.isEmpty();
	}
}
