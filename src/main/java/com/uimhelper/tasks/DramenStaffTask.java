package com.uimhelper.tasks;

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
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;

/** https://oldschool.runescape.wiki/w/Dramen_staff */
final class DramenStaffTask
{
	private static final Zone ENTRANA = new Zone(2798, 3327, 2878, 3394, 0);
	/** The ship drops the player on its deck, one level up. */
	private static final Zone ENTRANA_SHIP = new Zone(2798, 3327, 2878, 3394, 1);
	private static final Zone DUNGEON = new Zone(2817, 9722, 2879, 9784, 0);

	private DramenStaffTask()
	{
	}

	static UimTask create()
	{
		Predicate<PlayerState> made = s -> s.has(ItemID.DRAMEN_STAFF);
		Predicate<PlayerState> hasBranch = made.or(s -> s.has(ItemID.DRAMEN_BRANCH));
		Predicate<PlayerState> inDungeon = DUNGEON.occupied();
		Predicate<PlayerState> onEntrana = ENTRANA.occupied().or(ENTRANA_SHIP.occupied());

		ItemRequirement axe = Items.axe().from("Dropped by the zombies in the Entrana Dungeon");
		ItemRequirement branch = new ItemRequirement("Dramen branch", 1, ItemID.DRAMEN_BRANCH)
			.from("Dramen tree, Entrana Dungeon");
		ItemRequirement knife = new ItemRequirement("Knife", 1, ItemID.KNIFE, ItemID.FLETCHING_KNIFE)
			.from("Free spawn in the Lumbridge Castle kitchen");

		return UimTask.builder()
			.id("dramen-staff")
			.name("Craft Dramen staff")
			.description("Cut a branch under Entrana and carve it into a staff for using fairy rings.")
			.iconItemId(ItemID.DRAMEN_STAFF)
			.level(Skill.WOODCUTTING, 36)
			.level(Skill.CRAFTING, 31)
			.quest(Quest.LOST_CITY)
			.item(axe).item(branch).item(knife)
			.note("Entrana doesn't allow weapons or armour, and an axe counts as a weapon. Put yours somewhere safe "
				+ "before you sail.")
			.note("Bring a teleport. The dungeon ladder is one-way, and the only other exit is deep in the Wilderness.")
			.note("Going down the ladder drains almost all your Prayer, and there are greater demons on the way to "
				+ "the tree, so bring food.")
			.note("If you haven't killed the tree spirit (level 101) in Lost City yet, it attacks when you first chop.")
			.note("Cut a few extra branches while you're there to save a trip later.")
			.step(TaskStep.builder()
				.id("sail").section("Dramen branch")
				.text("With no weapons or armour on you, talk to a Monk of Entrana in Port Sarim and sail to Entrana.")
				.location(new WorldPoint(3047, 3236, 0))
				.npc(NpcID.SHIPMONK).npc(NpcID.SHIPMONK1_B).npc(NpcID.SHIPMONK1_C)
				.doneWhen(hasBranch.or(onEntrana).or(inDungeon))
				.build())
			.step(TaskStep.builder()
				.id("enter-dungeon").section("Dramen branch")
				.text("Climb down the ladder in the north-west of the island. You can only leave by teleporting.")
				.location(new WorldPoint(2820, 3374, 0)).object(ObjectID.ENTRANALADDERTOP)
				.doneWhen(hasBranch.or(inDungeon))
				.build())
			.step(TaskStep.builder()
				.id("get-axe").section("Dramen branch")
				.text("Kill the zombies until one drops an axe, then take it.")
				.location(new WorldPoint(2843, 9760, 0)).npcName("Zombie").matchDistance(30)
				.groundItem(ItemID.BRONZE_AXE).groundItem(ItemID.IRON_AXE)
				.doneWhen(hasBranch.or(axe::isMet))
				.build())
			.step(TaskStep.builder()
				.id("cut-branch").section("Dramen branch")
				.text("Chop a branch from the Dramen tree, past the greater demons.")
				.location(new WorldPoint(2861, 9735, 0)).object(ObjectID.DRAMENTREE)
				.requirement(axe)
				.doneWhen(hasBranch)
				.build())
			.step(TaskStep.builder()
				.id("take-knife").section("Staff")
				.text("Teleport out, then take the knife from the Lumbridge Castle kitchen.")
				.travelTip("Lumbridge Teleport")
				.location(new WorldPoint(3205, 3214, 0)).groundItem(ItemID.KNIFE)
				.doneWhen(made.or(knife::isMet))
				.build())
			.step(TaskStep.builder()
				.id("carve-staff").section("Staff")
				.text("Use the knife on the dramen branch.")
				.useItem(ItemID.KNIFE).useItem(ItemID.FLETCHING_KNIFE).useItem(ItemID.DRAMEN_BRANCH)
				.requirement(knife).requirement(branch)
				.doneWhen(made)
				.build())
			.completeWhen(made)
			.build();
	}
}
