package justfatlard.hopper_upper.gametest;

import justfatlard.hopper_upper.Main;
import justfatlard.pandorical.gametest.CreativePlacing;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;

/** The upward hopper sits in Redstone Blocks straight after vanilla's hopper, in no tab of its own. */
public final class CreativeTabPlacing implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		Smoke.run(context, Main.MOD_ID, session -> CreativePlacing.check(session, Main.MOD_ID)
			.after(CreativeModeTabs.REDSTONE_BLOCKS, Items.HOPPER, Main.UPWARD_HOPPER_ITEM)
			.verify());
		System.out.println("[hopper-upper test] PASSED CreativeTabPlacing");
	}
}
