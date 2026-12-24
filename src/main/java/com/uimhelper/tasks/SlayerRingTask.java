package com.uimhelper.tasks;

import com.uimhelper.task.ItemRequirement;
import com.uimhelper.task.PlayerState;
import com.uimhelper.task.TaskStep;
import com.uimhelper.task.UimTask;
import java.util.List;
import java.util.function.Predicate;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.VarbitID;

/** https://oldschool.runescape.wiki/w/Slayer_ring */
final class SlayerRingTask
{
	private SlayerRingTask()
	{
	}

	static UimTask create()
	{
		Predicate<PlayerState> made = s -> s.has(ItemID.SLAYER_RING_8, ItemID.SLAYER_RING_ETERNAL);
		Predicate<PlayerState> hasBar = made.or(s -> s.has(ItemID.GOLD_BAR));
		Predicate<PlayerState> hasOre = hasBar.or(s -> s.has(ItemID.GOLD_ORE));

		ItemRequirement gem = new ItemRequirement("Enchanted gem", 1, ItemID.SLAYER_GEM)
			.from("Any Slayer master (1 coin)");
		ItemRequirement mould = new ItemRequirement("Ring mould", 1, ItemID.RING_MOULD)
			.from("Dommik's Crafting Store, Al Kharid");
		ItemRequirement bar = new ItemRequirement("Gold bar", 1, ItemID.GOLD_BAR)
			.from("Mine and smelt gold ore in Al Kharid");

		return UimTask.builder()
			.id("slayer-ring")
			.name("Make Slayer ring")
			.description("Craft a full slayer ring (8) for its Slayer teleports.")
			.iconItemId(ItemID.SLAYER_RING_8)
			.level(Skill.CRAFTING, 75)
			.level(Skill.MINING, 40)
			.level(Skill.SMITHING, 40)
			.varbit(VarbitID.SLAYER_RING_UNLOCKED)
			.item(gem).item(JewellerySteps.pickaxe()).item(mould).item(bar)
			.note("Crafting them needs the Ring bling unlock, a one-time 150 Slayer reward points.")
			.note("Without 75 Crafting or the unlock, any Slayer master sells a finished ring for 75 points.")
			.note("Mining and Smithing are only needed to make the gold bar. Bring one and those steps are skipped.")
			.note("A used-up ring leaves its enchanted gem behind, so keep it for the next one.")
			.step(slayerMaster("unlock", "Buy the Ring bling unlock from any Slayer master's rewards (150 points). "
					+ "Turael or Aya in Burthorpe is marked.")
				.onlyWhen(s -> s.varbit(VarbitID.SLAYER_RING_UNLOCKED) == 0)
				.doneWhen(made)
				.build())
			.step(slayerMaster("buy-gem", "Buy an enchanted gem from any Slayer master (1 coin).")
				.requirement(Items.coins(1))
				.doneWhen(made.or(gem::isMet))
				.build())
			.step(JewellerySteps.buyPickaxe(hasOre))
			.step(JewellerySteps.buyMould(mould, made))
			.step(JewellerySteps.mineGold(hasOre))
			.step(JewellerySteps.smelt("gold", ItemID.GOLD_ORE, hasBar))
			.step(JewellerySteps.furnace("craft-ring", "Ring", "Use the gold bar on a furnace and make a slayer ring.")
				.requirement(bar).requirement(gem).requirement(mould)
				.useItem(ItemID.GOLD_BAR)
				.doneWhen(made)
				.build())
			.completeWhen(made)
			.build();
	}

	private static TaskStep.TaskStepBuilder slayerMaster(String id, String text)
	{
		return TaskStep.builder()
			.id(id).section("Slayer master").text(text)
			.travelTip("Games necklace to Burthorpe")
			.location(new WorldPoint(2931, 3536, 0))
			.npcIds(List.of(NpcID.SLAYER_MASTER_1, NpcID.SLAYER_MASTER_1_TUREAL, NpcID.SLAYER_MASTER_1_AYA,
				NpcID.WGS_HEROES_TUREAL, NpcID.WGS_SLAYER_MASTER_1_TUREAL));
	}
}
