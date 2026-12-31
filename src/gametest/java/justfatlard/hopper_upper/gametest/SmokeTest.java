package justfatlard.hopper_upper.gametest;

import java.util.ArrayList;
import java.util.List;
import justfatlard.hopper_upper.Main;
import justfatlard.hopper_upper.UpwardHopperBlockEntity;
import justfatlard.pandorical.gametest.CreativePlacing;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * This mod loads, its mixins bind, and a world comes up with it installed.
 *
 * <p>On a full run, a hopper is placed upward as a player places one: it will not go down inside a
 * cow standing where it would go, and a hopper named at an anvil keeps its name on the block and
 * again in the hopper it drops when broken.
 */
public final class SmokeTest implements FabricClientGameTest {

	@Override
	public void runTest(ClientGameTestContext context) {
		List<String> failures = new ArrayList<>();
		Smoke.run(context, "hopper-upper-justfatlard", session -> {
			CreativePlacing.check(session, Main.MOD_ID)
				.after(CreativeModeTabs.REDSTONE_BLOCKS, Items.HOPPER, Main.UPWARD_HOPPER_ITEM)
				.verify();
			session.onServer(server -> {
				ServerLevel level = server.overworld();
				ServerPlayer player = session.player();
				BlockPos base = player.blockPosition().offset(3, 0, 0);
				BlockPos at = base.above();
				BlockPos ceiling = at.above();
				level.setBlockAndUpdate(base.below(), Blocks.STONE.defaultBlockState());
				level.setBlockAndUpdate(base, Blocks.AIR.defaultBlockState());
				level.setBlockAndUpdate(at, Blocks.AIR.defaultBlockState());
				level.setBlockAndUpdate(ceiling, Blocks.STONE.defaultBlockState());

				// A cow stands where the hopper would hang from the ceiling.
				Entity cow = EntityTypes.COW.create(level, EntitySpawnReason.COMMAND);
				cow.setPos(base.getX() + 0.5, base.getY(), base.getZ() + 0.5);
				level.addFreshEntity(cow);
				ItemStack hoppers = new ItemStack(Items.HOPPER, 4);
				player.setItemInHand(InteractionHand.MAIN_HAND, hoppers);
				placeUnder(player, level, hoppers, ceiling);
				if (level.getBlockState(at).is(Main.UPWARD_HOPPER_BLOCK)) failures.add("an upward hopper was placed inside a cow");
				cow.discard();

				// Named, and nothing in the way.
				hoppers.set(DataComponents.CUSTOM_NAME, Component.literal("Lift"));
				placeUnder(player, level, hoppers, ceiling);
				if (!level.getBlockState(at).is(Main.UPWARD_HOPPER_BLOCK)) {
					failures.add("an upward hopper with nothing in its way was not placed");
					return;
				}
				if (!(level.getBlockEntity(at) instanceof UpwardHopperBlockEntity hopper)
						|| hopper.getCustomName() == null || !"Lift".equals(hopper.getCustomName().getString())) {
					failures.add("a named hopper placed upward lost its name");
				}

				level.destroyBlock(at, true);
				boolean keptName = level.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(2)).stream()
					.map(ItemEntity::getItem)
					.anyMatch(drop -> drop.is(Items.HOPPER) && drop.get(DataComponents.CUSTOM_NAME) != null
						&& "Lift".equals(drop.get(DataComponents.CUSTOM_NAME).getString()));
				if (!keptName) failures.add("a named upward hopper broken dropped a hopper without its name");
			});
		});
		if (!failures.isEmpty()) throw new AssertionError(String.join("; ", failures));
	}

	/** Use the stack on the underside of a block, as a player looking up at it does. */
	private static void placeUnder(ServerPlayer player, ServerLevel level, ItemStack stack, BlockPos ceiling) {
		player.gameMode.useItemOn(player, level, stack, InteractionHand.MAIN_HAND,
			new BlockHitResult(Vec3.atCenterOf(ceiling).add(0, -0.5, 0), Direction.DOWN, ceiling, false));
	}
}
