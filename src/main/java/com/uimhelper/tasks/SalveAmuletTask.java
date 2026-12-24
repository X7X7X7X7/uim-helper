package com.uimhelper.tasks;

import com.uimhelper.task.ItemRequirement;
import com.uimhelper.task.PlayerState;
import com.uimhelper.task.TaskStep;
import com.uimhelper.task.UimTask;
import com.uimhelper.task.Zone;
import java.util.List;
import java.util.function.Predicate;
import net.runelite.api.Quest;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;

/**
 * Uses the cart tunnels that lead straight to the crystals once Haunted Mine is complete.
 * https://oldschool.runescape.wiki/w/Salve_amulet_(e)
 */
final class SalveAmuletTask
{
	private static final Zone MINE_ENTRANCE = new Zone(3404, 9628, 3439, 9662, 0);
	private static final Zone CRYSTALS = new Zone(2762, 4418, 2810, 4450, 0);

	/** Plain amulets, including imbued ones, which the diary also works on. */
	private static final int[] AMULET = {
		ItemID.CRYSTALSHARD_NECKLACE, ItemID.NZONE_SALVE_AMULET, ItemID.SW_SALVE_AMULET, ItemID.PVPA_SALVE_AMULET};
	private static final int[] ENCHANTED = {
		ItemID.LOTR_CRYSTALSHARD_NECKLACE_UPGRADE, ItemID.NZONE_SALVE_AMULET_E, ItemID.SW_SALVE_AMULET_E,
		ItemID.PVPA_SALVE_AMULET_E};

	private SalveAmuletTask()
	{
	}

	static UimTask create()
	{
		Predicate<PlayerState> enchanted = s -> s.has(ENCHANTED);
		Predicate<PlayerState> hasAmulet = enchanted.or(s -> s.has(AMULET));
		Predicate<PlayerState> hasShard = hasAmulet.or(s -> s.has(ItemID.CRYSTALSHARD_NECKLACE_UNSTRUNG));

		ItemRequirement chisel = new ItemRequirement("Chisel", 1, ItemID.CHISEL).from("Al Kharid General Store");
		ItemRequirement ball = new ItemRequirement("Ball of wool", 1, ItemID.BALL_OF_WOOL)
			.from("Aemad's Adventuring Supplies, East Ardougne (2 coins)");
		ItemRequirement shard = new ItemRequirement("Salve shard", 1, ItemID.CRYSTALSHARD_NECKLACE_UNSTRUNG)
			.from("Crystal outcrops, Abandoned Mine");
		ItemRequirement diary = new ItemRequirement("Tarn's diary", 1, ItemID.LOTR_DIARY)
			.from("Any bookcase in your house");
		ItemRequirement amulet = new ItemRequirement("Salve amulet", 1, AMULET);

		return UimTask.builder()
			.id("salve-amulet-e")
			.name("Make Salve amulet (e)")
			.description("Cut a salve shard, string it, then enchant it with Tarn's diary from your house.")
			.iconItemId(ItemID.LOTR_CRYSTALSHARD_NECKLACE_UPGRADE)
			.quest(Quest.HAUNTED_MINE)
			.quest(Quest.LAIR_OF_TARN_RAZORLOR)
			.item(chisel).item(ball).item(shard).item(diary)
			.note("Your house needs a bookcase. The diary only appears there after the Lair of Tarn Razorlor.")
			.note("Climbing the mine cart takes 15 Agility. Without it, run around to the cart tunnels on the west "
				+ "side and enter the northern one.")
			.note("To make spares, cut several shards in one trip and bring a ball of wool for each.")
			.step(TaskStep.builder()
				.id("buy-chisel").section("Supplies")
				.text("Buy a chisel from the Al Kharid General Store.")
				.travelTip("Amulet of glory to Al Kharid").travelTip("Ring of dueling to the Emir's Arena")
				.location(new WorldPoint(3315, 3182, 0)).npcName("Shop keeper")
				.requirement(Items.coins(1))
				.doneWhen(hasShard.or(chisel::isMet))
				.build())
			.step(TaskStep.builder()
				.id("buy-wool").section("Supplies")
				.text("Buy a ball of wool from Aemad's shop in East Ardougne (2 coins).")
				.travelTip("Ardougne Teleport").travelTip("Ardougne cloak")
				.location(new WorldPoint(2613, 3292, 0)).npc(NpcID.AEMAD).npc(NpcID.KORTAN)
				.requirement(Items.coins(2))
				.doneWhen(hasAmulet.or(ball::isMet))
				.build())
			.step(TaskStep.builder()
				.id("enter-mine").section("Salve shard")
				.text("At the Abandoned Mine, climb over the mine cart and crawl down the cart tunnel behind it.")
				.travelTip("Fairy ring BIP, then the river shortcut (50 Agility) and run south")
				.travelTip("Morytania legs to Burgh de Rott, then the fence shortcut (25 Agility)")
				.location(new WorldPoint(3440, 3232, 0)).matchDistance(8)
				.object(ObjectID.HAUNTEDMINE_OBSTACLE_CART).object(ObjectID.HAUNTEDMINE_SECONDARY_ENTRANCE)
				.requirement(chisel)
				.doneWhen(hasShard.or(MINE_ENTRANCE.occupied()).or(CRYSTALS.occupied()))
				.build())
			.step(TaskStep.builder()
				.id("crystal-tunnel").section("Salve shard")
				.text("Crawl through the other cart tunnel, just south of where you come in.")
				.location(new WorldPoint(3435, 9634, 0))
				.object(ObjectID.HAUNTEDMINE_CRYSTALSHORTCUT_ENTRANCE)
				.doneWhen(hasShard.or(CRYSTALS.occupied()))
				.build())
			.step(TaskStep.builder()
				.id("cut-shard").section("Salve shard")
				.text("Use the chisel on a crystal outcrop.")
				.location(new WorldPoint(2797, 4431, 0))
				.object(ObjectID.CRYSTALCORNER).object(ObjectID.CRYSTALEDGING).object(ObjectID.LARGECRYSTALS)
				.useItem(ItemID.CHISEL)
				.requirement(chisel)
				.doneWhen(hasShard)
				.build())
			.step(TaskStep.builder()
				.id("string-amulet").section("Make and enchant")
				.text("Use the salve shard on the ball of wool.")
				.useItem(ItemID.CRYSTALSHARD_NECKLACE_UNSTRUNG).useItem(ItemID.BALL_OF_WOOL)
				.requirement(shard).requirement(ball)
				.doneWhen(hasAmulet)
				.build())
			.step(TaskStep.builder()
				.id("take-diary").section("Make and enchant")
				.text("Go to your house, search a bookcase and take The Diary of Tarn Razorlor.")
				.travelTip("Teleport to House")
				.object(ObjectID.POH_BOOKCASE1).object(ObjectID.POH_BOOKCASE2).object(ObjectID.POH_BOOKCASE3)
				.doneWhen(enchanted.or(diary::isMet))
				.build())
			.step(TaskStep.builder()
				.id("enchant").section("Make and enchant")
				.text("Use Tarn's diary on the salve amulet.")
				.useItem(ItemID.LOTR_DIARY).useItemIds(List.of(ItemID.CRYSTALSHARD_NECKLACE,
					ItemID.NZONE_SALVE_AMULET, ItemID.SW_SALVE_AMULET, ItemID.PVPA_SALVE_AMULET))
				.requirement(diary).requirement(amulet)
				.doneWhen(enchanted)
				.build())
			.completeWhen(enchanted)
			.build();
	}
}
