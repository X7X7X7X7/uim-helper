package com.uimhelper.tasks;

import com.uimhelper.GemShop;
import com.uimhelper.task.ItemRequirement;
import com.uimhelper.task.PlayerState;
import com.uimhelper.task.TaskStep;
import com.uimhelper.task.UimTask;
import com.uimhelper.task.Zone;
import java.util.function.Predicate;
import net.runelite.api.Quest;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.ObjectID;

/** https://oldschool.runescape.wiki/w/Sapphire_lantern */
final class SapphireLanternTask
{
	/** Upstairs in Lady Nadezhda Shadum's house, south-west Darkmeyer. */
	private static final Zone SHADUM_UPSTAIRS = new Zone(3603, 3329, 3623, 3349, 1);

	private static final int[] BULLSEYE = {
		ItemID.BULLSEYE_LANTERN_UNLIT, ItemID.BULLSEYE_LANTERN_LIT,
		ItemID.BULLSEYE_LANTERN_EMPTY, ItemID.BULLSEYE_LANTERN_NOLENS};
	private static final int[] SAPPHIRE_LANTERN = {
		ItemID.TOG_SAPPHIRE_LANTERN_UNLIT, ItemID.TOG_SAPPHIRE_LANTERN_LIT, ItemID.TOG_SAPPHIRE_LANTERN_EMPTY};

	private SapphireLanternTask()
	{
	}

	static UimTask create(GemShop gemShop)
	{
		Predicate<PlayerState> made = s -> s.has(SAPPHIRE_LANTERN);
		Predicate<PlayerState> lit = s -> s.has(ItemID.TOG_SAPPHIRE_LANTERN_LIT);
		Predicate<PlayerState> hasLantern = made.or(s -> s.has(BULLSEYE));
		Predicate<PlayerState> hasCutGem = made.or(s -> s.has(ItemID.SAPPHIRE));

		ItemRequirement lantern = new ItemRequirement("Bullseye lantern", 1, BULLSEYE)
			.from("Upstairs in Lady Nadezhda Shadum's house, Darkmeyer");
		ItemRequirement chisel = new ItemRequirement("Chisel", 1, ItemID.CHISEL).from("Al Kharid General Store");
		ItemRequirement tinderbox = new ItemRequirement("Tinderbox", 1, ItemID.TINDERBOX).from("Al Kharid General Store");
		ItemRequirement uncut = new ItemRequirement("Uncut sapphire", 1, ItemID.UNCUT_SAPPHIRE);
		ItemRequirement sapphire = new ItemRequirement("Sapphire", 1, ItemID.SAPPHIRE, ItemID.UNCUT_SAPPHIRE)
			.from("Uncut, from the gem shop in " + gemShop);

		return UimTask.builder()
			.id("sapphire-lantern")
			.name("Craft Sapphire lantern")
			.description("A lit sapphire lantern, starting from the free bullseye lantern spawn in Darkmeyer.")
			.iconItemId(ItemID.TOG_SAPPHIRE_LANTERN_LIT)
			.level(Skill.CRAFTING, 20)
			.level(Skill.FIREMAKING, 49)
			.quest(Quest.SINS_OF_THE_FATHER)
			.item(new ItemRequirement("Drakan's medallion (optional)", 1, ItemID.DRAKANS_MEDALLION))
			.item(Items.coins(27).from("Enough for the gem and both tools"))
			.item(lantern)
			.item(chisel)
			.item(tinderbox)
			.item(sapphire)
			.note("There is no need to take the glass lens out first. Using the sapphire on the lantern swaps "
				+ "the two, and the glass lens goes to your inventory, so keep one slot free.")
			.step(TaskStep.builder()
				.id("enter-house").section("Bullseye lantern")
				.text("Climb the staircase in Lady Nadezhda Shadum's house, in south-west Darkmeyer.")
				.travelTip("Drakan's medallion to Darkmeyer")
				.location(new WorldPoint(3613, 3338, 0))
				.object(ObjectID.DARKM_RICH_STAIRCASE_BOTTOM)
				.useItem(ItemID.DRAKANS_MEDALLION)
				.doneWhen(hasLantern.or(s -> SHADUM_UPSTAIRS.contains(s.getLocation())))
				.build())
			.step(TaskStep.builder()
				.id("take-lantern").section("Bullseye lantern")
				.text("Take the bullseye lantern. It respawns after about a minute.")
				.location(new WorldPoint(3613, 3337, 1))
				.groundItem(ItemID.BULLSEYE_LANTERN_UNLIT)
				.doneWhen(hasLantern)
				.build())
			.step(TaskStep.builder()
				.id("buy-chisel").section("Tools")
				.text("Buy a chisel from the Al Kharid General Store.")
				.travelTip("Amulet of glory to Al Kharid").travelTip("Ring of dueling to the Emir's Arena")
				.location(new WorldPoint(3315, 3182, 0)).npcName("Shop keeper")
				.requirement(Items.coins(1))
				.doneWhen(hasCutGem.or(chisel::isMet))
				.build())
			.step(TaskStep.builder()
				.id("buy-tinderbox").section("Tools")
				.text("Buy a tinderbox from the Al Kharid General Store.")
				.location(new WorldPoint(3315, 3182, 0)).npcName("Shop keeper")
				.requirement(Items.coins(1))
				.doneWhen(lit.or(tinderbox::isMet))
				.build())
			.step(JewellerySteps.buySapphire(gemShop, "Sapphire", hasCutGem.or(s -> s.has(ItemID.UNCUT_SAPPHIRE))))
			.step(TaskStep.builder()
				.id("cut-sapphire").section("Build it")
				.text("Use the chisel on the uncut sapphire.")
				.requirement(chisel).requirement(uncut)
				.useItem(ItemID.CHISEL).useItem(ItemID.UNCUT_SAPPHIRE)
				.doneWhen(hasCutGem)
				.build())
			.step(TaskStep.builder()
				.id("extinguish").section("Build it")
				.text("Extinguish the bullseye lantern. The lens can only be swapped while it is unlit.")
				.useItem(ItemID.BULLSEYE_LANTERN_LIT)
				.onlyWhen(s -> !made.test(s) && s.has(ItemID.BULLSEYE_LANTERN_LIT))
				.doneWhen(s -> !s.has(ItemID.BULLSEYE_LANTERN_LIT))
				.build())
			.step(TaskStep.builder()
				.id("insert-sapphire").section("Build it")
				.text("Use the cut sapphire on the bullseye lantern to swap out the glass lens.")
				.requirement(new ItemRequirement("Cut sapphire", 1, ItemID.SAPPHIRE)).requirement(lantern)
				.useItem(ItemID.SAPPHIRE).useItem(ItemID.BULLSEYE_LANTERN_UNLIT)
				.useItem(ItemID.BULLSEYE_LANTERN_EMPTY).useItem(ItemID.BULLSEYE_LANTERN_NOLENS)
				.doneWhen(made)
				.build())
			.step(TaskStep.builder()
				.id("fill-lantern").section("Build it")
				.text("This lantern is empty. Use swamp tar on the lamp oil still in the Chemist's house in Rimmington.")
				.location(new WorldPoint(2933, 3210, 0))
				.requirement(new ItemRequirement("Swamp tar", 1, ItemID.SWAMP_TAR))
				.useItem(ItemID.SWAMP_TAR)
				.onlyWhen(s -> s.has(ItemID.TOG_SAPPHIRE_LANTERN_EMPTY)
					&& !s.has(ItemID.TOG_SAPPHIRE_LANTERN_UNLIT, ItemID.TOG_SAPPHIRE_LANTERN_LIT))
				.doneWhen(s -> !s.has(ItemID.TOG_SAPPHIRE_LANTERN_EMPTY))
				.build())
			.step(TaskStep.builder()
				.id("light-lantern").section("Build it")
				.text("Use the tinderbox on the sapphire lantern to light it.")
				.requirement(tinderbox)
				.useItem(ItemID.TINDERBOX).useItem(ItemID.TOG_SAPPHIRE_LANTERN_UNLIT)
				.doneWhen(lit)
				.build())
			.completeWhen(lit)
			.build();
	}
}
