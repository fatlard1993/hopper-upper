package justfatlard.hopper_upper.gametest;

import java.util.List;
import java.util.Optional;

import justfatlard.hopper_upper.Main;
import justfatlard.hopper_upper.quest.Lift;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

/** A lift is wanted only from a store with goods in it, and only one that carries them into another store is a lift. */
public final class LiftsWantedForGoods implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		Smoke.run(context, Main.MOD_ID, session -> {
			BlockPos[] at = new BlockPos[1];
			session.onServer(server -> {
				ServerLevel level = session.player().level();
				BlockPos store = at[0] = session.player().blockPosition().offset(3, 0, 3);
				List<BlockPos> work = List.of(store.offset(-2, 0, 1));
				for (int up = 0; up < 5; up++) level.setBlockAndUpdate(store.above(up), Blocks.AIR.defaultBlockState());

				check(Lift.wanted(level, work).isEmpty(), "a lift was wanted with nothing to lift");
				level.setBlockAndUpdate(store, Blocks.BARREL.defaultBlockState());
				check(Lift.wanted(level, work).isEmpty(), "a lift was wanted from an empty barrel");
				((Container) level.getBlockEntity(store)).setItem(0, new ItemStack(Items.WHEAT, 3));
				check(Lift.wanted(level, work).equals(Optional.of(store)), "no lift was wanted from a barrel of wheat");
				check(Lift.wanted(level, List.of(store.offset(9, 0, 0))).isEmpty(), "a lift was wanted from a barrel that is not theirs");

				level.setBlockAndUpdate(store.above(3), Main.UPWARD_HOPPER_BLOCK.defaultBlockState());
				check(!Lift.isLifted(level, store), "a hopper joined to nothing counted");
				level.setBlockAndUpdate(store.above(3), Blocks.CHEST.defaultBlockState());
				level.setBlockAndUpdate(store.above(2), Main.UPWARD_HOPPER_BLOCK.defaultBlockState());
				check(!Lift.isLifted(level, store), "a hopper short of the barrel counted");
				level.setBlockAndUpdate(store.above(), Main.UPWARD_HOPPER_BLOCK.defaultBlockState());
				check(Lift.isLifted(level, store), "barrel, hoppers and chest did not count");
				check(Lift.wanted(level, work).isEmpty(), "a second lift was wanted from the same barrel");
			});
			session.waitTicks(120);
			session.onServer(server -> {
				Container chest = (Container) session.player().level().getBlockEntity(at[0].above(3));
				check(chest.countItem(Items.WHEAT) == 3, "what counted as a lift carried " + chest.countItem(Items.WHEAT) + " wheat of 3");
				for (int up = 0; up < 5; up++) session.player().level().setBlockAndUpdate(at[0].above(up), Blocks.AIR.defaultBlockState());

				// Under a chest that still has its loot to roll: with Loot Ender it always will, and shuts hoppers out.
				ServerLevel level = session.player().level();
				level.setBlockAndUpdate(at[0].above(2), Blocks.CHEST.defaultBlockState());
				((RandomizableContainer) level.getBlockEntity(at[0].above(2))).setLootTable(BuiltInLootTables.SIMPLE_DUNGEON, 1);
				level.setBlockAndUpdate(at[0].above(), Main.UPWARD_HOPPER_BLOCK.defaultBlockState());
				((Container) level.getBlockEntity(at[0].above())).setItem(0, new ItemStack(Items.WHEAT, 3));
			});
			session.waitTicks(60);
			session.onServer(server -> {
				ServerLevel level = session.player().level();
				RandomizableContainer chest = (RandomizableContainer) level.getBlockEntity(at[0].above(2));
				boolean shut = chest.getLootTable() != null;
				System.out.println("[hopper-upper test] a loot chest above an upward hopper " + (shut ? "kept its loot" : "rolled its loot"));
				check(shut == FabricLoader.getInstance().isModLoaded("loot-ender"), "the loot chest was not as Loot Ender or the game would have it");
				check(!shut || ((Container) level.getBlockEntity(at[0].above())).countItem(Items.WHEAT) == 3, "wheat was lifted into a loot chest that shuts hoppers out");
				for (int up = 0; up < 5; up++) level.setBlockAndUpdate(at[0].above(up), Blocks.AIR.defaultBlockState());
			});
		});
		System.out.println("[hopper-upper test] PASSED LiftsWantedForGoods");
	}

	private static void check(boolean holds, String otherwise) {
		if (!holds) throw new AssertionError(otherwise);
	}
}
