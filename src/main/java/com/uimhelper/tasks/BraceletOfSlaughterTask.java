package com.uimhelper.tasks;

import com.uimhelper.CosmicRuneShop;
import com.uimhelper.task.ItemRequirement;
import com.uimhelper.task.PlayerState;
import com.uimhelper.task.TaskStep;
import com.uimhelper.task.UimTask;
import java.util.function.Predicate;
import net.runelite.api.Quest;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.ObjectID;

/** https://oldschool.runescape.wiki/w/Bracelet_of_slaughter */
final class BraceletOfSlaughterTask
{
	private BraceletOfSlaughterTask()
	{
	}

	static UimTask create(CosmicRuneShop runeShop)
	{
		Predicate<PlayerState> made = s -> s.has(ItemID.BRACELET_OF_SLAUGHTER);
		Predicate<PlayerState> crafted = made.or(s -> s.has(ItemID.TOPAZ_BRACELET));
		Predicate<PlayerState> hasBar = crafted.or(s -> s.has(ItemID.SILVER_BAR));
		Predicate<PlayerState> hasOre = hasBar.or(s -> s.has(ItemID.SILVER_ORE));
		Predicate<PlayerState> hasCutGem = crafted.or(s -> s.has(ItemID.RED_TOPAZ));
		Predicate<PlayerState> hasGem = hasCutGem.or(s -> s.has(ItemID.UNCUT_RED_TOPAZ));

		ItemRequirement mould = new ItemRequirement("Bracelet mould", 1, ItemID.JEWL_BRACELET_MOULD)
			.from("Dommik's Crafting Store, Al Kharid");
		ItemRequirement bar = new ItemRequirement("Silver bar", 1, ItemID.SILVER_BAR)
			.from("Mine and smelt silver ore in Al Kharid");
		ItemRequirement fire = new ItemRequirement("Fire rune", 5, ItemID.FIRERUNE)
			.orStaff(ItemID.STAFF_OF_FIRE, ItemID.FIRE_BATTLESTAFF, ItemID.MYSTIC_FIRE_STAFF,
				ItemID.SMOKE_BATTLESTAFF, ItemID.MYSTIC_SMOKE_BATTLESTAFF, ItemID.LAVA_BATTLESTAFF,
				ItemID.MYSTIC_LAVA_STAFF, ItemID.STEAM_BATTLESTAFF, ItemID.MYSTIC_STEAM_BATTLESTAFF)
			.from("Free spawn in the Al Kharid mine");
		ItemRequirement cosmic = JewellerySteps.cosmicRune(runeShop);
		ItemRequirement chisel = JewellerySteps.chisel();
		ItemRequirement cut = new ItemRequirement("Red topaz", 1, ItemID.RED_TOPAZ);

		return UimTask.builder()
			.id("bracelet-of-slaughter")
			.name("Make Bracelet of slaughter")
			.description("Craft a topaz bracelet from scratch and enchant it, for longer Slayer tasks.")
			.iconItemId(ItemID.BRACELET_OF_SLAUGHTER)
			.level(Skill.MAGIC, 49)
			.level(Skill.CRAFTING, 38)
			.level(Skill.MINING, 40)
			.level(Skill.SMITHING, 20)
			.quest(Quest.SHILO_VILLAGE)
			.item(JewellerySteps.pickaxe()).item(chisel).item(mould).item(bar)
			.item(new ItemRequirement("Red topaz", 1, ItemID.RED_TOPAZ, ItemID.UNCUT_RED_TOPAZ)
				.from("Gem rocks, Shilo Village"))
			.item(fire).item(cosmic)
			.note("Gem rocks give a random gem, so the topaz can take a while. A charged amulet of glory triples your "
				+ "chance of mining one each try.")
			.note("A red topaz can be crushed when you cut it. Bring your chisel to Shilo Village and cut it there. If "
				+ "it breaks, the route sends you back to mining.")
			.note("Haven't done Shilo Village? The Lunar Isle mine has gem rocks too, after Lunar Diplomacy.")
			.note("You need to be on the standard spellbook to enchant it.")
			.step(JewellerySteps.buyPickaxe(hasGem.and(hasOre)))
			.step(JewellerySteps.takeRunes(fire, new WorldPoint(3304, 3313, 0), 3, made))
			.step(JewellerySteps.buyChisel(hasCutGem))
			.step(JewellerySteps.buyMould(mould, crafted))
			.step(JewellerySteps.buyCosmicRune(runeShop, made))
			.step(JewellerySteps.mineSilver(hasOre))
			.step(JewellerySteps.smelt("silver", ItemID.SILVER_ORE, hasBar))
			.step(TaskStep.builder()
				.id("mine-topaz").section("Red topaz")
				.text("Mine the gem rocks in north-west Shilo Village until you get a red topaz.")
				.travelTip("Fairy ring CKR").travelTip("Karamja gloves 3 or 4 to the underground mine")
				.location(new WorldPoint(2823, 2999, 0)).matchDistance(15)
				.object(ObjectID.GEMROCK1).object(ObjectID.GEMROCK)
				.requirement(JewellerySteps.pickaxe())
				.doneWhen(hasGem)
				.build())
			.step(TaskStep.builder()
				.id("cut-topaz").section("Red topaz")
				.text("Use the chisel on the uncut red topaz.")
				.requirement(chisel).requirement(new ItemRequirement("Uncut red topaz", 1, ItemID.UNCUT_RED_TOPAZ))
				.useItem(ItemID.CHISEL).useItem(ItemID.UNCUT_RED_TOPAZ)
				.doneWhen(hasCutGem)
				.build())
			.step(JewellerySteps.furnace("craft-bracelet", "Bracelet",
					"Use the silver bar on a furnace and make a topaz bracelet. Any furnace works.")
				.requirement(bar).requirement(cut).requirement(mould)
				.useItem(ItemID.SILVER_BAR)
				.doneWhen(crafted)
				.build())
			.step(TaskStep.builder()
				.id("enchant").section("Bracelet")
				.text("Cast Lvl-3 Enchant on the topaz bracelet.")
				.requirement(fire).requirement(cosmic)
				.useItem(ItemID.TOPAZ_BRACELET)
				.doneWhen(made)
				.build())
			.completeWhen(made)
			.build();
	}
}
