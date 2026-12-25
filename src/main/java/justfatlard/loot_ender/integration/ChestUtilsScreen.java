package justfatlard.loot_ender.integration;

import java.lang.reflect.Method;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;

/**
 * Shows a player's loot copy through chest-utils, when it is installed.
 *
 * <p>What that buys is the two buttons that suit a loot chest exactly: take the lot, or top up
 * the stacks already in your pack from it. Standing in front of a chest deciding which of forty
 * slots is worth a click is the least interesting part of finding one.
 *
 * <p>Reached by name rather than by importing it, so loot-ender neither compiles nor runs against
 * chest-utils: without it the lookup fails once, is remembered as absent, and every copy opens
 * the plain way it always did.
 */
public final class ChestUtilsScreen {
	private ChestUtilsScreen() {}

	private static final String CLASS = "justfatlard.chest_utils.screen.ChestScreens";

	/** Resolved on first use and then remembered, including the failure. */
	private static boolean looked = false;
	private static Method open = null;
	/** Whether {@link #open} takes the chest's place as well, for the pattern button. */
	private static boolean placed = false;

	/** @param pos where the copy's chest stands, or null with {@code level} for a chest minecart's */
	public static boolean show(ServerPlayer player, Container container, Component title, int rows,
			ServerLevel level, BlockPos pos) {
		Method method = resolve();
		if (method == null) return false;

		try {
			if (placed) method.invoke(null, player, container, title, rows, level, pos);
			else method.invoke(null, player, container, title, rows);
			return true;
		} catch (ReflectiveOperationException | RuntimeException e) {
			// Once is a mishap; every open after this one goes the plain way.
			open = null;
			return false;
		}
	}

	private static synchronized Method resolve() {
		if (looked) return open;
		looked = true;

		if (!FabricLoader.getInstance().isModLoaded("chest-utils")) return null;

		try {
			Class<?> screens = Class.forName(CLASS);
			try {
				open = screens.getMethod("openTakeOnly", ServerPlayer.class, Container.class, Component.class,
					int.class, ServerLevel.class, BlockPos.class);
				placed = true;
			} catch (NoSuchMethodException older) {
				open = screens.getMethod(
					"openTakeOnly", ServerPlayer.class, Container.class, Component.class, int.class);
			}
		} catch (ReflectiveOperationException e) {
			open = null;
		}
		return open;
	}
}
