package com.uimhelper.tasks;

import com.uimhelper.task.ItemRequirement;
import com.uimhelper.task.PlayerState;
import com.uimhelper.task.TaskStep;
import com.uimhelper.task.UimTask;
import java.util.function.Predicate;
import net.runelite.api.Quest;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;

/** Assumes the player already has the synapse. https://oldschool.runescape.wiki/w/Purging_staff */
final class PurgingStaffTask
{
	private PurgingStaffTask()
	{
	}

	static UimTask create()
	{
		Predicate<PlayerState> made = s -> s.has(ItemID.PURGING_STAFF);
		ItemRequirement synapse = Items.synapse();
		ItemRequirement battlestaff = new ItemRequirement("Battlestaff", 1, ItemID.BATTLESTAFF)
			.from("Zaff's Superior Staffs, Varrock (7,000 coins)");
		ItemRequirement hammer = new ItemRequirement("Hammer", 1, ItemID.HAMMER, ItemID.IMCANDO_HAMMER)
			.from("Al Kharid General Store");
		ItemRequirement bar = new ItemRequirement("Iron bar", 1, ItemID.IRON_BAR)
			.from("Free spawn at Sunset Coast");

		return UimTask.builder()
			.id("purging-staff")
			.name("Make Purging staff")
			.description("Turn a tormented synapse you already have into a purging staff.")
			.iconItemId(ItemID.PURGING_STAFF)
			.level(Skill.CRAFTING, 74)
			.level(Skill.SMITHING, 55)
			.quest(Quest.WHILE_GUTHIX_SLEEPS)
			.item(synapse).item(battlestaff).item(hammer).item(bar)
			.note(Items.DURADELS_NOTES)
			.note("Zaff only sells battlestaves after What Lies Below. The Wizards' Guild and Baba Yaga on Lunar Isle "
				+ "sell them too.")
			.note("Can't get to Sunset Coast? Any iron bar and any anvil will do.")
			.note("Reverting the staff gives back only the synapse, not the battlestaff or bar.")
			.step(TaskStep.builder()
				.id("buy-battlestaff").section("Materials")
				.text("Buy a battlestaff from Zaff in Varrock (7,000 coins).")
				.travelTip("Varrock Teleport")
				.location(new WorldPoint(3202, 3434, 0)).npc(NpcID.ZAFF)
				.requirement(Items.coins(7000))
				.doneWhen(made.or(battlestaff::isMet))
				.build())
			.step(TaskStep.builder()
				.id("buy-hammer").section("Materials")
				.text("Buy a hammer from the Al Kharid General Store.")
				.travelTip("Amulet of glory to Al Kharid").travelTip("Ring of dueling to the Emir's Arena")
				.location(new WorldPoint(3315, 3182, 0)).npcName("Shop keeper")
				.requirement(Items.coins(1))
				.doneWhen(made.or(hammer::isMet))
				.build())
			.step(TaskStep.builder()
				.id("take-bar").section("Materials")
				.text("Take the iron bar at Sunset Coast. There is an anvil right beside it.")
				.travelTip("Quetzal to Sunset Coast")
				.location(new WorldPoint(1513, 2997, 0)).groundItem(ItemID.IRON_BAR)
				.doneWhen(made.or(bar::isMet))
				.build())
			.step(TaskStep.builder()
				.id("make-staff").section("Purging staff")
				.text("Use the tormented synapse on an anvil, with the other items in your inventory.")
				.location(new WorldPoint(1515, 2995, 0)).object(ObjectID.ANVIL).matchDistance(3)
				.requirement(synapse).requirement(battlestaff).requirement(bar).requirement(hammer)
				.useItem(ItemID.TORMENTED_SYNAPSE)
				.doneWhen(made)
				.build())
			.completeWhen(made)
			.build();
	}
}
