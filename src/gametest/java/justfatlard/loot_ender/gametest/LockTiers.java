package justfatlard.loot_ender.gametest;

import justfatlard.loot_ender.lock.LockTier;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/** A suite mod's table is named by its whole id, so another mod's table of the same path stays simple. */
public final class LockTiers implements FabricClientGameTest {

	@Override
	public void runTest(ClientGameTestContext context) {
		expect("minecraft:chests/desert_pyramid", LockTier.INTRICATE);
		expect("blocked-oases-justfatlard:chests/oasis_vault", LockTier.INTRICATE);
		expect("somebody-else:chests/oasis_vault", LockTier.SIMPLE);
	}

	private static void expect(String table, LockTier tier) {
		LockTier found = LockTier.of(ResourceKey.create(Registries.LOOT_TABLE, Identifier.parse(table)));
		if (found != tier) throw new AssertionError(table + " is " + found + ", not " + tier);
	}
}
