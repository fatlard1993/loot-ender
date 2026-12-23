package justfatlard.loot_ender.gametest;

import justfatlard.loot_ender.LootEnderConfig;
import justfatlard.pandorical.gametest.Curios;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.trading.MerchantOffer;

import java.util.List;

/** A wandering trader's curio can be a few lockpicks, while there are locks to pick. */
public final class TraderCurio implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Smoke.full()) return;
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();
			String wrong = world.getServer().computeOnServer(s -> wrong(s.overworld(), world.getConnection().getServerPlayer().blockPosition()));
			if (!wrong.isEmpty()) throw new AssertionError(wrong);
		}
		System.out.println("[loot-ender test] PASSED TraderCurio");
	}

	private static String wrong(ServerLevel level, BlockPos at) {
		boolean was = LootEnderConfig.lockpicking();
		try {
			LootEnderConfig.setLockpicking(true);
			List<MerchantOffer> sold = Curios.offers(level, at, "loot-ender:curio", 1);
			if (sold.isEmpty()) return "a trader has no picks with lockpicking on";
			String gives = sold.getFirst().getResult().getCount() + " " + sold.getFirst().getResult().getItem();
			if (!gives.equals("3 loot-ender:lockpick")) return "a trader gives " + gives;
			LootEnderConfig.setLockpicking(false);
			return Curios.offers(level, at, "loot-ender:curio", 1).isEmpty() ? "" : "a trader sells picks with lockpicking off";
		} finally {
			LootEnderConfig.setLockpicking(was);
		}
	}
}
