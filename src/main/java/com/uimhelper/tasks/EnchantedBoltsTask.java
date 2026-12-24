package com.uimhelper.tasks;

import com.uimhelper.ChaosRuneShop;
import com.uimhelper.CosmicRuneShop;
import static com.uimhelper.tasks.EnchantedBolts.BOLTS_PER_BAR;
import static com.uimhelper.tasks.EnchantedBolts.BOLTS_PER_CAST;
import static com.uimhelper.tasks.EnchantedBolts.TIPS_PER_GEM;
import static com.uimhelper.tasks.TzhaarShop.divideUp;
import com.uimhelper.task.ItemRequirement;
import com.uimhelper.task.NumberInput;
import com.uimhelper.task.PlayerState;
import com.uimhelper.task.TaskStep;
import com.uimhelper.task.Total;
import com.uimhelper.task.UimTask;
import com.uimhelper.task.Zone;
import com.uimhelper.tasks.TzhaarShop.Stock;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;

/**
 * Chaos runes are sold for Tokkul, which buys the ore, coal and gems in the inner part of Mor Ul Rek.
 * Ore, coal and bars don't stack, so the bars are made in as many trips as it takes, and how much is
 * left is always worked out from what the player is holding.
 */
final class EnchantedBoltsTask
{
	private static final Zone MOR_UL_REK = new Zone(2368, 5050, 2560, 5190, 0);
	private static final String GLOVES_NAME = "Karamja gloves (any), worn";
	private static final List<Integer> CATALYTIC = List.of(ItemID.COSMICRUNE, ItemID.BLOODRUNE, ItemID.LAWRUNE);
	private static final Map<Integer, String> RUNE_NAMES = Map.of(
		ItemID.WATERRUNE, "Water rune", ItemID.FIRERUNE, "Fire rune", ItemID.EARTHRUNE, "Earth rune",
		ItemID.MINDRUNE, "Mind rune", ItemID.COSMICRUNE, "Cosmic rune", ItemID.BLOODRUNE, "Blood rune",
		ItemID.LAWRUNE, "Law rune");

	private final EnchantedBolts recipe;
	private final RouteSettings settings;
	private final int bolts;

	private EnchantedBoltsTask(EnchantedBolts recipe, RouteSettings settings)
	{
		this.recipe = recipe;
		this.settings = settings;
		int wanted = Math.max(BOLTS_PER_CAST, settings.getInputs().getOrDefault(quantityKey(), 500));
		// Bars and spells both work in tens.
		this.bolts = divideUp(wanted, BOLTS_PER_CAST) * BOLTS_PER_CAST;
	}

	static UimTask create(EnchantedBolts recipe, RouteSettings settings)
	{
		return new EnchantedBoltsTask(recipe, settings).build();
	}

	private String id()
	{
		return recipe.name().toLowerCase() + "-bolts-e";
	}

	private String quantityKey()
	{
		return id() + ".quantity";
	}

	// How much is still to be made, counting everything it has already been turned into.

	private int toEnchant(PlayerState s)
	{
		return left(bolts, s.count(recipe.enchantedId));
	}

	private int toTip(PlayerState s)
	{
		return left(toEnchant(s), s.count(recipe.gemBoltId));
	}

	private int toFeather(PlayerState s)
	{
		return left(toTip(s), s.count(recipe.boltId));
	}

	private int toSmith(PlayerState s)
	{
		return left(toFeather(s), s.count(recipe.unfinishedId));
	}

	private int barsNeeded(PlayerState s)
	{
		return divideUp(toSmith(s), BOLTS_PER_BAR);
	}

	private int gemsNeeded(PlayerState s)
	{
		return divideUp(left(toTip(s), s.count(recipe.tipId)), TIPS_PER_GEM);
	}

	/** Tokkul for whatever still has to be bought. */
	private long tokkulNeeded(PlayerState s)
	{
		int barsToSmelt = left(barsNeeded(s), s.count(recipe.barId));
		return recipe.oreStock.cost(left(barsToSmelt, s.count(recipe.oreId)))
			+ Stock.COAL.cost(left(barsToSmelt * recipe.coalPerBar, s.count(ItemID.COAL)))
			+ recipe.gemStock.cost(left(gemsNeeded(s), s.count(recipe.uncutId, recipe.cutId)));
	}

	private boolean canAffordRest(PlayerState s)
	{
		return s.count(ItemID.TZHAAR_TOKEN) >= tokkulNeeded(s);
	}

	private boolean chaosRunesCoverRest(PlayerState s)
	{
		return s.count(ItemID.TZHAAR_TOKEN) + (long) s.count(ItemID.CHAOSRUNE) * TzhaarShop.CHAOS_RUNE_PRICE
			>= tokkulNeeded(s);
	}

	/**
	 * Bars are ready to smith once there are enough, or no room for another. After leaving Mor Ul Rek with
	 * some, the smithing step stays put until they are used up.
	 */
	private boolean barsReady(PlayerState s)
	{
		int bars = s.count(recipe.barId);
		if (barsNeeded(s) == 0)
		{
			return true;
		}
		return bars > 0 && (!MOR_UL_REK.contains(s.getLocation()) || bars >= barsNeeded(s)
			|| s.count(recipe.oreId) == 0 && s.getFreeSlots() < 1 + recipe.coalPerBar);
	}

	private boolean hasRunes(PlayerState s, List<Integer> runes)
	{
		int casts = divideUp(toEnchant(s), BOLTS_PER_CAST);
		return runes.stream().allMatch(rune -> s.count(rune) >= casts * recipe.runes.get(rune));
	}

	private static int left(int needed, int held)
	{
		return Math.max(0, needed - held);
	}

	private UimTask build()
	{
		String gem = recipe.gemName.toLowerCase();
		int bars = bolts / BOLTS_PER_BAR;
		int gems = divideUp(bolts, TIPS_PER_GEM);
		int coal = bars * recipe.coalPerBar;
		int casts = bolts / BOLTS_PER_CAST;
		long tokkul = recipe.oreStock.cost(bars) + Stock.COAL.cost(coal) + recipe.gemStock.cost(gems);
		int chaosRunes = TzhaarShop.chaosRunesFor(tokkul);

		ItemRequirement gloves = new ItemRequirement(GLOVES_NAME, 1, ItemID.ATJUN_GLOVES_EASY, ItemID.ATJUN_GLOVES_MED,
			ItemID.ATJUN_GLOVES_HARD, ItemID.ATJUN_GLOVES_ELITE).from("Karamja Diary");
		ItemRequirement chisel = JewellerySteps.chisel();
		ItemRequirement hammer = new ItemRequirement("Hammer", 1, ItemID.HAMMER, ItemID.IMCANDO_HAMMER)
			.from("Al Kharid General Store");
		ItemRequirement feathers = new ItemRequirement("Feather", bolts, ItemID.FEATHER)
			.from("Gerrant's Fishy Business, Port Sarim");

		Predicate<PlayerState> done = s -> toEnchant(s) == 0;
		Predicate<PlayerState> smithed = s -> toSmith(s) == 0;
		Predicate<PlayerState> tipsMade = s -> gemsNeeded(s) == 0;

		UimTask.UimTaskBuilder task = UimTask.builder()
			.id(id())
			.name("Make " + recipe.gemName + " bolts (e)")
			.description("Trade chaos runes for Tokkul, then ore and gems, with a calculator for the totals.")
			.iconItemId(recipe.enchantedId)
			.level(Skill.SMITHING, recipe.smithing)
			.level(Skill.FLETCHING, recipe.fletching)
			.level(Skill.CRAFTING, recipe.crafting)
			.level(Skill.MAGIC, recipe.magic)
			.input(new NumberInput(quantityKey(), "Bolts to make", bolts, 10, 20000, 10))
			.total(new Total("Chaos runes", chaosRunes, String.format(
				"Sold together at 9 Tokkul each. From %,d coins at 90 each", (long) chaosRunes * 90)))
			.total(new Total("Tokkul", tokkul, "For the ore, coal and gems, wearing Karamja gloves"))
			.total(new Total(recipe.oreName(), bars, "The shop holds " + recipe.oreStock.stock + ", so about "
				+ String.format("%,d", recipe.oreStock.restocks(bars)) + " worlds or restocks"))
			.total(new Total("Coal", coal, recipe.coalPerBar + " for each bar"))
			.total(new Total("Uncut " + gem, gems, "12 bolt tips each. The shop holds " + recipe.gemStock.stock))
			.total(new Total("Feathers", bolts, ""));
		new TreeMap<>(recipe.runes).forEach((rune, amount) ->
			task.total(new Total(RUNE_NAMES.get(rune) + "s", (long) casts * amount, "")));

		task.item(gloves).item(chisel).item(hammer).item(feathers)
			.note("The ore and gem shop is in the inner part of Mor Ul Rek. The guard has to have seen your fire cape.")
			.note("The first 13 chaos runes you sell pay more than 9 Tokkul, so expect a little left over.")
			.note("The totals assume you buy the shop out in each world. Other players share this stock.")
			.note("Coal in a coal bag and runes in a rune pouch aren't counted.")
			.note("You need to be on the standard spellbook to enchant the bolts.");

		task.step(generalStore("buy-chisel", "a chisel", tipsMade.or(chisel::isMet)))
			.step(generalStore("buy-hammer", "a hammer", smithed.or(hammer::isMet)))
			.step(TaskStep.builder()
				.id("buy-feathers").section("Supplies")
				.text(String.format("Buy %,d feathers from Gerrant in Port Sarim (2 coins each). Feather packs hold 100.",
					bolts))
				.location(new WorldPoint(3014, 3225, 0)).npc(NpcID.GERRANT).npc(NpcID.SARIM_GERRANT)
				.requirement(feathers)
				.doneWhen(s -> s.count(ItemID.FEATHER) >= toFeather(s))
				.build());
		addRuneSteps(task, casts);

		task.step(chaosRuneStep(chaosRunes))
			.step(TaskStep.builder()
				.id("sell-chaos").section("Tokkul")
				.text("Wearing Karamja gloves, sell your chaos runes to TzHaar-Mej-Roh in Mor Ul Rek.")
				.travelTip("Fairy ring BLP").travelTip("TzHaar Fight Pit minigame teleport")
				.location(new WorldPoint(2462, 5125, 0)).npc(NpcID.TZHAAR_MERCHANT_RUNE)
				.useItem(ItemID.CHAOSRUNE)
				.requirement(gloves)
				.requirement(new ItemRequirement("Tokkul (total for this batch)", Math.toIntExact(tokkul), ItemID.TZHAAR_TOKEN))
				.doneWhen(this::canAffordRest)
				.build())
			.step(oreShop("make-tips", recipe.gemName + " bolt tips")
				.text(String.format("Buy uncut %s from TzHaar-Hur-Rin, then use your chisel to cut each gem and again to make "
					+ "it into bolt tips. You need %,d tips. Hop worlds when the shop runs out.",
					recipe == EnchantedBolts.RUBY ? "rubies" : gem + "s", bolts))
				.requirement(gloves).requirement(chisel)
				.requirement(new ItemRequirement(recipe.gemName + " bolt tips", bolts, recipe.tipId))
				.useItem(ItemID.CHISEL).useItem(recipe.uncutId).useItem(recipe.cutId)
				.doneWhen(tipsMade)
				.build())
			.step(oreShop("make-bars", recipe.metal + " bolts")
				.text(String.format("Buy %d coal for each %s and smelt them at the lava forge near the inner bank. "
					+ "Repeat until you have enough bars, or no room for another.",
					recipe.coalPerBar, recipe.oreName().toLowerCase()))
				.object(ObjectID.TZHAAR_FORGE).matchDistance(100)
				.requirement(gloves)
				.requirement(new ItemRequirement(recipe.barName() + "s (total)", bars, recipe.barId))
				.doneWhen(this::barsReady)
				.build())
			.step(TaskStep.builder()
				.id("smith-bolts").section(recipe.metal + " bolts")
				.text("Smith all your bars into " + recipe.metal.toLowerCase() + " bolts (unf) at the anvil in west Varrock. "
					+ "If you need more, the route then sends you back for another load.")
				.travelTip("Varrock Teleport")
				.location(new WorldPoint(3188, 3426, 0)).object(ObjectID.ANVIL)
				.requirement(hammer)
				.useItem(recipe.barId)
				.doneWhen(smithed)
				.build())
			.step(assemble("add-feathers", "Use the feathers on the " + recipe.metal.toLowerCase() + " bolts (unf).",
				ItemID.FEATHER, recipe.unfinishedId, s -> toFeather(s) == 0))
			.step(assemble("add-tips", "Use the " + gem + " bolt tips on the " + recipe.metal.toLowerCase() + " bolts.",
				recipe.tipId, recipe.boltId, s -> toTip(s) == 0))
			.step(TaskStep.builder()
				.id("enchant").section("Finish the bolts")
				.text("Cast Enchant Crossbow Bolt and choose the " + gem + " bolts. Each cast enchants 10.")
				.useItem(recipe.gemBoltId)
				.requirement(new ItemRequirement(recipe.gemName + " bolts (e)", bolts, recipe.enchantedId))
				.doneWhen(done)
				.build());
		return task.completeWhen(done).build();
	}

	private TaskStep chaosRuneStep(int chaosRunes)
	{
		TaskStep.TaskStepBuilder step = runeShop("buy-chaos", "Tokkul", settings.getChaosRuneShop());
		return step.text(String.format("Buy chaos runes from %s. A full batch from nothing takes %,d. The shop holds 250, "
				+ "plus packs of 100.", shopName(settings.getChaosRuneShop()), chaosRunes))
			.requirement(new ItemRequirement("Chaos runes (full batch)", Math.max(1, chaosRunes), ItemID.CHAOSRUNE))
			.doneWhen(this::chaosRunesCoverRest)
			.build();
	}

	/** Prifddinas sells every rune needed. Otherwise the catalytic runes come from somewhere else. */
	private void addRuneSteps(UimTask.UimTaskBuilder task, int casts)
	{
		if (settings.getChaosRuneShop() == ChaosRuneShop.PRIFDDINAS)
		{
			task.step(runeStep("buy-runes", runeShop("buy-runes", "Supplies", ChaosRuneShop.PRIFDDINAS),
				shopName(ChaosRuneShop.PRIFDDINAS), List.copyOf(new TreeMap<>(recipe.runes).keySet()), casts));
			return;
		}
		List<Integer> common = new TreeMap<>(recipe.runes).keySet().stream()
			.filter(rune -> !CATALYTIC.contains(rune)).collect(Collectors.toList());
		List<Integer> catalytic = new TreeMap<>(recipe.runes).keySet().stream()
			.filter(CATALYTIC::contains).collect(Collectors.toList());
		task.step(runeStep("buy-runes", runeShop("buy-runes", "Supplies", ChaosRuneShop.VARROCK),
			shopName(ChaosRuneShop.VARROCK), common, casts));

		if (settings.getCosmicRuneShop() == CosmicRuneShop.ALI_MORRISANE)
		{
			task.step(runeStep("buy-catalytic", TaskStep.builder().section("Supplies")
					.travelTip("Amulet of glory to Al Kharid").travelTip("Ring of dueling to the Emir's Arena")
					.location(new WorldPoint(3304, 3211, 0)).npc(NpcID.FEUD_ALI_M),
				"Ali Morrisane in Al Kharid, after the runes part of Rogue Trader", catalytic, casts));
			return;
		}
		task.step(runeStep("buy-cosmic", TaskStep.builder().section("Supplies")
				.location(new WorldPoint(1212, 3120, 0)).npc(NpcID.TAL_TEKLAN_RUNE_TRADER),
			"Teicuh in Tal Teklan", List.of(ItemID.COSMICRUNE), casts));
		List<Integer> rest = catalytic.stream().filter(rune -> rune != ItemID.COSMICRUNE).collect(Collectors.toList());
		if (!rest.isEmpty())
		{
			task.step(runeStep("buy-catalytic", TaskStep.builder().section("Supplies")
					.travelTip("Watchtower Teleport")
					.location(new WorldPoint(2595, 3088, 1)).npc(NpcID.MAGIC_STORE_OWNER).npc(NpcID.MAGIC_STORE_OWNER2),
				"the Wizards' Guild in Yanille (66 Magic)", rest, casts));
		}
	}

	private TaskStep runeStep(String id, TaskStep.TaskStepBuilder step, String shop, List<Integer> runes, int casts)
	{
		for (int rune : runes)
		{
			step.requirement(new ItemRequirement(RUNE_NAMES.get(rune), casts * recipe.runes.get(rune), rune));
		}
		String list = runes.stream()
			.map(rune -> String.format("%,d %ss", casts * recipe.runes.get(rune), RUNE_NAMES.get(rune).toLowerCase()))
			.collect(Collectors.joining(", "));
		return step.id(id)
			.text("Buy the enchanting runes from " + shop + ": " + list + ".")
			.doneWhen(s -> hasRunes(s, runes))
			.build();
	}

	private static TaskStep.TaskStepBuilder runeShop(String id, String section, ChaosRuneShop shop)
	{
		TaskStep.TaskStepBuilder step = TaskStep.builder().id(id).section(section);
		return shop == ChaosRuneShop.PRIFDDINAS
			? step.location(new WorldPoint(3222, 6116, 0)).npc(NpcID.PRIF_RUNESTORE)
			: step.location(new WorldPoint(3253, 3402, 0)).travelTip("Varrock Teleport")
				.npc(NpcID.AUBURY_2OP).npc(NpcID.AUBURY_3OP).npc(NpcID.BIM_AUBURY);
	}

	private static String shopName(ChaosRuneShop shop)
	{
		return shop == ChaosRuneShop.PRIFDDINAS ? "Efa in Prifddinas" : "Aubury in Varrock";
	}

	private static TaskStep generalStore(String id, String item, Predicate<PlayerState> doneWhen)
	{
		return TaskStep.builder()
			.id(id).section("Supplies")
			.text("Buy " + item + " from the Al Kharid General Store.")
			.travelTip("Amulet of glory to Al Kharid").travelTip("Ring of dueling to the Emir's Arena")
			.location(new WorldPoint(3315, 3182, 0)).npcName("Shop keeper")
			.requirement(Items.coins(1))
			.doneWhen(doneWhen)
			.build();
	}

	private static TaskStep.TaskStepBuilder oreShop(String id, String section)
	{
		return TaskStep.builder()
			.id(id).section(section)
			.travelTip("Fairy ring BLP").travelTip("TzHaar Fight Pit minigame teleport")
			.location(new WorldPoint(2524, 5075, 0)).npc(NpcID.TZHAAR_MERCHANT_CITYOREANDGEM);
	}

	private static TaskStep assemble(String id, String text, int first, int second, Predicate<PlayerState> doneWhen)
	{
		return TaskStep.builder()
			.id(id).section("Finish the bolts").text(text)
			.useItem(first).useItem(second)
			.doneWhen(doneWhen)
			.build();
	}
}
