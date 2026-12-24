package com.uimhelper.tasks;

import com.uimhelper.task.ItemRequirement;
import com.uimhelper.task.PlayerState;
import com.uimhelper.task.TaskStep;
import java.util.function.Predicate;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.NpcID;

/** Woodcutting and hunting tools, mostly for the routes that use pitfall traps. */
final class PitfallSteps
{
	private PitfallSteps()
	{
	}

	static ItemRequirement axe()
	{
		return Items.axe().from("Bob's Brilliant Axes, Lumbridge");
	}

	static ItemRequirement stick()
	{
		return new ItemRequirement("Teasing stick or hunter's spear", 1,
			ItemID.HUNTING_TEASING_STICK, ItemID.HG_HUNTER_SPEAR).from("Aleck's Hunter Emporium, Yanille (60 coins)");
	}

	static ItemRequirement knife()
	{
		return new ItemRequirement("Knife", 1, ItemID.KNIFE, ItemID.FLETCHING_KNIFE);
	}

	static TaskStep buyAxe(Predicate<PlayerState> doneWhen)
	{
		return TaskStep.builder()
			.id("buy-axe").section("Tools")
			.text("Buy any axe from Bob in Lumbridge, so you can cut logs.")
			.travelTip("Lumbridge Home Teleport")
			.location(new WorldPoint(3231, 3203, 0)).npc(NpcID.BOB)
			.doneWhen(doneWhen.or(axe()::isMet))
			.build();
	}

	static TaskStep buyStick(Predicate<PlayerState> doneWhen)
	{
		return TaskStep.builder()
			.id("buy-stick").section("Tools")
			.text("Buy a teasing stick from Aleck in Yanille (60 coins).")
			.travelTip("Watchtower Teleport").travelTip("Ring of dueling to Castle Wars, then walk east")
			.location(new WorldPoint(2567, 3082, 0)).npc(NpcID.HUNTING_SHOP_OWNER_YANILLE)
			.requirement(Items.coins(60))
			.doneWhen(doneWhen.or(stick()::isMet))
			.build();
	}
}
