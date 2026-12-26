package justfatlard.hopper_upper.quest;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import justfatlard.hopper_upper.Main;
import justfatlard.village_quests.quest.VillagerQuest;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/**
 * Something that carries goods upward.
 *
 * <p>Hoppers go down. Everyone knows hoppers go down, which is exactly why
 * nobody ever tries to place one facing up, and why a mod that lets you do it
 * can sit installed for a year without being noticed. There is no recipe to
 * find and no item to hold: the discovery is entirely in where you point it.
 *
 * <p>So a farmer wants grain moved to a loft, which is the one problem a hopper
 * has never been able to solve, and the answer is the thing nobody tries.
 */
public class LiftToTheLoftQuest extends VillagerQuest {
	/** Cheap enough to run when a dialogue opens, wide enough to cover a barn. */
	private static final int SEARCH = 6;

	private final BlockPos near;

	public LiftToTheLoftQuest(String requesterName, UUID villagerUuid, BlockPos near) {
		super(VillagerQuest.QuestType.CREATION, requesterName, villagerUuid, 6);
		this.near = near.immutable();
	}

	@Override
	public String getDescription() {
		ThreadLocalRandom rng = ThreadLocalRandom.current();
		String[] lines = {
			this.requesterName + ": \"I carry my things up a ladder every day, and I'm tired of it! Would you build me a hopper that moves them upward?\"",
			this.requesterName + ": \"I've heard that a hopper can point upward. Would you build one near here, so I can see it?\"",
			this.requesterName + ": \"I want to send things up to a chest above me. Would you build me a hopper that goes up?\""
		};
		return lines[rng.nextInt(lines.length)];
	}

	@Override
	public String getObjective() {
		return "build a hopper that points up, within " + SEARCH + " blocks of " + this.requesterName
			+ ". Stand below a block, look up at the bottom of it, and place the hopper there";
	}

	@Override
	public boolean checkCompletion(ServerPlayer player) {
		if (!(player.level() instanceof ServerLevel world)) return false;
		if (liftBy(world, this.near)) return true;

		Entity asker = world.getEntity(this.villagerUuid);
		return asker != null && liftBy(world, asker.blockPosition());
	}

	private static boolean liftBy(ServerLevel world, BlockPos middle) {
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int dx = -SEARCH; dx <= SEARCH; dx++) {
			for (int dy = -SEARCH; dy <= SEARCH; dy++) {
				for (int dz = -SEARCH; dz <= SEARCH; dz++) {
					cursor.set(middle.getX() + dx, middle.getY() + dy, middle.getZ() + dz);
					if (!world.isLoaded(cursor)) continue;

					if (world.getBlockState(cursor).is(Main.UPWARD_HOPPER_BLOCK)) return true;
				}
			}
		}
		return false;
	}

	@Override
	public void onComplete(ServerPlayer player) {
		// It stays where it is. It is doing a job.
	}
}
