package com.uimhelper.tasks;

import com.uimhelper.task.ItemRequirement;
import net.runelite.api.gameval.ItemID;

/** Items shared between routes. Methods, so each route can set its own quantity and source. */
final class Items
{
	static final String DURADELS_NOTES = "You need to have read Duradel's notes. After While Guthix Sleeps, get them "
		+ "by asking Kuradal about her father.";

	private Items()
	{
	}

	static ItemRequirement synapse()
	{
		return new ItemRequirement("Tormented synapse", 1, ItemID.TORMENTED_SYNAPSE)
			.from("You should already have this (tormented demon drop)");
	}

	static ItemRequirement coins(int amount)
	{
		return new ItemRequirement("Coins", amount, ItemID.COINS);
	}

	/** Pitfalls accept any logs except redwood and arctic pine. */
	static ItemRequirement logs()
	{
		return new ItemRequirement("Logs (not redwood or arctic pine)", 1,
			ItemID.LOGS, ItemID.ACHEY_TREE_LOGS, ItemID.OAK_LOGS, ItemID.WILLOW_LOGS, ItemID.TEAK_LOGS,
			ItemID.MAPLE_LOGS, ItemID.MAHOGANY_LOGS, ItemID.YEW_LOGS, ItemID.MAGIC_LOGS);
	}

	static ItemRequirement pickaxe()
	{
		return new ItemRequirement("Any pickaxe", 1,
			ItemID.BRONZE_PICKAXE, ItemID.IRON_PICKAXE, ItemID.STEEL_PICKAXE, ItemID.BLACK_PICKAXE,
			ItemID.MITHRIL_PICKAXE, ItemID.ADAMANT_PICKAXE, ItemID.RUNE_PICKAXE, ItemID.TRAIL_GILDED_PICKAXE,
			ItemID.DRAGON_PICKAXE, ItemID.DRAGON_PICKAXE_PRETTY, ItemID.ZALCANO_PICKAXE, ItemID._3A_PICKAXE,
			ItemID.INFERNAL_PICKAXE, ItemID.INFERNAL_PICKAXE_EMPTY, ItemID.CRYSTAL_PICKAXE,
			ItemID.CRYSTAL_PICKAXE_INACTIVE);
	}

	static ItemRequirement axe()
	{
		return new ItemRequirement("Any axe", 1,
			ItemID.BRONZE_AXE, ItemID.IRON_AXE, ItemID.STEEL_AXE, ItemID.BLACK_AXE, ItemID.MITHRIL_AXE,
			ItemID.ADAMANT_AXE, ItemID.RUNE_AXE, ItemID.TRAIL_GILDED_AXE, ItemID.DRAGON_AXE, ItemID._3A_AXE,
			ItemID.INFERNAL_AXE, ItemID.CRYSTAL_AXE, ItemID.BRONZE_AXE_2H, ItemID.IRON_AXE_2H,
			ItemID.STEEL_AXE_2H, ItemID.BLACK_AXE_2H, ItemID.MITHRIL_AXE_2H, ItemID.ADAMANT_AXE_2H,
			ItemID.RUNE_AXE_2H, ItemID.DRAGON_AXE_2H, ItemID.CRYSTAL_AXE_2H, ItemID._3A_AXE_2H);
	}
}
