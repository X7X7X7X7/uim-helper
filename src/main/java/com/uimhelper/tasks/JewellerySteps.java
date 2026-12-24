package com.uimhelper.tasks;

import com.uimhelper.CosmicRuneShop;
import com.uimhelper.GemShop;
import com.uimhelper.task.ItemRequirement;
import com.uimhelper.task.PlayerState;
import com.uimhelper.task.TaskStep;
import java.util.function.Predicate;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;

/** Steps shared by the jewellery routes. Al Kharid has the mine, furnace and most of the shops. */
final class JewellerySteps
{
	private static final String GLORY = "Amulet of glory to Al Kharid";
	private static final String DUELING = "Ring of dueling to the Emir's Arena";
	private static final WorldPoint FURNACE = new WorldPoint(3273, 3186, 0);

	private JewellerySteps()
	{
	}

	static ItemRequirement pickaxe()
	{
		return Items.pickaxe().from("Bob's Brilliant Axes, Lumbridge (bronze, 1 coin)");
	}

	static ItemRequirement chisel()
	{
		return new ItemRequirement("Chisel", 1, ItemID.CHISEL).from("Al Kharid General Store");
	}

	static ItemRequirement cosmicRune(CosmicRuneShop shop)
	{
		return new ItemRequirement("Cosmic rune", 1, ItemID.COSMICRUNE).from("Rune shop: " + shop);
	}

	static TaskStep buyPickaxe(Predicate<PlayerState> doneWhen)
	{
		return TaskStep.builder()
			.id("buy-pickaxe").section("Supplies")
			.text("Buy a bronze pickaxe from Bob in Lumbridge, or bring any other pickaxe.")
			.travelTip("Lumbridge Home Teleport")
			.location(new WorldPoint(3231, 3203, 0)).npc(NpcID.BOB)
			.requirement(Items.coins(1))
			.doneWhen(doneWhen.or(pickaxe()::isMet))
			.build();
	}

	static TaskStep buyChisel(Predicate<PlayerState> doneWhen)
	{
		return TaskStep.builder()
			.id("buy-chisel").section("Supplies")
			.text("Buy a chisel from the Al Kharid General Store.")
			.travelTip(GLORY).travelTip(DUELING)
			.location(new WorldPoint(3315, 3182, 0)).npcName("Shop keeper")
			.requirement(Items.coins(1))
			.doneWhen(doneWhen.or(chisel()::isMet))
			.build();
	}

	static TaskStep buyMould(ItemRequirement mould, Predicate<PlayerState> doneWhen)
	{
		return TaskStep.builder()
			.id("buy-mould").section("Supplies")
			.text("Buy a " + mould.getName().toLowerCase() + " from Dommik in Al Kharid (5 coins).")
			.travelTip(GLORY).travelTip(DUELING)
			.location(new WorldPoint(3321, 3194, 0)).npc(NpcID.DOMMIK)
			.requirement(Items.coins(5))
			.doneWhen(doneWhen.or(mould::isMet))
			.build();
	}

	static TaskStep buyCosmicRune(CosmicRuneShop shop, Predicate<PlayerState> doneWhen)
	{
		TaskStep.TaskStepBuilder step = TaskStep.builder()
			.id("buy-cosmic").section("Supplies")
			.doneWhen(doneWhen.or(s -> s.has(ItemID.COSMICRUNE)));
		if (shop == CosmicRuneShop.TAL_TEKLAN)
		{
			return step
				.text("Buy a cosmic rune from Teicuh's rune shop in Tal Teklan (50 coins).")
				.location(new WorldPoint(1212, 3120, 0)).npc(NpcID.TAL_TEKLAN_RUNE_TRADER)
				.requirement(Items.coins(50))
				.build();
		}
		return step
			.text("Buy a cosmic rune from Ali Morrisane in Al Kharid (62 coins). His rune shop needs the runes part "
				+ "of Rogue Trader; without it, switch to Tal Teklan in the plugin settings.")
			.travelTip(GLORY).travelTip(DUELING)
			.location(new WorldPoint(3304, 3211, 0)).npc(NpcID.FEUD_ALI_M)
			.requirement(Items.coins(62))
			.build();
	}

	/** Rune spawns at the northern end of the Al Kharid mine. */
	static TaskStep takeRunes(ItemRequirement runes, WorldPoint spawn, int perSpawn, Predicate<PlayerState> doneWhen)
	{
		return TaskStep.builder()
			.id("take-runes").section("Supplies")
			.text("Take the " + runes.getName().toLowerCase() + "s from the northern end of the Al Kharid mine. "
				+ perSpawn + " appear every minute.")
			.travelTip(GLORY).travelTip(DUELING)
			.location(spawn).groundItem(runes.getIds()[0])
			.requirement(runes)
			.doneWhen(doneWhen.or(runes::isMet))
			.build();
	}

	static TaskStep mineGold(Predicate<PlayerState> doneWhen)
	{
		return mine("gold", new WorldPoint(3294, 3289, 0), ObjectID.GOLDROCK1, ObjectID.GOLDROCK2, doneWhen);
	}

	static TaskStep mineSilver(Predicate<PlayerState> doneWhen)
	{
		return mine("silver", new WorldPoint(3298, 3309, 0), ObjectID.SILVERROCK1, ObjectID.SILVERROCK2, doneWhen);
	}

	private static TaskStep mine(String metal, WorldPoint location, int rock1, int rock2,
		Predicate<PlayerState> doneWhen)
	{
		return TaskStep.builder()
			.id("mine-ore").section("Bar")
			.text("Mine " + metal + " ore in the Al Kharid mine. The scorpions are level 14.")
			.travelTip(GLORY).travelTip(DUELING)
			.location(location).object(rock1).object(rock2)
			.requirement(pickaxe())
			.doneWhen(doneWhen)
			.build();
	}

	static TaskStep smelt(String metal, int oreId, Predicate<PlayerState> doneWhen)
	{
		return furnace("smelt-bar", "Bar", "Smelt the " + metal + " ore at the Al Kharid furnace, or any other.")
			.useItem(oreId)
			.doneWhen(doneWhen)
			.build();
	}

	static TaskStep.TaskStepBuilder furnace(String id, String section, String text)
	{
		return TaskStep.builder()
			.id(id).section(section).text(text)
			.location(FURNACE).object(ObjectID.FAI_FALADOR_FURNACE);
	}

	static TaskStep buySapphire(GemShop shop, String section, Predicate<PlayerState> doneWhen)
	{
		TaskStep.TaskStepBuilder step = TaskStep.builder()
			.id("buy-sapphire").section(section)
			.requirement(Items.coins(25))
			.doneWhen(doneWhen);
		if (shop == GemShop.ALDARIN)
		{
			return step.location(new WorldPoint(1430, 2975, 0)).npc(NpcID.ALDARIN_GEM_STORE)
				.text("Buy an uncut sapphire from Toci in Aldarin (stocks 3, 25 coins).")
				.travelTip("Quetzal to Aldarin").travelTip("Charter ship to Aldarin")
				.build();
		}
		return step.location(new WorldPoint(3286, 3211, 0)).npc(NpcID.GEM_TRADER)
			.text("Buy an uncut sapphire from the Gem trader in Al Kharid (stocks 1, 25 coins). "
				+ "If it's sold out, hop worlds or switch the gem shop to Aldarin in the plugin settings.")
			.travelTip(GLORY).travelTip(DUELING).travelTip("Gnome glider to Al Kharid")
			.build();
	}
}
