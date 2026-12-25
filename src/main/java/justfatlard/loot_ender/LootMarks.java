package justfatlard.loot_ender;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import justfatlard.loot_ender.integration.ChestUtilsPaint;
import justfatlard.pandorical.api.PandoricalApi;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.SpecialDates;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * Shows a player which loot they have already taken.
 *
 * <p>This is the one thing the mod has to say out loud, and it says only that.
 * An unopened loot chest looks exactly like any other chest, because as far as
 * the player needs to care it is one: walk up and open it. What vanilla cannot
 * tell you, once loot is per player, is that you personally have nothing left
 * here, and that is what the mark is for.
 *
 * <p>Drawn by Pandorical, from textures this mod ships and Pandorical syncs to the client. A
 * client without Pandorical sees ordinary chests everywhere and loses nothing but the reminder.
 *
 * <p>A client draws one texture to a chest, so a clasp comes with the whole chest behind it: plain
 * wood, vanilla's Christmas wrapping, or the paint and pattern Chest Utils keeps for that chest.
 */
public final class LootMarks {
	private LootMarks() {}

	/** The clasp gone dark: this one has nothing left for you. */
	private static final String LOOTED = "looted";

	/** The clasp in gold: a loot chest you have not been into. */
	private static final String SEALED = "sealed";

	/** Every texture this mod draws a chest with. */
	private static final List<Identifier> TEXTURES = new ArrayList<>();

	static {
		List<String> paints = new ArrayList<>();
		paints.add(null);
		for (DyeColor dye : DyeColor.values()) paints.add(dye.getName());
		for (String paint : paints) {
			for (boolean wrapped : new boolean[] {false, true}) {
				TEXTURES.add(texture(paint, wrapped, false));
				TEXTURES.add(texture(paint, wrapped, true));
			}
		}
	}

	private static boolean christmas;

	/** @param paint the dye's name, or null for a chest nobody has painted */
	private static Identifier texture(String paint, boolean wrapped, boolean spent) {
		return Identifier.fromNamespaceAndPath(Main.MOD_ID, "entity/chest/" + (paint == null ? "" : paint + "_")
			+ (wrapped ? "christmas_" : "") + (spent ? LOOTED : SEALED));
	}

	private static Identifier texture(ServerLevel level, BlockPos pos, boolean spent) {
		ChestUtilsPaint.Look look = ChestUtilsPaint.at(level, pos);
		boolean wrapped = switch (look.pattern()) {
			case "christmas" -> true;
			case "normal" -> false;
			default -> christmas;
		};
		return texture(look.colour(), wrapped, spent);
	}

	/** Wrap or unwrap every loot chest left to the date, on the days vanilla does its own. */
	public static void keepSeason(MinecraftServer server) {
		boolean today = SpecialDates.isExtendedChristmas();
		if (today != christmas) dress(server, today);
	}

	public static void dress(MinecraftServer server, boolean forChristmas) {
		christmas = forChristmas;
		for (ServerPlayer player : server.getPlayerList().getPlayers()) restate(player);
	}

	/**
	 * State every mark in full, for a client that remembers nothing or remembers it wrong.
	 *
	 * <p>One call per texture, the empty ones too: a client keeps this world's marks while its
	 * player is in another, and only an empty replacement clears one that has since gone.
	 */
	public static void restate(ServerPlayer player) {
		ServerLevel level = player.level();
		Map<Identifier, List<BlockPos>> byTexture = new LinkedHashMap<>();
		for (Identifier texture : TEXTURES) byTexture.put(texture, new ArrayList<>());
		sort(level, LootVault.get(level).spentFor(player.getUUID()), true, byTexture);
		sort(level, LootIndex.carriedSpentFor(level, player), true, byTexture);
		sort(level, LootIndex.unopenedFor(level, player), false, byTexture);
		byTexture.forEach((texture, chests) -> PandoricalApi.chestOverlays().replace(player, texture, chests));
	}

	private static void sort(ServerLevel level, List<BlockPos> chests, boolean spent,
			Map<Identifier, List<BlockPos>> byTexture) {
		for (BlockPos pos : chests) {
			byTexture.computeIfAbsent(texture(level, pos, spent), key -> new ArrayList<>()).add(pos);
		}
	}

	/** Move one chest between the two marks as the player's copy empties or fills again. */
	public static void refresh(ServerPlayer player, BlockPos pos, boolean spent) {
		PandoricalApi.chestOverlays().add(player, texture(player.level(), pos, spent), List.of(pos));
	}

	/**
	 * Newly loaded loot chests, each to the clasp that fits this player.
	 *
	 * <p>Both marks, not just the gold one. A chunk that unloads takes its marks with it, so a
	 * chest the player had already emptied came back wearing no clasp at all - which is exactly
	 * how an ordinary chest looks, and so read as a chest still worth opening.
	 */
	public static void noticed(ServerPlayer player, List<BlockPos> spent, List<BlockPos> unspent) {
		Map<Identifier, List<BlockPos>> byTexture = new LinkedHashMap<>();
		sort(player.level(), spent, true, byTexture);
		sort(player.level(), unspent, false, byTexture);
		byTexture.forEach((texture, chests) -> PandoricalApi.chestOverlays().add(player, texture, chests));
	}

	/**
	 * Whether the chest here is a loot chest, and so this mod's to draw rather than Chest Utils'.
	 * One in a loaded chunk is looked at, since it may have been carried here or away since its
	 * chunk arrived; of any other the index is asked, because looking would load the chunk.
	 */
	public static boolean draws(ServerLevel level, BlockPos pos) {
		LevelChunk chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
		if (chunk != null) LootIndex.look(level, pos, chunk.getBlockEntity(pos));
		return LootIndex.knows(level, pos);
	}

	/** The paint or pattern of a loot chest has changed: show everybody here, each with their own clasp. */
	public static void repainted(ServerLevel level, BlockPos pos) {
		for (ServerPlayer player : level.players()) refresh(player, pos, LootIndex.isSpent(level, player, pos));
	}

	/** A chest that has stopped being one. */
	public static void gone(ServerPlayer player, BlockPos pos) {
		PandoricalApi.chestOverlays().remove(player, List.of(pos));
	}
}
