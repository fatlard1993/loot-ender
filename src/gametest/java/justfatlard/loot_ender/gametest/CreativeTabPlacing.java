package justfatlard.loot_ender.gametest;

import justfatlard.loot_ender.LootEnderItems;
import justfatlard.loot_ender.Main;
import justfatlard.pandorical.gametest.CreativePlacing;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;

/** The lockpick sits in Tools and Utilities straight after the brush, in no tab of its own. */
public final class CreativeTabPlacing implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		Smoke.run(context, Main.MOD_ID, session -> CreativePlacing.check(session, Main.MOD_ID)
			.after(CreativeModeTabs.TOOLS_AND_UTILITIES, Items.BRUSH, LootEnderItems.LOCKPICK)
			.verify());
		System.out.println("[loot-ender test] PASSED CreativeTabPlacing");
	}
}
