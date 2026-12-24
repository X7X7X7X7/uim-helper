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

/**
 * https://oldschool.runescape.wiki/w/Hunters%27_sunlight_crossbow
 * https://oldschool.runescape.wiki/w/Moonlight_antler_bolts
 */
final class SunlightCrossbowTask
{
	private static final int BOLTS_PER_ANTLER = 12;
	private static final Zone GUILD_BASEMENT = new Zone(1530, 9400, 1600, 9475, 0);
	private static final String HUNT = "Click a pit to set it (uses 1 log), tease a %s, then jump over the pit so it "
		+ "follows you in. Dismantle the trap for its antler.";

	private SunlightCrossbowTask()
	{
	}

	/** @param bolts how many moonlight antler bolts to end up with, or 0 for only the crossbow */
	static UimTask create(int bolts)
	{
		boolean wantBolts = bolts > 0;
		Predicate<PlayerState> hasCrossbow = s -> s.has(ItemID.HUNTING_CROSSBOW_SUNLIGHT);
		Predicate<PlayerState> hasSunAntler = hasCrossbow.or(s -> s.has(ItemID.HUNTING_ANTELOPESUN_HORN));
		Predicate<PlayerState> hasBolts = s -> s.count(ItemID.MOONLIGHT_ANTELOPE_BOLT) >= bolts;
		// Antlers still to be cut count for the bolts they will make.
		Predicate<PlayerState> hasMoonAntlers = s -> s.count(ItemID.MOONLIGHT_ANTELOPE_BOLT)
			+ s.count(ItemID.HUNTING_ANTELOPEMOON_HORN) * BOLTS_PER_ANTLER >= bolts;
		Predicate<PlayerState> hunted = hasSunAntler.and(hasMoonAntlers);
		Predicate<PlayerState> complete = hasCrossbow.and(hasBolts);

		int antlers = (bolts + BOLTS_PER_ANTLER - 1) / BOLTS_PER_ANTLER;
		ItemRequirement axe = PitfallSteps.axe();
		ItemRequirement stick = PitfallSteps.stick();
		ItemRequirement knife = PitfallSteps.knife().from("Free spawn in Civitas illa Fortis");
		ItemRequirement logs = Items.logs().from("Trees or roots beside each hunting spot");
		ItemRequirement chisel = JewellerySteps.chisel();
		ItemRequirement crossbow = new ItemRequirement("Hunters' crossbow", 1, ItemID.HUNTING_CROSSBOW)
			.from("Leon, Yanille (1,300 coins)");
		ItemRequirement sunAntler = new ItemRequirement("Sunlight antelope antler", 1, ItemID.HUNTING_ANTELOPESUN_HORN)
			.from("Sunlight antelope, Avium Savannah (72 Hunter)");

		UimTask.UimTaskBuilder task = UimTask.builder()
			.id("sunlight-crossbow")
			.name("Make Sunlight crossbow")
			.description(wantBolts ? "Make the crossbow, then " + bolts + " moonlight antler bolts to fire from it."
				: "Hunt a sunlight antelope and upgrade a hunters' crossbow with its antler.")
			.iconItemId(ItemID.HUNTING_CROSSBOW_SUNLIGHT)
			.level(Skill.HUNTER, wantBolts ? 91 : 72)
			.level(Skill.FLETCHING, 74)
			.quest(Quest.CHILDREN_OF_THE_SUN)
			.item(Items.coins(1400).from("For the crossbow, teasing stick, chisel and a cheap axe"))
			.item(axe).item(chisel).item(stick).item(crossbow).item(knife).item(logs).item(sunAntler)
			.completeWhen(complete);
		if (wantBolts)
		{
			task.item(new ItemRequirement("Moonlight antelope antler", antlers, ItemID.HUNTING_ANTELOPEMOON_HORN)
					.from("Moonlight antelope, Hunter Guild (91 Hunter)"))
				.note("Each moonlight antler makes 12 bolts. Change how many you want in the plugin settings, or set it "
					+ "to 0 for only the crossbow.")
				.note("Antlers don't stack. If you run out of space, chisel them into bolts as you go.");
		}
		task.note("Using the crossbow takes 66 Ranged and 50 Hunter.")
			.note("Antelopes hit back for up to 5 once teased, so bring some food.")
			.step(PitfallSteps.buyAxe(hasSunAntler))
			.step(TaskStep.builder()
				.id("buy-chisel").section("Tools")
				.text("Buy a chisel from the Al Kharid General Store.")
				.travelTip("Amulet of glory to Al Kharid").travelTip("Ring of dueling to the Emir's Arena")
				.location(new WorldPoint(3315, 3182, 0)).npcName("Shop keeper")
				.requirement(Items.coins(1))
				.doneWhen(complete.or(chisel::isMet))
				.build())
			.step(PitfallSteps.buyStick(hunted))
			.step(TaskStep.builder()
				.id("buy-crossbow").section("Tools")
				.text("Buy a hunters' crossbow from Leon, in the same shop as Aleck (1,300 coins).")
				.travelTip("Watchtower Teleport").travelTip("Ring of dueling to Castle Wars, then walk east")
				.location(new WorldPoint(2567, 3083, 0)).npc(NpcID.HUNTING_WEAPON_DESIGNER)
				.requirement(Items.coins(1300))
				.doneWhen(hasCrossbow.or(crossbow::isMet))
				.build())
			.step(TaskStep.builder()
				.id("take-knife").section("Tools")
				.text("Take the knife in Civitas illa Fortis.")
				.travelTip("Civitas illa Fortis Teleport").travelTip("Quetzal to Civitas illa Fortis")
				.location(new WorldPoint(1646, 3097, 0)).groundItem(ItemID.KNIFE)
				.doneWhen(hunted.or(knife::isMet))
				.build())
			.step(TaskStep.builder()
				.id("hunt-sunlight").section("Sunlight crossbow")
				.text(String.format(HUNT, "sunlight antelope") + " Cut logs from the trees nearby.")
				.travelTip("Fairy ring AJP, then walk east")
				.location(new WorldPoint(1745, 3010, 0)).npc(NpcID.SUNLIGHT_ANTELOPE)
				.requirement(stick).requirement(knife).requirement(logs).requirement(sunAntler)
				.doneWhen(hasSunAntler)
				.build())
			.step(TaskStep.builder()
				.id("upgrade-crossbow").section("Sunlight crossbow")
				.text("With a chisel in your inventory, use the sunlight antelope antler on the hunters' crossbow.")
				.requirement(chisel).requirement(crossbow).requirement(sunAntler)
				.useItem(ItemID.HUNTING_ANTELOPESUN_HORN).useItem(ItemID.HUNTING_CROSSBOW)
				.doneWhen(hasCrossbow)
				.build());
		if (wantBolts)
		{
			task.step(TaskStep.builder()
					.id("enter-guild").section("Moonlight bolts")
					.text("Go down the stairs in the Hunter Guild.")
					.travelTip("Quetzal to the Hunter Guild").travelTip("Quetzal whistle")
					.location(new WorldPoint(1558, 3047, 0)).object(ObjectID.HUNTERGUILD_STAIRS_DOWN01_COMBINED)
					.doneWhen(hasMoonAntlers.or(GUILD_BASEMENT.occupied()))
					.build())
				.step(TaskStep.builder()
					.id("hunt-moonlight").section("Moonlight bolts")
					.text(String.format(HUNT, "moonlight antelope") + " Get logs by using your knife on the roots nearby. "
						+ "You need " + antlers + " in total for " + bolts + " bolts.")
					.location(new WorldPoint(1558, 9421, 0)).npc(NpcID.MOONLIGHT_ANTELOPE)
					.requirement(stick).requirement(knife).requirement(logs)
					.doneWhen(hasMoonAntlers)
					.build())
				.step(TaskStep.builder()
					.id("make-bolts").section("Moonlight bolts")
					.text("Use the chisel on the moonlight antelope antlers.")
					.requirement(chisel)
					.requirement(new ItemRequirement("Moonlight antler bolts", bolts, ItemID.MOONLIGHT_ANTELOPE_BOLT))
					.useItem(ItemID.CHISEL).useItem(ItemID.HUNTING_ANTELOPEMOON_HORN)
					.doneWhen(hasBolts)
					.build());
		}
		return task.build();
	}
}
