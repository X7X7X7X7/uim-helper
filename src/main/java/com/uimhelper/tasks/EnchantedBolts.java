package com.uimhelper.tasks;

import com.uimhelper.tasks.TzhaarShop.Stock;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import net.runelite.api.gameval.ItemID;

/** The three recipes. One bar makes 10 bolts, one gem makes 12 tips, and one spell enchants 10 bolts. */
@RequiredArgsConstructor
enum EnchantedBolts
{
	SAPPHIRE("Sapphire", "Mithril", 4, Stock.MITHRIL_ORE, Stock.SAPPHIRE, 53, 56, 20, 7,
		ItemID.MITHRIL_ORE, ItemID.MITHRIL_BAR, ItemID.UNCUT_SAPPHIRE, ItemID.SAPPHIRE,
		ItemID.XBOWS_CROSSBOW_BOLTS_MITHRIL_UNFEATHERED, ItemID.XBOWS_CROSSBOW_BOLTS_MITHRIL,
		ItemID.XBOWS_BOLT_TIPS_SAPPHIRE, ItemID.XBOWS_CROSSBOW_BOLTS_MITHRIL_TIPPED_SAPPHIRE,
		ItemID.XBOWS_CROSSBOW_BOLTS_MITHRIL_TIPPED_SAPPHIRE_ENCHANTED,
		Map.of(ItemID.WATERRUNE, 1, ItemID.MINDRUNE, 1, ItemID.COSMICRUNE, 1)),
	RUBY("Ruby", "Adamant", 6, Stock.ADAMANTITE_ORE, Stock.RUBY, 73, 63, 34, 49,
		ItemID.ADAMANTITE_ORE, ItemID.ADAMANTITE_BAR, ItemID.UNCUT_RUBY, ItemID.RUBY,
		ItemID.XBOWS_CROSSBOW_BOLTS_ADAMANTITE_UNFEATHERED, ItemID.XBOWS_CROSSBOW_BOLTS_ADAMANTITE,
		ItemID.XBOWS_BOLT_TIPS_RUBY, ItemID.XBOWS_CROSSBOW_BOLTS_ADAMANTITE_TIPPED_RUBY,
		ItemID.XBOWS_CROSSBOW_BOLTS_ADAMANTITE_TIPPED_RUBY_ENCHANTED,
		Map.of(ItemID.FIRERUNE, 5, ItemID.BLOODRUNE, 1, ItemID.COSMICRUNE, 1)),
	DIAMOND("Diamond", "Adamant", 6, Stock.ADAMANTITE_ORE, Stock.DIAMOND, 73, 65, 43, 57,
		ItemID.ADAMANTITE_ORE, ItemID.ADAMANTITE_BAR, ItemID.UNCUT_DIAMOND, ItemID.DIAMOND,
		ItemID.XBOWS_CROSSBOW_BOLTS_ADAMANTITE_UNFEATHERED, ItemID.XBOWS_CROSSBOW_BOLTS_ADAMANTITE,
		ItemID.XBOWS_BOLT_TIPS_DIAMOND, ItemID.XBOWS_CROSSBOW_BOLTS_ADAMANTITE_TIPPED_DIAMOND,
		ItemID.XBOWS_CROSSBOW_BOLTS_ADAMANTITE_TIPPED_DIAMOND_ENCHANTED,
		Map.of(ItemID.EARTHRUNE, 10, ItemID.LAWRUNE, 2, ItemID.COSMICRUNE, 1));

	static final int BOLTS_PER_BAR = 10;
	static final int TIPS_PER_GEM = 12;
	static final int BOLTS_PER_CAST = 10;

	final String gemName;
	final String metal;
	final int coalPerBar;
	final Stock oreStock;
	final Stock gemStock;
	final int smithing;
	final int fletching;
	final int crafting;
	final int magic;
	final int oreId;
	final int barId;
	final int uncutId;
	final int cutId;
	final int unfinishedId;
	final int boltId;
	final int tipId;
	final int gemBoltId;
	final int enchantedId;
	/** Rune id to amount, for each cast. */
	final Map<Integer, Integer> runes;

	String oreName()
	{
		return this == SAPPHIRE ? "Mithril ore" : "Adamantite ore";
	}

	String barName()
	{
		return this == SAPPHIRE ? "Mithril bar" : "Adamantite bar";
	}
}
