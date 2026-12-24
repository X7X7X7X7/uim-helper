package com.uimhelper.tasks;

import com.uimhelper.task.ItemRequirement;
import com.uimhelper.task.PlayerState;
import com.uimhelper.task.TaskStep;
import com.uimhelper.task.UimTask;
import java.util.function.Predicate;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.NpcID;

/**
 * Each pouch is made from the one before it, so the medium and large routes include the smaller ones.
 * https://oldschool.runescape.wiki/w/Large_fur_pouch
 */
final class FurPouchTask
{
	enum Size
	{
		SMALL, MEDIUM, LARGE
	}

	private static final int[] SMALL = {ItemID.HG_FURPOUCH_SMALL, ItemID.HG_FURPOUCH_SMALL_OPEN};
	private static final int[] MEDIUM = {ItemID.HG_FURPOUCH_MED, ItemID.HG_FURPOUCH_MED_OPEN};
	private static final int[] LARGE = {ItemID.HG_FURPOUCH_LARGE, ItemID.HG_FURPOUCH_LARGE_OPEN};

	private static final String HUNT = "Click a pit to set it (uses 1 log), tease a %s, then jump over the pit so it "
		+ "follows you in. Check the pit for its fur. You need %d %s; tatty fur doesn't count, so drop it. "
		+ "Cut more logs from nearby trees when you run out.";

	private FurPouchTask()
	{
	}

	static UimTask create(Size size)
	{
		boolean toMedium = size != Size.SMALL;
		boolean toLarge = size == Size.LARGE;

		Predicate<PlayerState> hasLarge = s -> s.has(LARGE);
		Predicate<PlayerState> hasMedium = hasLarge.or(s -> s.has(MEDIUM));
		Predicate<PlayerState> hasSmall = hasMedium.or(s -> s.has(SMALL));
		Predicate<PlayerState> goal = toLarge ? hasLarge : toMedium ? hasMedium : hasSmall;

		// Internally the larupia, graahk and kyatt are the "jaguar", "leopard" and "tiger".
		ItemRequirement larupiaFur = new ItemRequirement("Larupia fur", 4, ItemID.HUNTING_FUR_JAGUAR_PERFECT)
			.from("Spined larupia, Feldip Hunter area (31 Hunter)");
		ItemRequirement graahkFur = new ItemRequirement("Graahk fur", 3, ItemID.HUNTING_FUR_LEOPARD_PERFECT)
			.from("Horned graahk, Karamja Hunter area (41 Hunter)");
		ItemRequirement kyattFur = new ItemRequirement("Kyatt fur", 3, ItemID.HUNTING_FUR_TIGER_PERFECT)
			.from("Sabre-toothed kyatt, Rellekka Hunter area (55 Hunter)");

		// Once the last fur is collected the hunting tools can be dropped.
		Predicate<PlayerState> hunted = goal.or(toLarge ? hasMedium.and(kyattFur::isMet)
			: toMedium ? hasSmall.and(graahkFur::isMet) : larupiaFur::isMet);

		ItemRequirement needle = new ItemRequirement("Needle", 1, ItemID.NEEDLE, ItemID.COSTUMENEEDLE)
			.from("Dommik's Crafting Store, Al Kharid");
		ItemRequirement thread = new ItemRequirement("Thread (not with a costume needle)", 1,
			ItemID.THREAD, ItemID.COSTUMENEEDLE).from("Dommik's Crafting Store, Al Kharid");
		ItemRequirement axe = PitfallSteps.axe();
		ItemRequirement stick = PitfallSteps.stick();
		ItemRequirement knife = PitfallSteps.knife()
			.from("Free spawn at the Hunting expert's house, Feldip Hills");
		ItemRequirement logs = Items.logs().from("Trees beside each hunting spot");

		UimTask.UimTaskBuilder task = UimTask.builder()
			.id("fur-pouch-" + size.name().toLowerCase())
			.name("Craft " + size.name().charAt(0) + size.name().substring(1).toLowerCase() + " fur pouch")
			.iconItemId(toLarge ? ItemID.HG_FURPOUCH_LARGE : toMedium ? ItemID.HG_FURPOUCH_MED : ItemID.HG_FURPOUCH_SMALL)
			.level(Skill.HUNTER, toLarge ? 55 : toMedium ? 41 : 31)
			.level(Skill.CRAFTING, toLarge ? 65 : toMedium ? 50 : 35)
			.item(Items.coins(100).from("For the teasing stick, needle, thread and a cheap axe"))
			.item(needle).item(thread).item(axe).item(stick).item(knife).item(logs).item(larupiaFur)
			.completeWhen(goal);

		if (toLarge)
		{
			task.description("Holds 28 furs. Makes the small and medium pouches along the way.");
		}
		else
		{
			task.description(toMedium ? "Holds 21 furs. Makes the small pouch along the way." : "Holds 14 furs.");
		}
		if (toMedium)
		{
			task.item(graahkFur)
				.note("Keep your fur pouch closed while hunting. An open pouch picks up furs by itself, and furs "
					+ "inside it can't be counted by this plugin.");
		}
		if (toLarge)
		{
			task.item(kyattFur);
		}
		task.note("Teased animals hit back for up to 7, so bring some food.");

		task.step(TaskStep.builder()
				.id("buy-needle").section("Tools")
				.text("Buy a needle from Dommik in Al Kharid.")
				.travelTip("Amulet of glory to Al Kharid").travelTip("Ring of dueling to the Emir's Arena")
				.location(new WorldPoint(3321, 3194, 0)).npc(NpcID.DOMMIK)
				.requirement(Items.coins(1))
				.doneWhen(goal.or(needle::isMet))
				.build())
			.step(TaskStep.builder()
				.id("buy-thread").section("Tools")
				.text("Buy some thread from Dommik. A few is plenty.")
				.location(new WorldPoint(3321, 3194, 0)).npc(NpcID.DOMMIK)
				.requirement(Items.coins(3))
				.doneWhen(goal.or(thread::isMet))
				.build())
			.step(PitfallSteps.buyAxe(hunted))
			.step(PitfallSteps.buyStick(hunted))
			.step(TaskStep.builder()
				.id("take-knife").section("Tools")
				.text("Take the knife from the Hunting expert's house in the Feldip Hills.")
				.travelTip("Fairy ring AKS").travelTip("Feldip hills teleport scroll")
				.location(new WorldPoint(2523, 2916, 0))
				.groundItem(ItemID.KNIFE)
				.doneWhen(hunted.or(knife::isMet))
				.build());

		task.step(hunt("larupia", "Small fur pouch", "spined larupia", larupiaFur, NpcID.HUNTING_JAGUAR,
				new WorldPoint(2551, 2904, 0), hasSmall, stick, knife, logs)
				.travelTip("Fairy ring AKS").travelTip("Feldip hills teleport scroll")
				.build())
			.step(craft("small", "Small fur pouch", "larupia fur to make a small fur pouch (35 Crafting)",
				hasSmall, needle, thread, larupiaFur));

		if (toMedium)
		{
			task.step(hunt("graahk", "Medium fur pouch", "horned graahk", graahkFur, NpcID.HUNTING_LEOPARD,
					new WorldPoint(2770, 3003, 0), hasMedium, stick, knife, logs)
					.travelTip("Fairy ring CKR, then walk west")
					.build())
				.step(craft("medium", "Medium fur pouch", "graahk fur to upgrade to a medium fur pouch (50 Crafting)",
					hasMedium, needle, thread, graahkFur, new ItemRequirement("Small fur pouch", 1, SMALL)));
		}
		if (toLarge)
		{
			task.step(hunt("kyatt", "Large fur pouch", "sabre-toothed kyatt", kyattFur, NpcID.HUNTING_SNOW_TIGER,
					new WorldPoint(2725, 3770, 0), hasLarge, stick, knife, logs)
					.travelTip("Fairy ring DKS, then walk north").travelTip("Enchanted lyre to Rellekka")
					.build())
				.step(craft("large", "Large fur pouch", "kyatt fur to upgrade to a large fur pouch (65 Crafting)",
					hasLarge, needle, thread, kyattFur, new ItemRequirement("Medium fur pouch", 1, MEDIUM)));
		}
		return task.build();
	}

	private static TaskStep.TaskStepBuilder hunt(String id, String section, String animal, ItemRequirement fur,
		int npcId, WorldPoint location, Predicate<PlayerState> pouchMade, ItemRequirement... tools)
	{
		TaskStep.TaskStepBuilder step = TaskStep.builder()
			.id("hunt-" + id).section(section)
			.text(String.format(HUNT, animal, fur.getQuantity(), fur.getName().toLowerCase()))
			.location(location).npc(npcId)
			.doneWhen(pouchMade.or(fur::isMet));
		for (ItemRequirement tool : tools)
		{
			step.requirement(tool);
		}
		return step.requirement(fur);
	}

	private static TaskStep craft(String id, String section, String action, Predicate<PlayerState> pouchMade,
		ItemRequirement... materials)
	{
		TaskStep.TaskStepBuilder step = TaskStep.builder()
			.id("craft-" + id).section(section)
			.text("Use the needle on the " + action + ".")
			.useItem(ItemID.NEEDLE).useItem(ItemID.COSTUMENEEDLE)
			.doneWhen(pouchMade);
		for (ItemRequirement material : materials)
		{
			step.requirement(material);
			if (material.getName().endsWith(" fur"))
			{
				step.useItem(material.getIds()[0]);
			}
		}
		return step.build();
	}
}
