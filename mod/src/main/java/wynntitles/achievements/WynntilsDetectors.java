package wynntitles.achievements;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.wynntils.core.components.Models;
import com.wynntils.core.text.StyledText;
import com.wynntils.handlers.chat.event.ChatMessageEvent;
import com.wynntils.handlers.chat.type.RecipientType;
import com.wynntils.handlers.scoreboard.event.ScoreboardUpdatedEvent;
import com.wynntils.models.activities.discoveries.DiscoveryInfo;
import com.wynntils.models.activities.event.AnnihilationEvent;
import com.wynntils.models.activities.type.DiscoveryType;
import com.wynntils.models.character.type.CharacterGamemode;
import com.wynntils.models.character.type.ClassType;
import com.wynntils.models.guild.type.GuildRank;
import com.wynntils.models.items.properties.GearTierItemProperty;
import com.wynntils.models.items.properties.GearTypeItemProperty;
import com.wynntils.models.items.properties.ShinyItemProperty;
import com.wynntils.models.players.type.PartyMember;
import com.wynntils.models.players.type.wynnplayer.CharacterData;
import com.wynntils.models.players.type.wynnplayer.ContentCompletedData;
import com.wynntils.models.players.type.wynnplayer.GlobalData;
import com.wynntils.models.players.type.wynnplayer.PlayerGuildInfo;
import com.wynntils.models.players.type.wynnplayer.WynnPlayerInfo;
import com.wynntils.models.profession.type.ProfessionType;
import com.wynntils.models.raid.event.RaidEndedEvent;
import com.wynntils.models.territories.profile.TerritoryProfile;
import com.wynntils.services.leaderboard.type.LeaderboardType;
import com.wynntils.utils.mc.McUtils;
import com.wynntils.utils.wynn.WynnUtils;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.ToLongFunction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import wynntitles.WynnTitles;
import wynntitles.catalog.Catalog.Trigger;
import wynntitles.mc.Mc;

/**
 * Detectors for every trigger type in the catalog, built on Wynntils models.
 * A catalog entry this mod cannot check is skipped, and the achievements
 * screen asks the player to update.
 */
public final class WynntilsDetectors {
	private static final PlayerProfile PROFILE = new PlayerProfile();
	private static final RaidDetector RAIDS = new RaidDetector();
	private static final LastStandDetector LAST_STAND = new LastStandDetector();
	private static final WorldEventDetector WORLD_EVENTS = new WorldEventDetector();
	private static final LiveCompletions LIVE = new LiveCompletions();
	/** Set by create, for rescanDiscoveries. */
	private static volatile DiscoveryScans discoveryScans;
	/** Set by create, for discoveries seen in chat. */
	private static volatile VisitedTerritories visitedTerritories;

	private WynntilsDetectors() {}

	/** Objects that listen for Wynntils events; register them once Wynntils has started. */
	public static List<Object> eventListeners() {
		return List.of(RAIDS, LAST_STAND, WORLD_EVENTS, new CompletionChat());
	}

	/** Only INFO counts: it is the channel Wynncraft uses for these, and players cannot type in it. */
	private static final class CompletionChat {
		@SubscribeEvent
		public void onChat(ChatMessageEvent.Match event) {
			if (event.getRecipientType() == RecipientType.INFO) {
				String text = event.getMessage().getString();
				LIVE.onMessage(text, System.currentTimeMillis());
				discoveryFound(LiveCompletions.discovery(text));
			}
		}
	}

	/** Counts a place named by a discovery message for the character being played. */
	private static void discoveryFound(String place) {
		String character = TerritorySetDetector.character();
		VisitedTerritories visited = visitedTerritories;
		DiscoveryScans scans = discoveryScans;
		if (place == null || character == null || visited == null || scans == null) {
			return;
		}
		visited.add(character, place);
		scans.discoveryFound(character, VisitedTerritories.key(place));
	}

	/**
	 * Scans the current character's Content Book again the next time a place set
	 * is checked. False when no character is being played.
	 */
	public static boolean rescanDiscoveries() {
		String character = TerritorySetDetector.character();
		DiscoveryScans scans = discoveryScans;
		if (character == null || scans == null) {
			return false;
		}
		scans.requestScan(character);
		return true;
	}

	/**
	 * Each character's visited places for territorySet triggers are kept in
	 * visitedFile, and when it was last scanned in a file beside it.
	 */
	public static Map<String, Detector> create(Path visitedFile) {
		Map<String, Detector> detectors = new HashMap<>();
		detectors.put("combatLevel", detector(WynntilsDetectors::combatLevel, WynntilsDetectors::combatLevelProgress));
		detectors.put("combatLevelAnyClass",
				detector(WynntilsDetectors::combatLevelAnyClass, WynntilsDetectors::combatLevelAnyClassProgress));
		detectors.put("totalProfessionLevel",
				detector(WynntilsDetectors::totalProfessionLevel, WynntilsDetectors::totalProfessionLevelProgress));
		detectors.put("professionLevel", new ProfessionLevelDetector());
		detectors.put("professionLevelAll", new ProfessionLevelDetector());
		detectors.put("location", WynntilsDetectors::location);
		VisitedTerritories visited = new VisitedTerritories(visitedFile);
		visitedTerritories = visited;
		DiscoveryScans scans = new DiscoveryScans(visitedFile.resolveSibling("discovery-scans.json"));
		discoveryScans = scans;
		ContentBookFilter filter = new ContentBookFilter(scans);
		detectors.put("territorySet", new TerritorySetDetector(visited, false, scans, filter));
		detectors.put("territoryAny", new TerritorySetDetector(visited, true, scans, filter));
		detectors.put("coordinates", trigger -> nearby(trigger, new JsonObject()));
		detectors.put("itemAtLocation", WynntilsDetectors::itemAtLocation);
		detectors.put("inventoryItem", detector(WynntilsDetectors::inventoryItem, WynntilsDetectors::inventoryItemProgress));
		detectors.put("itemSet", detector(WynntilsDetectors::itemSet, WynntilsDetectors::itemSetProgress));
		detectors.put("itemRarityCount",
				detector(WynntilsDetectors::itemRarityCount, WynntilsDetectors::itemRarityCountProgress));
		detectors.put("shinyItem", detector(WynntilsDetectors::shinyItem, WynntilsDetectors::shinyItemProgress));
		detectors.put("statistic", new StatisticDetector());
		detectors.put("quest", new QuestDetector());
		detectors.put("raid", RAIDS);
		detectors.put("raidLastStanding", LAST_STAND);
		detectors.put("worldEvent", WORLD_EVENTS);
		detectors.put("dungeon", detector(WynntilsDetectors::dungeon, WynntilsDetectors::dungeonProgress));
		detectors.put("dungeonSet", detector(WynntilsDetectors::dungeonSet, WynntilsDetectors::dungeonSetProgress));
		detectors.put("characterRoster",
				detector(WynntilsDetectors::characterRoster, WynntilsDetectors::characterRosterProgress));
		detectors.put("gamemodeLevel", detector(WynntilsDetectors::gamemodeLevel, WynntilsDetectors::gamemodeLevelProgress));
		detectors.put("playtime", detector(WynntilsDetectors::playtime, WynntilsDetectors::playtimeProgress));
		detectors.put("accountAge", detector(WynntilsDetectors::accountAge, WynntilsDetectors::accountAgeProgress));
		detectors.put("guild", new GuildDetector());
		detectors.put("leaderboard", detector(WynntilsDetectors::leaderboard, WynntilsDetectors::leaderboardProgress));
		return detectors;
	}

	/** A detector from a check and its progress line. */
	private static Detector detector(Detector check, Function<Trigger, String> progress) {
		return new Detector() {
			@Override
			public JsonObject check(Trigger trigger) {
				return check.check(trigger);
			}

			@Override
			public String progress(Trigger trigger) {
				return progress.apply(trigger);
			}
		};
	}

	/**
	 * "37 / 100 levels", the current value capped at the target since a met
	 * trigger may not have been claimed yet. Null for a target of 1, which has
	 * nothing to count.
	 */
	private static String count(long current, long target, String unit) {
		if (target <= 1) {
			return null;
		}
		return String.format(Locale.ROOT, "%,d / %,d %s", Math.min(current, target), target, unit);
	}

	private static JsonObject combatLevel(Trigger trigger) {
		if (!Models.Character.hasCharacter()) {
			return null;
		}
		String className = Models.Character.getClassType().getName();
		int level = Models.CombatXp.getCombatLevel().current();
		if (!className.equalsIgnoreCase(trigger.className()) || level < trigger.level()) {
			return null;
		}
		JsonObject evidence = new JsonObject();
		evidence.addProperty("className", className);
		evidence.addProperty("level", level);
		return evidence;
	}

	private static JsonObject combatLevelAnyClass(Trigger trigger) {
		if (!Models.Character.hasCharacter()) {
			return null;
		}
		int level = Models.CombatXp.getCombatLevel().current();
		if (level < trigger.level()) {
			return null;
		}
		JsonObject evidence = new JsonObject();
		evidence.addProperty("className", Models.Character.getClassType().getName());
		evidence.addProperty("level", level);
		return evidence;
	}

	/**
	 * The best character of the class: the one being played, or any other from
	 * the API profile. Claiming still needs the class's character to be played.
	 */
	private static String combatLevelProgress(Trigger trigger) {
		boolean playing = Models.Character.hasCharacter()
				&& Models.Character.getClassType().getName().equalsIgnoreCase(trigger.className());
		if (!playing && PROFILE.get() == null) {
			return null;
		}
		int best = characters().stream()
				.filter(c -> c.classType().getName().equalsIgnoreCase(trigger.className()))
				.mapToInt(CharacterData::level)
				.max()
				.orElse(0);
		if (playing) {
			best = Math.max(best, Models.CombatXp.getCombatLevel().current());
		}
		return count(best, trigger.level(), "levels");
	}

	private static String combatLevelAnyClassProgress(Trigger trigger) {
		if (!Models.Character.hasCharacter()) {
			return null;
		}
		return count(Models.CombatXp.getCombatLevel().current(), trigger.level(), "levels");
	}

	private static int totalProfessionLevelNow() {
		int total = 0;
		for (ProfessionType type : ProfessionType.values()) {
			total += Models.Profession.getLevel(type);
		}
		return total;
	}

	private static String totalProfessionLevelProgress(Trigger trigger) {
		if (!Models.Character.hasCharacter()) {
			return null;
		}
		return count(totalProfessionLevelNow(), trigger.level(), "total profession levels");
	}

	private static JsonObject totalProfessionLevel(Trigger trigger) {
		if (!Models.Character.hasCharacter()) {
			return null;
		}
		int total = totalProfessionLevelNow();
		if (total < trigger.level()) {
			return null;
		}
		JsonObject evidence = new JsonObject();
		evidence.addProperty("totalLevel", total);
		return evidence;
	}

	/** One profession (professionName) or every listed one (professionNames) at the level, on this character. */
	private static final class ProfessionLevelDetector implements Detector {
		@Override
		public boolean supports(Trigger trigger) {
			return professions(trigger) != null;
		}

		@Override
		public JsonObject check(Trigger trigger) {
			List<ProfessionType> types = professions(trigger);
			if (types == null || !Models.Character.hasCharacter()) {
				return null;
			}
			JsonObject evidence = new JsonObject();
			for (ProfessionType type : types) {
				int level = Models.Profession.getLevel(type);
				if (level < trigger.level()) {
					return null;
				}
				evidence.addProperty(type.getDisplayName(), level);
			}
			return evidence;
		}

		@Override
		public String progress(Trigger trigger) {
			List<ProfessionType> types = professions(trigger);
			if (types == null || !Models.Character.hasCharacter()) {
				return null;
			}
			if (types.size() == 1) {
				return count(Models.Profession.getLevel(types.get(0)), trigger.level(), "levels");
			}
			long done = types.stream().filter(type -> Models.Profession.getLevel(type) >= trigger.level()).count();
			return count(done, types.size(), "professions at level " + trigger.level());
		}

		private static List<ProfessionType> professions(Trigger trigger) {
			List<String> names = trigger.professionNames() != null
					? trigger.professionNames()
					: trigger.professionName() == null ? List.of() : List.of(trigger.professionName());
			List<ProfessionType> types = new ArrayList<>();
			for (String name : names) {
				try {
					types.add(ProfessionType.fromString(name));
				} catch (IllegalArgumentException e) {
					return null;
				}
			}
			return types.isEmpty() ? null : types;
		}
	}

	private static TerritoryProfile territory() {
		if (Mc.client().player == null) {
			return null;
		}
		return Models.Territory.getTerritoryProfileForPosition(Mc.client().player.position());
	}

	private static JsonObject location(Trigger trigger) {
		TerritoryProfile territory = territory();
		if (territory == null
				|| !(territory.getName().equalsIgnoreCase(trigger.territoryName())
						|| territory.getFriendlyName().equalsIgnoreCase(trigger.territoryName()))) {
			return null;
		}
		Vec3 pos = Mc.client().player.position();
		JsonObject evidence = new JsonObject();
		evidence.addProperty("territory", territory.getName());
		evidence.addProperty("x", (int) pos.x);
		evidence.addProperty("y", (int) pos.y);
		evidence.addProperty("z", (int) pos.z);
		return evidence;
	}

	/**
	 * Every listed place visited on one character. Places come from the Content
	 * Book's world and secret discoveries, which Wynntils only reads when asked,
	 * so this asks once per character and keeps what it found, and only while a
	 * set is locked. After that, discoveries count straight away from Wynncraft's
	 * chat message. It asks again on a launch where the Wynncraft API counts a
	 * different number of discoveries than the scan and the messages since add up
	 * to, which catches play without the mod, or after /titles rescan.
	 * Territories also count from
	 * where the character stands, so territorial discoveries, the longest of the
	 * three filters, are not scanned.
	 */
	private static final class TerritorySetDetector implements Detector {
		private final VisitedTerritories visited;
		/** Whether one listed place is enough, rather than all of them. */
		private final boolean any;
		/** Shared by both detectors, so one launch does not scan for each. */
		private final DiscoveryScans scans;
		private final ContentBookFilter filter;

		TerritorySetDetector(VisitedTerritories visited, boolean any, DiscoveryScans scans, ContentBookFilter filter) {
			this.visited = visited;
			this.any = any;
			this.scans = scans;
			this.filter = filter;
		}

		@Override
		public JsonObject check(Trigger trigger) {
			String character = character();
			if (character == null) {
				return null;
			}
			scanDiscoveries(character);
			Set<String> discovered = discovered();
			visited.addAll(character, discovered);
			TerritoryProfile territory = territory();
			if (territory != null) {
				visited.add(character, territory.getName());
			}
			boolean met = any
					? trigger.territoryNames().stream().anyMatch(name -> visited.contains(character, name))
					: trigger.territoryNames().stream().allMatch(name -> visited.contains(character, name));
			if (!met) {
				return null;
			}
			long inContentBook = trigger.territoryNames().stream()
					.filter(name -> discovered.contains(VisitedTerritories.key(name)))
					.count();
			JsonObject evidence = new JsonObject();
			evidence.addProperty("character", character);
			evidence.addProperty("territories", trigger.territoryNames().size());
			evidence.addProperty("inContentBook", inContentBook);
			return evidence;
		}

		@Override
		public String progress(Trigger trigger) {
			String character = character();
			if (character == null || any) {
				return null;
			}
			long done = trigger.territoryNames().stream().filter(name -> visited.contains(character, name)).count();
			return count(done, trigger.territoryNames().size(), "places visited");
		}

		/** The current character's Wynntils ID; null until the game has reported one, when it reads "-". */
		private static String character() {
			if (!Models.WorldState.onWorld() || !Models.Character.hasCharacter()) {
				return null;
			}
			String id = Models.Character.getId();
			return "-".equals(id) ? null : id;
		}

		/** A failed scan leaves nothing to read, so that is what is retried; a query fails if a menu is open. */
		private void scanDiscoveries(String character) {
			if (Mc.screen() != null) {
				return;
			}
			long now = System.currentTimeMillis();
			boolean hasResults = Models.Discovery.getAllDiscoveriesForType(DiscoveryType.WORLD).findAny().isPresent();
			Integer apiCount = apiDiscoveries(character);
			if (scans.scanDue(character, now, hasResults, apiCount)) {
				WynnTitles.LOGGER.info("Scanning the Content Book for character {}, API discoveries {}",
						character, apiCount);
				filter.save();
				// Secret and world discoveries, not territorial.
				Models.Discovery.reloadDiscoveries(true, true, false);
				filter.restore();
			} else if (scans.restoreDue(now)) {
				filter.restore();
			}
		}

		/**
		 * The character's discovery count from the Wynncraft API, whose character
		 * UUIDs start with the Wynntils ID. Null until the profile arrives, and
		 * when the player hides it.
		 */
		private static Integer apiDiscoveries(String character) {
			WynnPlayerInfo info = PROFILE.get();
			if (info == null) {
				return null;
			}
			for (Map.Entry<UUID, CharacterData> entry : info.characters().entrySet()) {
				if (entry.getKey().toString().startsWith(character)) {
					return entry.getValue().discoveries().orElse(null);
				}
			}
			return null;
		}

		/** Discovered places on the current character, as VisitedTerritories keys. Empty until a scan finishes. */
		private static Set<String> discovered() {
			Set<String> names = new HashSet<>();
			for (DiscoveryType type : DiscoveryType.values()) {
				Models.Discovery.getAllDiscoveriesForType(type)
						.filter(DiscoveryInfo::discovered)
						.forEach(discovery -> names.add(VisitedTerritories.key(discovery.name())));
			}
			return names;
		}
	}

	/** Adds the player's position to evidence if they are within the trigger's circle, otherwise null. */
	private static JsonObject nearby(Trigger trigger, JsonObject evidence) {
		if (Mc.client().player == null) {
			return null;
		}
		Vec3 pos = Mc.client().player.position();
		double dx = pos.x - trigger.x();
		double dz = pos.z - trigger.z();
		if (dx * dx + dz * dz > (double) trigger.radius() * trigger.radius()) {
			return null;
		}
		evidence.addProperty("x", (int) pos.x);
		evidence.addProperty("y", (int) pos.y);
		evidence.addProperty("z", (int) pos.z);
		return evidence;
	}

	private static JsonObject itemAtLocation(Trigger trigger) {
		if (!Models.Character.hasCharacter() || carriedAmount(trigger) < 1) {
			return null;
		}
		JsonObject evidence = new JsonObject();
		evidence.addProperty("item", trigger.itemName());
		return nearby(trigger, evidence);
	}

	/**
	 * How many of the trigger's item are carried or worn. Ingredient names end in
	 * their star tier, which getAmountInInventory's name ending never matches, so
	 * they are counted by Wynntils' ingredient name. A rarity narrows the match:
	 * "Idol" alone also ends the False Idol helmet.
	 */
	private static int carriedAmount(Trigger trigger) {
		if (trigger.rarity() == null) {
			return Math.max(Models.Inventory.getAmountInInventory(trigger.itemName()),
					Models.Inventory.getIngredientAmountInInventory(trigger.itemName()));
		}
		int amount = 0;
		for (ItemStack stack : Mc.inventory()) {
			if (!stack.isEmpty() && hasRarity(stack, trigger.rarity()) && carriedName(stack).endsWith(trigger.itemName())) {
				amount += stack.getCount();
			}
		}
		return amount;
	}

	private static JsonObject inventoryItem(Trigger trigger) {
		if (!Models.Character.hasCharacter()) {
			return null;
		}
		int amount = carriedAmount(trigger);
		if (amount < trigger.amount()) {
			return null;
		}
		JsonObject evidence = new JsonObject();
		evidence.addProperty("amount", amount);
		return evidence;
	}

	private static String inventoryItemProgress(Trigger trigger) {
		if (!Models.Character.hasCharacter()) {
			return null;
		}
		return count(carriedAmount(trigger), trigger.amount(), "carried");
	}

	/** An item's name the way Wynntils matches it in getAmountInInventory. */
	private static String carriedName(ItemStack stack) {
		String name = StyledText.fromComponent(stack.getHoverName()).getNormalized().trim().getString();
		return WynnUtils.stripItemNameMarkers(name, false);
	}

	/** Every carried item's name, worn items included. */
	private static List<String> carriedNames() {
		List<String> names = new ArrayList<>();
		for (ItemStack stack : Mc.inventory()) {
			if (!stack.isEmpty()) {
				names.add(carriedName(stack));
			}
		}
		return names;
	}

	private static JsonObject itemSet(Trigger trigger) {
		if (!Models.Character.hasCharacter()) {
			return null;
		}
		List<String> carried = carriedNames();
		for (List<String> set : trigger.itemSets()) {
			boolean complete = set.stream().allMatch(item -> carried.stream().anyMatch(name -> name.endsWith(item)));
			if (complete) {
				JsonObject evidence = new JsonObject();
				JsonArray items = new JsonArray();
				set.forEach(items::add);
				evidence.add("items", items);
				return evidence;
			}
		}
		return null;
	}

	/** The set with the most pieces held or worn. */
	private static String itemSetProgress(Trigger trigger) {
		if (!Models.Character.hasCharacter()) {
			return null;
		}
		List<String> carried = carriedNames();
		long best = 0;
		int size = 0;
		for (List<String> set : trigger.itemSets()) {
			long held = set.stream().filter(item -> carried.stream().anyMatch(name -> name.endsWith(item))).count();
			if (held > best || size == 0) {
				best = held;
				size = set.size();
			}
		}
		return count(best, size, "set pieces carried");
	}

	/**
	 * Weapons and armor of the trigger's rarity. Aspects, mounts, caches, tomes
	 * and charms carry a gear tier too, so the gear type is checked as well.
	 */
	private static int rarityCount(Trigger trigger) {
		int count = 0;
		for (ItemStack stack : Mc.inventory()) {
			if (isWeaponOrArmor(stack) && hasRarity(stack, trigger.rarity())) {
				count++;
			}
		}
		return count;
	}

	private static boolean isWeaponOrArmor(ItemStack stack) {
		return Models.Item.asWynnItemProperty(stack, GearTypeItemProperty.class)
				.map(item -> item.getGearType().isWeapon() || item.getGearType().isArmor())
				.orElse(false);
	}

	private static boolean hasRarity(ItemStack stack, String rarity) {
		return Models.Item.asWynnItemProperty(stack, GearTierItemProperty.class)
				.map(item -> item.getGearTier().name().equalsIgnoreCase(rarity))
				.orElse(false);
	}

	private static String itemRarityCountProgress(Trigger trigger) {
		if (!Models.Character.hasCharacter()) {
			return null;
		}
		return count(rarityCount(trigger), trigger.amount(), trigger.rarity() + " weapons and armor carried");
	}

	private static JsonObject itemRarityCount(Trigger trigger) {
		if (!Models.Character.hasCharacter()) {
			return null;
		}
		int count = rarityCount(trigger);
		if (count < trigger.amount()) {
			return null;
		}
		JsonObject evidence = new JsonObject();
		evidence.addProperty(trigger.rarity(), count);
		return evidence;
	}

	private static List<String> shinies() {
		List<String> shinies = new ArrayList<>();
		for (ItemStack stack : Mc.inventory()) {
			boolean shiny = Models.Item.asWynnItemProperty(stack, ShinyItemProperty.class)
					.flatMap(ShinyItemProperty::getShinyStat)
					.isPresent();
			if (shiny) {
				shinies.add(stack.getHoverName().getString());
			}
		}
		return shinies;
	}

	private static String shinyItemProgress(Trigger trigger) {
		if (!Models.Character.hasCharacter()) {
			return null;
		}
		return count(shinies().size(), trigger.amount(), "shiny items carried");
	}

	private static JsonObject shinyItem(Trigger trigger) {
		if (!Models.Character.hasCharacter()) {
			return null;
		}
		List<String> shinies = shinies();
		if (shinies.size() < trigger.amount()) {
			return null;
		}
		JsonObject evidence = new JsonObject();
		JsonArray items = new JsonArray();
		shinies.forEach(items::add);
		evidence.add("items", items);
		return evidence;
	}

	/** Lifetime statistics from the Wynncraft API, by catalog name. */
	private static final class StatisticDetector implements Detector {
		private static final Map<String, ToLongFunction<GlobalData>> STATISTICS = Map.of(
				"mobsKilled", GlobalData::mobsKilled,
				"chestsFound", GlobalData::chestsFound,
				"wars", GlobalData::wars,
				"dungeonsCompleted", global -> total(global.dungeons()),
				"raidsCompleted", global -> total(global.raids()),
				"lootruns", GlobalData::lootruns,
				"caves", GlobalData::caves,
				"worldEvents", GlobalData::worldEvents,
				"completedQuests", GlobalData::completedQuests);
		private static final Map<String, String> UNITS = Map.of(
				"mobsKilled", "mobs killed",
				"chestsFound", "chests found",
				"wars", "wars",
				"dungeonsCompleted", "dungeons",
				"raidsCompleted", "raids",
				"lootruns", "lootruns",
				"caves", "caves",
				"worldEvents", "world events",
				"completedQuests", "quests");

		@Override
		public boolean supports(Trigger trigger) {
			return STATISTICS.containsKey(trigger.statistic());
		}

		@Override
		public JsonObject check(Trigger trigger) {
			Long value = value(trigger);
			if (value == null || value < trigger.amount()) {
				return null;
			}
			JsonObject evidence = new JsonObject();
			evidence.addProperty(trigger.statistic(), value);
			return evidence;
		}

		@Override
		public String progress(Trigger trigger) {
			Long value = value(trigger);
			return value == null ? null : count(value, trigger.amount(), UNITS.get(trigger.statistic()));
		}

		/** Null until the API profile arrives. */
		private static Long value(Trigger trigger) {
			WynnPlayerInfo info = Models.Account.getPlayerInfo();
			if (info == null || info.globalData().isEmpty()) {
				return null;
			}
			return STATISTICS.get(trigger.statistic()).applyAsLong(info.globalData().get());
		}

		private static long total(ContentCompletedData data) {
			return data == null ? 0 : data.total();
		}
	}

	/**
	 * Quests seen finishing in chat since the game started, and the Wynncraft
	 * API so past quests and ones finished on other characters count too.
	 */
	private static final class QuestDetector implements Detector {
		@Override
		public JsonObject check(Trigger trigger) {
			String quest = trigger.questName();
			boolean inChat = LIVE.questCompleted(quest);
			if (!inChat && !completedOnAccount().contains(quest.toLowerCase(Locale.ROOT))) {
				return null;
			}
			JsonObject evidence = new JsonObject();
			evidence.addProperty("source", inChat ? "questChat" : "wynncraftApi");
			return evidence;
		}

		private static Set<String> completedOnAccount() {
			WynnPlayerInfo info = PROFILE.get();
			if (info == null) {
				return Set.of();
			}
			Set<String> completed = new HashSet<>();
			for (CharacterData character : info.characters().values()) {
				character.quests().forEach(q -> completed.add(q.toLowerCase(Locale.ROOT)));
			}
			return completed;
		}
	}

	/**
	 * Raid completions on the whole account from the Wynncraft API, and the
	 * raids Wynntils saw finish since the game started, so a fresh clear
	 * unlocks straight away. Wynntils also records failed raids in its history,
	 * so only its completion event counts.
	 */
	private static final class RaidDetector implements Detector {
		private final Map<String, Integer> completedThisSession = new ConcurrentHashMap<>();

		@SubscribeEvent
		public void onRaidCompleted(RaidEndedEvent.Completed event) {
			completedThisSession.merge(key(event.getRaid().getRaidKind().getRaidName()), 1, Integer::sum);
		}

		@Override
		public String progress(Trigger trigger) {
			int thisSession = completedThisSession.getOrDefault(key(trigger.raidName()), 0);
			if (thisSession == 0 && PROFILE.get() == null) {
				return null;
			}
			int onAccount = completions(GlobalData::raids).getOrDefault(key(trigger.raidName()), 0);
			return count(Math.max(thisSession, onAccount), trigger.amount(), "clears");
		}

		@Override
		public JsonObject check(Trigger trigger) {
			String raid = key(trigger.raidName());
			int thisSession = completedThisSession.getOrDefault(raid, 0);
			// The API catches up with this session's clears, so adding the two
			// would count those twice.
			int onAccount = thisSession < trigger.amount() ? completions(GlobalData::raids).getOrDefault(raid, 0) : 0;
			int completions = Math.max(thisSession, onAccount);
			if (completions < trigger.amount()) {
				return null;
			}
			JsonObject evidence = new JsonObject();
			evidence.addProperty("source", thisSession >= onAccount ? "raidEvent" : "wynncraftApi");
			evidence.addProperty("completions", completions);
			return evidence;
		}
	}

	/**
	 * Major world events won since the game started. Wynntils posts a completion
	 * only for Annihilation, and only to players inside the event radius when it
	 * ends. The Wynncraft API counts world events but not which ones, so earlier
	 * wins never count and a win is lost if the game closes before the claim.
	 */
	private static final class WorldEventDetector implements Detector {
		private static final String ANNIHILATION = "annihilation";
		private final Map<String, Integer> completedThisSession = new ConcurrentHashMap<>();

		@SubscribeEvent
		public void onAnnihilationCompleted(AnnihilationEvent.Completed event) {
			completedThisSession.merge(ANNIHILATION, 1, Integer::sum);
		}

		@Override
		public boolean supports(Trigger trigger) {
			return key(trigger.worldEventName()).equals(ANNIHILATION);
		}

		@Override
		public String progress(Trigger trigger) {
			return count(completedThisSession.getOrDefault(key(trigger.worldEventName()), 0), trigger.amount(), "wins");
		}

		@Override
		public JsonObject check(Trigger trigger) {
			int completions = completedThisSession.getOrDefault(key(trigger.worldEventName()), 0);
			if (completions < trigger.amount()) {
				return null;
			}
			JsonObject evidence = new JsonObject();
			evidence.addProperty("source", "worldEventCompleted");
			evidence.addProperty("completions", completions);
			return evidence;
		}
	}

	/**
	 * Winning any listed raid as the last one alive in the party. Wynntils reads
	 * the party list from the scoreboard and refreshes it whenever the scoreboard
	 * changes, which the raid timer does every second.
	 */
	private static final class LastStandDetector implements Detector {
		private final RaidLastStand raids = new RaidLastStand();

		@SubscribeEvent
		public void onScoreboard(ScoreboardUpdatedEvent event) {
			if (Models.Raid.getCurrentRaid() != null) {
				readParty();
			}
		}

		@SubscribeEvent
		public void onRaidCompleted(RaidEndedEvent.Completed event) {
			readParty();
			String raid = event.getRaid().getRaidKind().getRaidName();
			raids.onCompleted(raid, System.currentTimeMillis());
			WynnTitles.LOGGER.info("Won {} with {} party rows, last stand over {} fallen",
					raid, Models.Party.getSbPartyMemberCount(), raids.fallen(raid));
		}

		private void readParty() {
			List<RaidLastStand.Member> rows = new ArrayList<>();
			for (int i = 0; i < Models.Party.getSbPartyMemberCount(); i++) {
				PartyMember member = Models.Party.getSbPartyMember(i);
				rows.add(new RaidLastStand.Member(member.name(), member.online(), member.alive()));
			}
			raids.onParty(McUtils.playerName(), Models.Party.getPartyMembers().size(), rows, System.currentTimeMillis());
		}

		@Override
		public boolean supports(Trigger trigger) {
			return trigger.raidNames() != null;
		}

		@Override
		public JsonObject check(Trigger trigger) {
			for (String raid : trigger.raidNames()) {
				int fallen = raids.fallen(raid);
				if (fallen > 0) {
					JsonObject evidence = new JsonObject();
					evidence.addProperty("raid", raid);
					evidence.addProperty("fallen", fallen);
					return evidence;
				}
			}
			return null;
		}
	}

	private static String key(String name) {
		return name == null ? "" : name.toLowerCase(Locale.ROOT);
	}

	/** Completions on the whole account from the API profile, by lowercase name; empty until it arrives. */
	private static Map<String, Integer> completions(Function<GlobalData, ContentCompletedData> content) {
		WynnPlayerInfo info = PROFILE.get();
		if (info == null || info.globalData().isEmpty()) {
			return Map.of();
		}
		ContentCompletedData data = content.apply(info.globalData().get());
		if (data == null || data.completions() == null) {
			return Map.of();
		}
		Map<String, Integer> completed = new HashMap<>();
		data.completions().forEach((name, count) -> completed.merge(key(name), count, Integer::sum));
		return completed;
	}

	/** Clears on the whole account: the API's count plus the ones seen in chat that it has not reached yet. */
	private static int dungeonCount(String dungeon) {
		Integer onAccount = PROFILE.get() == null ? null : completions(GlobalData::dungeons).getOrDefault(key(dungeon), 0);
		return LIVE.dungeonCount(dungeon, onAccount);
	}

	private static JsonObject dungeon(Trigger trigger) {
		int completions = dungeonCount(trigger.dungeonName());
		if (completions < trigger.amount()) {
			return null;
		}
		int onAccount = completions(GlobalData::dungeons).getOrDefault(key(trigger.dungeonName()), 0);
		JsonObject evidence = new JsonObject();
		evidence.addProperty("source", completions > onAccount ? "dungeonChat" : "wynncraftApi");
		evidence.addProperty("completions", completions);
		return evidence;
	}

	private static String dungeonProgress(Trigger trigger) {
		if (PROFILE.get() == null && LIVE.dungeonClears(trigger.dungeonName()) == 0) {
			return null;
		}
		return count(dungeonCount(trigger.dungeonName()), trigger.amount(), "clears");
	}

	private static String dungeonSetProgress(Trigger trigger) {
		long done = trigger.dungeonNames().stream().filter(d -> dungeonCount(d) > 0).count();
		if (PROFILE.get() == null && done == 0) {
			return null;
		}
		return count(done, trigger.dungeonNames().size(), "dungeons cleared");
	}

	private static JsonObject dungeonSet(Trigger trigger) {
		JsonObject evidence = new JsonObject();
		for (String dungeon : trigger.dungeonNames()) {
			int completions = dungeonCount(dungeon);
			if (completions < 1) {
				return null;
			}
			evidence.addProperty(dungeon, completions);
		}
		return evidence;
	}

	/** Characters from the API profile; empty until it arrives. */
	private static List<CharacterData> characters() {
		WynnPlayerInfo info = PROFILE.get();
		return info == null ? List.of() : List.copyOf(info.characters().values());
	}

	/** Classes with a character at the level, on any characters of the account. */
	private static String characterRosterProgress(Trigger trigger) {
		if (PROFILE.get() == null) {
			return null;
		}
		List<CharacterData> characters = characters();
		int classes = 0;
		int done = 0;
		for (ClassType type : ClassType.values()) {
			if (type == ClassType.NONE) {
				continue;
			}
			classes++;
			if (characters.stream().anyMatch(c -> c.classType() == type && c.level() >= trigger.level())) {
				done++;
			}
		}
		return count(done, classes, "classes at level " + trigger.level());
	}

	/** A character of every class at the level, on any characters of the account. */
	private static JsonObject characterRoster(Trigger trigger) {
		List<CharacterData> characters = characters();
		JsonObject evidence = new JsonObject();
		for (ClassType type : ClassType.values()) {
			if (type == ClassType.NONE) {
				continue;
			}
			int best = characters.stream()
					.filter(c -> c.classType() == type)
					.mapToInt(CharacterData::level)
					.max()
					.orElse(0);
			if (best < trigger.level()) {
				return null;
			}
			evidence.addProperty(type.getName(), best);
		}
		return evidence;
	}

	private static boolean hasGamemodes(CharacterData character, Trigger trigger) {
		Set<String> modes = new HashSet<>();
		for (CharacterGamemode mode : character.gamemodes()) {
			modes.add(key(mode.getApiName()));
		}
		return trigger.gamemodes().stream().allMatch(mode -> modes.contains(key(mode)));
	}

	/** The highest character with every listed gamemode. */
	private static String gamemodeLevelProgress(Trigger trigger) {
		if (PROFILE.get() == null) {
			return null;
		}
		int best = characters().stream()
				.filter(c -> hasGamemodes(c, trigger))
				.mapToInt(CharacterData::level)
				.max()
				.orElse(0);
		return count(best, trigger.level(), "levels");
	}

	/** One character with every listed gamemode at the level. The API does not say whether a hardcore character is alive, so dead ones count. */
	private static JsonObject gamemodeLevel(Trigger trigger) {
		for (CharacterData character : characters()) {
			if (character.level() >= trigger.level() && hasGamemodes(character, trigger)) {
				JsonObject evidence = new JsonObject();
				evidence.addProperty("className", character.classType().getName());
				evidence.addProperty("level", character.level());
				return evidence;
			}
		}
		return null;
	}

	/** Amount is hours. */
	private static JsonObject playtime(Trigger trigger) {
		WynnPlayerInfo info = PROFILE.get();
		double hours = info == null ? 0 : info.playtime().orElse(0.0);
		if (hours < trigger.amount()) {
			return null;
		}
		JsonObject evidence = new JsonObject();
		evidence.addProperty("hours", (long) hours);
		return evidence;
	}

	private static String playtimeProgress(Trigger trigger) {
		WynnPlayerInfo info = PROFILE.get();
		if (info == null || info.playtime().isEmpty()) {
			return null;
		}
		return count(info.playtime().get().longValue(), trigger.amount(), "hours played");
	}

	private static String accountAgeProgress(Trigger trigger) {
		WynnPlayerInfo info = PROFILE.get();
		Instant firstJoin = info == null ? null : info.firstJoinTimestamp().orElse(null);
		if (firstJoin == null) {
			return null;
		}
		double years = Duration.between(firstJoin, Instant.now()).toDays() / 365.25;
		return String.format(Locale.ROOT, "%.1f / %d years", Math.min(years, trigger.amount()), trigger.amount());
	}

	/** Amount is years since the account first joined Wynncraft. */
	private static JsonObject accountAge(Trigger trigger) {
		WynnPlayerInfo info = PROFILE.get();
		Instant firstJoin = info == null ? null : info.firstJoinTimestamp().orElse(null);
		if (firstJoin == null || Duration.between(firstJoin, Instant.now()).toDays() < trigger.amount() * 365.25) {
			return null;
		}
		JsonObject evidence = new JsonObject();
		evidence.addProperty("firstJoin", firstJoin.toString());
		return evidence;
	}

	/** In a guild at guildRank or higher. */
	private static final class GuildDetector implements Detector {
		@Override
		public boolean supports(Trigger trigger) {
			return rank(trigger) != null;
		}

		@Override
		public JsonObject check(Trigger trigger) {
			WynnPlayerInfo info = PROFILE.get();
			PlayerGuildInfo guild = info == null ? null : info.guildInfo().orElse(null);
			if (guild == null || guild.guildRank() == null || guild.guildRank().compareTo(rank(trigger)) < 0) {
				return null;
			}
			JsonObject evidence = new JsonObject();
			evidence.addProperty("guild", guild.guildName());
			evidence.addProperty("rank", guild.guildRank().name());
			return evidence;
		}

		@Override
		public String progress(Trigger trigger) {
			WynnPlayerInfo info = PROFILE.get();
			if (info == null) {
				return null;
			}
			PlayerGuildInfo guild = info.guildInfo().orElse(null);
			if (guild == null || guild.guildRank() == null) {
				return "Not in a guild";
			}
			return "Rank " + rankName(guild.guildRank()) + ", needs " + rankName(rank(trigger));
		}

		private static String rankName(GuildRank rank) {
			String name = rank.name().toLowerCase(Locale.ROOT);
			return Character.toUpperCase(name.charAt(0)) + name.substring(1);
		}

		private static GuildRank rank(Trigger trigger) {
			try {
				return GuildRank.valueOf(trigger.guildRank().toUpperCase(Locale.ROOT));
			} catch (IllegalArgumentException | NullPointerException e) {
				return null;
			}
		}
	}

	/** Placed amount or better on any Wynncraft leaderboard. */
	private static JsonObject leaderboard(Trigger trigger) {
		WynnPlayerInfo info = PROFILE.get();
		if (info == null) {
			return null;
		}
		for (Map.Entry<LeaderboardType, Integer> placement : info.leaderboardPlacements().entrySet()) {
			if (placement.getValue() != null && placement.getValue() > 0 && placement.getValue() <= trigger.amount()) {
				JsonObject evidence = new JsonObject();
				evidence.addProperty("leaderboard", placement.getKey().name());
				evidence.addProperty("placement", placement.getValue());
				return evidence;
			}
		}
		return null;
	}

	/** The best placement on any leaderboard. */
	private static String leaderboardProgress(Trigger trigger) {
		WynnPlayerInfo info = PROFILE.get();
		if (info == null) {
			return null;
		}
		int best = info.leaderboardPlacements().values().stream()
				.filter(placement -> placement != null && placement > 0)
				.mapToInt(Integer::intValue)
				.min()
				.orElse(0);
		if (best == 0) {
			return "Not on a leaderboard yet";
		}
		return String.format(Locale.ROOT, "Best placement #%,d, needs top %,d", best, trigger.amount());
	}
}
