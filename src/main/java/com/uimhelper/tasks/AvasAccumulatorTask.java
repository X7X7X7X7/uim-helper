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

/** https://oldschool.runescape.wiki/w/Ava%27s_accumulator */
final class AvasAccumulatorTask
{
	private static final Zone SECRET_ROOM = new Zone(3090, 3354, 3096, 3363, 0);

	private AvasAccumulatorTask()
	{
	}

	static UimTask create()
	{
		Predicate<PlayerState> made = s -> s.has(ItemID.ANMA_50_REWARD);
		Predicate<PlayerState> hasAttractor = s -> s.has(ItemID.ANMA_30_REWARD);
		ItemRequirement arrows = new ItemRequirement("Steel arrow", 75, ItemID.STEEL_ARROW)
			.from("Lowe's Archery Emporium, Varrock (from 12 coins each)");

		return UimTask.builder()
			.id("avas-accumulator")
			.name("Get Ava's accumulator")
			.description("Swap 75 steel arrows and 999 coins with Ava in Draynor Manor.")
			.iconItemId(ItemID.ANMA_50_REWARD)
			.level(Skill.RANGED, 50)
			.quest(Quest.ANIMAL_MAGNETISM)
			.item(arrows)
			.item(Items.coins(999).from("Not needed if you still have Ava's attractor. The arrows cost extra"))
			.note("Arrow prices rise as you buy, so bring about 2,500 coins in total if you need everything.")
			.note("In a hurry? A Lost Property shop, such as the ones in Lumbridge and Falador, sells the "
				+ "accumulator for 7,000 coins.")
			.step(TaskStep.builder()
				.id("buy-arrows").section("Steel arrows")
				.text("Buy 75 steel arrows from Lowe in Varrock.")
				.travelTip("Varrock Teleport")
				.location(new WorldPoint(3235, 3424, 0)).npc(NpcID.LOWE)
				.requirement(arrows)
				.doneWhen(made.or(arrows::isMet))
				.build())
			.step(TaskStep.builder()
				.id("open-bookcase").section("Ava")
				.text("Search the bookcase in the west room of Draynor Manor to get into the secret room.")
				.travelTip("Draynor Manor Teleport").travelTip("Amulet of glory to Draynor Village")
				.location(new WorldPoint(3097, 3358, 0)).matchDistance(2)
				.object(ObjectID.HAUNTEDBOOKCASEL).object(ObjectID.HAUNTEDBOOKCASER)
				.doneWhen(made.or(SECRET_ROOM.occupied()))
				.build())
			.step(talkToAva("trade-coins", "Ask Ava for a new device. It costs 999 coins and the 75 steel arrows.")
				.requirement(arrows).requirement(Items.coins(999))
				.onlyWhen(hasAttractor.negate())
				.doneWhen(made)
				.build())
			.step(talkToAva("trade-attractor", "Ask Ava to upgrade your attractor with the 75 steel arrows.")
				.requirement(arrows).requirement(new ItemRequirement("Ava's attractor", 1, ItemID.ANMA_30_REWARD))
				.onlyWhen(hasAttractor)
				.doneWhen(made)
				.build())
			.completeWhen(made)
			.build();
	}

	private static TaskStep.TaskStepBuilder talkToAva(String id, String text)
	{
		return TaskStep.builder()
			.id(id).section("Ava").text(text)
			.location(new WorldPoint(3093, 3357, 0))
			.npc(NpcID.ANMA_ASSISTANT).npc(NpcID.ANMA_ASSISTANT_MULTI);
	}
}
