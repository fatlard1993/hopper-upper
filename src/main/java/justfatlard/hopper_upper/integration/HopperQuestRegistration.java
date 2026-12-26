package justfatlard.hopper_upper.integration;

import java.util.List;
import java.util.Random;
import java.util.stream.Stream;
import justfatlard.hopper_upper.quest.Lift;
import justfatlard.hopper_upper.quest.LiftToTheLoftQuest;
import justfatlard.village_quests.api.QuestRegistry;
import justfatlard.village_quests.quest.VillagerQuest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;

/**
 * Asked by the people who store things, when they have things stored low down.
 *
 * <p>Names village-quests types directly, so it must only be loaded behind the
 * isModLoaded guard in the entry point.
 */
public final class HopperQuestRegistration {
	private HopperQuestRegistration() {}

	private static final float OFFER_CHANCE = 0.12F;

	public static void register() {
		QuestRegistry.registerProfessionQuest("farmer", (villager, name, standing, random) -> offer(villager, name, standing, random, true));
		QuestRegistry.registerProfessionQuest("librarian", (villager, name, standing, random) -> offer(villager, name, standing, random, false));
	}

	private static VillagerQuest offer(Villager villager, String villagerName, int reputation, Random random, boolean farmer) {
		if (reputation < 10) return null;
		if (random.nextFloat() > OFFER_CHANCE) return null;

		if (!(villager.level() instanceof ServerLevel level)) return null;
		List<BlockPos> theirs = Stream.of(MemoryModuleType.JOB_SITE, MemoryModuleType.HOME)
			.map(place -> villager.getBrain().getMemory(place).orElse(null))
			.filter(place -> place != null && place.dimension().equals(level.dimension()))
			.map(GlobalPos::pos).toList();
		return Lift.wanted(level, theirs)
			.map(store -> new LiftToTheLoftQuest(villagerName, villager.getUUID(), store,
				level.getBlockEntity(store) instanceof BarrelBlockEntity ? "barrel" : "chest", farmer))
			.orElse(null);
	}
}
