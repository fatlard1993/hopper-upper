package justfatlard.hopper_upper.quest;

import java.util.UUID;

import justfatlard.village_quests.quest.VillagerQuest;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * Goods kept on the floor, wanted higher up.
 *
 * <p>Hoppers go down, and there is no recipe or item to say one can be pointed up, so somebody with
 * a reason to want it asks. The reason is a chest or barrel of their own with things in it, and the
 * work is done when hoppers carry from that one into another above it.
 */
public class LiftToTheLoftQuest extends VillagerQuest {
	private static final String[] FARMER = {
		"The chickens keep getting into my %s! Would you put a chest up high, and a hopper that lifts everything into it?",
		"Everything I grow goes in that %s on the ground, and it's getting damp. Could you have it all lifted up to a chest above?"
	};
	private static final String[] LIBRARIAN = {
		"The children keep getting into my %s! Would you put a chest up high, and a hopper that lifts everything into it?",
		"My paper is getting damp, down in that %s. Could you have it all lifted up to a chest above?"
	};

	private final BlockPos store;
	private final String kind;
	private final String asked;

	public LiftToTheLoftQuest(String requesterName, UUID villagerUuid, BlockPos store, String kind, boolean farmer) {
		super(VillagerQuest.QuestType.CREATION, requesterName, villagerUuid, 6);
		this.store = store;
		this.kind = kind;
		String[] lines = farmer ? FARMER : LIBRARIAN;
		this.asked = lines[Math.floorMod(store.hashCode(), lines.length)].formatted(kind);
	}

	@Override
	public String getDescription() {
		return this.requesterName + ": \"" + this.asked + "\"";
	}

	@Override
	public String getObjective() {
		return "put a chest at least two blocks above the " + this.kind + " at x " + this.store.getX() + ", y " + this.store.getY() + ", z " + this.store.getZ()
			+ ", and fill the gap with hoppers that point up. To point one up, look up at the bottom of the chest and place it there";
	}

	@Override
	public boolean checkCompletion(ServerPlayer player) {
		return player.level() instanceof ServerLevel world && Lift.isLifted(world, this.store);
	}

	@Override
	public void onComplete(ServerPlayer player) {
		// It stays where it is. It is doing a job.
	}
}
