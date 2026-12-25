package justfatlard.loot_ender.integration;

import java.lang.reflect.Method;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import justfatlard.loot_ender.LootMarks;
import justfatlard.loot_ender.Main;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;

/**
 * The paint and pattern Chest Utils keeps for a chest, so a loot chest can wear them under its clasp.
 *
 * <p>Reached by name, as {@link ChestUtilsScreen} is. All of it or none: a Chest Utils from before
 * it would leave these chests to us goes on drawing them itself, and reading its paint then would
 * only have the two mods overwrite each other.
 */
public final class ChestUtilsPaint {
	private ChestUtilsPaint() {}

	/** @param colour the dye's name, or null. @param pattern "auto", "christmas" or "normal" */
	public record Look(String colour, String pattern) {}

	private static final Look UNTOUCHED = new Look(null, "auto");

	private static Method get;
	private static Method colourAt;
	private static Method patternAt;

	/** Take over the drawing of loot chests, and hear when one is painted or given a pattern. */
	public static void register() {
		if (!FabricLoader.getInstance().isModLoaded("chest-utils")) return;
		try {
			Class<?> chests = Class.forName("justfatlard.chest_utils.block.DyedChests");
			Method leaveTo = chests.getMethod("leaveTo", BiPredicate.class, BiConsumer.class);
			colourAt = chests.getMethod("colourAt", BlockPos.class);
			patternAt = chests.getMethod("patternAt", BlockPos.class);
			Method found = chests.getMethod("get", ServerLevel.class);
			BiPredicate<ServerLevel, BlockPos> draws = LootMarks::draws;
			BiConsumer<ServerLevel, BlockPos> repainted = LootMarks::repainted;
			leaveTo.invoke(null, draws, repainted);
			get = found;
		} catch (ReflectiveOperationException older) {
			Main.LOGGER.warn("Chest Utils is older than 1.3.0, so loot chests do not keep paint or a pattern");
		}
	}

	public static Look at(ServerLevel level, BlockPos pos) {
		if (get == null) return UNTOUCHED;
		try {
			Object chests = get.invoke(null, level);
			return new Look((String) colourAt.invoke(chests, pos),
				((StringRepresentable) patternAt.invoke(chests, pos)).getSerializedName());
		} catch (ReflectiveOperationException | RuntimeException e) {
			Main.LOGGER.warn("Could not read a chest's paint from Chest Utils; loot chests go without it", e);
			get = null;
			return UNTOUCHED;
		}
	}
}
