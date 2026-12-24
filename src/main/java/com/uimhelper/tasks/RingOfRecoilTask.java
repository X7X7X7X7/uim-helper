package com.uimhelper.tasks;

import com.uimhelper.CosmicRuneShop;
import com.uimhelper.GemShop;
import com.uimhelper.task.ItemRequirement;
import com.uimhelper.task.PlayerState;
import com.uimhelper.task.TaskStep;
import com.uimhelper.task.UimTask;
import java.util.function.Predicate;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.ItemID;

/** https://oldschool.runescape.wiki/w/Ring_of_recoil */
final class RingOfRecoilTask
{
	private RingOfRecoilTask()
	{
	}

	static UimTask create(GemShop gemShop, CosmicRuneShop runeShop)
	{
		Predicate<PlayerState> made = s -> s.has(ItemID.RING_OF_RECOIL);
		Predicate<PlayerState> crafted = made.or(s -> s.has(ItemID.SAPPHIRE_RING));
		Predicate<PlayerState> hasBar = crafted.or(s -> s.has(ItemID.GOLD_BAR));
		Predicate<PlayerState> hasOre = hasBar.or(s -> s.has(ItemID.GOLD_ORE));
		Predicate<PlayerState> hasCutGem = crafted.or(s -> s.has(ItemID.SAPPHIRE));

		ItemRequirement mould = new ItemRequirement("Ring mould", 1, ItemID.RING_MOULD)
			.from("Dommik's Crafting Store, Al Kharid");
		ItemRequirement bar = new ItemRequirement("Gold bar", 1, ItemID.GOLD_BAR)
			.from("Mine and smelt gold ore in Al Kharid");
		ItemRequirement water = new ItemRequirement("Water rune", 1, ItemID.WATERRUNE)
			.orStaff(ItemID.STAFF_OF_WATER, ItemID.WATER_BATTLESTAFF, ItemID.MYSTIC_WATER_STAFF,
				ItemID.MUD_BATTLESTAFF, ItemID.MYSTIC_MUD_STAFF, ItemID.MIST_BATTLESTAFF,
				ItemID.MYSTIC_MIST_BATTLESTAFF, ItemID.STEAM_BATTLESTAFF, ItemID.MYSTIC_STEAM_BATTLESTAFF)
			.from("Free spawn in the Al Kharid mine");
		ItemRequirement cosmic = JewellerySteps.cosmicRune(runeShop);
		ItemRequirement chisel = JewellerySteps.chisel();
		ItemRequirement cut = new ItemRequirement("Cut sapphire", 1, ItemID.SAPPHIRE);

		return UimTask.builder()
			.id("ring-of-recoil")
			.name("Make Ring of recoil")
			.description("Craft a sapphire ring from scratch in Al Kharid and enchant it.")
			.iconItemId(ItemID.RING_OF_RECOIL)
			.level(Skill.MAGIC, 7)
			.level(Skill.CRAFTING, 20)
			.level(Skill.MINING, 40)
			.level(Skill.SMITHING, 40)
			.item(JewellerySteps.pickaxe()).item(chisel).item(mould).item(bar)
			.item(new ItemRequirement("Sapphire", 1, ItemID.SAPPHIRE, ItemID.UNCUT_SAPPHIRE)
				.from("Uncut, from the gem shop in " + gemShop))
			.item(water).item(cosmic)
			.note("Mining and Smithing are only needed to make the gold bar. Bring one and those steps are skipped.")
			.note("You need to be on the standard spellbook to enchant it.")
			.note("A ring shatters after dealing 40 damage, so consider collecting materials for several at once.")
			.step(JewellerySteps.buyPickaxe(hasOre))
			.step(JewellerySteps.takeRunes(water, new WorldPoint(3298, 3318, 0), 4, made))
			.step(JewellerySteps.buyChisel(hasCutGem))
			.step(JewellerySteps.buyMould(mould, crafted))
			.step(JewellerySteps.buyCosmicRune(runeShop, made))
			.step(JewellerySteps.mineGold(hasOre))
			.step(JewellerySteps.smelt("gold", ItemID.GOLD_ORE, hasBar))
			.step(JewellerySteps.buySapphire(gemShop, "Sapphire", hasCutGem.or(s -> s.has(ItemID.UNCUT_SAPPHIRE))))
			.step(TaskStep.builder()
				.id("cut-sapphire").section("Sapphire")
				.text("Use the chisel on the uncut sapphire.")
				.requirement(chisel).requirement(new ItemRequirement("Uncut sapphire", 1, ItemID.UNCUT_SAPPHIRE))
				.useItem(ItemID.CHISEL).useItem(ItemID.UNCUT_SAPPHIRE)
				.doneWhen(hasCutGem)
				.build())
			.step(JewellerySteps.furnace("craft-ring", "Ring", "Use the gold bar on a furnace and make a sapphire ring.")
				.requirement(bar).requirement(cut).requirement(mould)
				.useItem(ItemID.GOLD_BAR)
				.doneWhen(crafted)
				.build())
			.step(TaskStep.builder()
				.id("enchant").section("Ring")
				.text("Cast Lvl-1 Enchant on the sapphire ring.")
				.requirement(water).requirement(cosmic)
				.useItem(ItemID.SAPPHIRE_RING)
				.doneWhen(made)
				.build())
			.completeWhen(made)
			.build();
	}
}
