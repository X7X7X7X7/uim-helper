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
import net.runelite.api.gameval.ObjectID;

/** Assumes the player already has the synapse. https://oldschool.runescape.wiki/w/Scorching_bow */
final class ScorchingBowTask
{
	private ScorchingBowTask()
	{
	}

	static UimTask create()
	{
		Predicate<PlayerState> made = s -> s.has(ItemID.SCORCHING_BOW);
		Predicate<PlayerState> hasLongbow = made.or(s -> s.has(ItemID.UNSTRUNG_MAGIC_LONGBOW));
		Predicate<PlayerState> hasLogs = hasLongbow.or(s -> s.has(ItemID.MAGIC_LOGS));

		ItemRequirement synapse = Items.synapse();
		ItemRequirement axe = PitfallSteps.axe();
		ItemRequirement knife = PitfallSteps.knife().from("Free spawn in the Lumbridge Castle kitchen");
		ItemRequirement logs = new ItemRequirement("Magic logs", 1, ItemID.MAGIC_LOGS)
			.from("Magic trees by the Mage Training Arena");
		ItemRequirement longbow = new ItemRequirement("Magic longbow (u)", 1, ItemID.UNSTRUNG_MAGIC_LONGBOW)
			.from("Fletched from the magic logs");

		return UimTask.builder()
			.id("scorching-bow")
			.name("Make Scorching bow")
			.description("Turn a tormented synapse you already have into a scorching bow.")
			.iconItemId(ItemID.SCORCHING_BOW)
			.level(Skill.WOODCUTTING, 75)
			.level(Skill.FLETCHING, 85)
			.quest(Quest.WHILE_GUTHIX_SLEEPS)
			.item(synapse).item(axe).item(knife).item(logs).item(longbow)
			.note(Items.DURADELS_NOTES)
			.note("The 75 Woodcutting and 85 Fletching are for making the longbow. If you bring a magic longbow (u), you "
				+ "only need 74 Fletching.")
			.note("Leave the longbow unstrung. A finished magic longbow won't work.")
			.note("Reverting the bow gives back only the synapse, not the longbow.")
			.step(PitfallSteps.buyAxe(hasLogs))
			.step(TaskStep.builder()
				.id("take-knife").section("Tools")
				.text("Take the knife from the Lumbridge Castle kitchen.")
				.travelTip("Lumbridge Home Teleport")
				.location(new WorldPoint(3205, 3214, 0)).groundItem(ItemID.KNIFE)
				.doneWhen(hasLongbow.or(knife::isMet))
				.build())
			.step(TaskStep.builder()
				.id("cut-logs").section("Magic longbow (u)")
				.text("Cut magic logs from the trees by the Mage Training Arena.")
				.travelTip("Ring of dueling to the Emir's Arena, then walk north-east")
				.location(new WorldPoint(3357, 3312, 0)).object(ObjectID.MAGICTREE)
				.requirement(axe)
				.doneWhen(hasLogs)
				.build())
			.step(TaskStep.builder()
				.id("fletch-longbow").section("Magic longbow (u)")
				.text("Use the knife on the magic logs and make a magic longbow (u). Don't string it.")
				.requirement(knife).requirement(logs)
				.useItem(ItemID.KNIFE).useItem(ItemID.FLETCHING_KNIFE).useItem(ItemID.MAGIC_LOGS)
				.doneWhen(hasLongbow)
				.build())
			.step(TaskStep.builder()
				.id("make-bow").section("Scorching bow")
				.text("Use the tormented synapse on the magic longbow (u).")
				.requirement(synapse).requirement(longbow)
				.useItem(ItemID.TORMENTED_SYNAPSE).useItem(ItemID.UNSTRUNG_MAGIC_LONGBOW)
				.doneWhen(made)
				.build())
			.completeWhen(made)
			.build();
	}
}
