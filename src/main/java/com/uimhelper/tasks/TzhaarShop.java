package com.uimhelper.tasks;

/**
 * Prices in the TzHaar shops while wearing Karamja gloves. They sell at 130% of an item's value and buy
 * at 35%, and each item bought or sold moves the price by 2%, with a floor of 10% when selling to them.
 * https://oldschool.runescape.wiki/w/TzHaar-Mej-Roh%27s_Rune_Store
 */
final class TzhaarShop
{
	/**
	 * What a chaos rune sells for in bulk. The first 13 pay more, from 31 down, but counting them all at the
	 * floor price keeps the total safe to rely on at any point while selling.
	 */
	static final int CHAOS_RUNE_PRICE = 9;

	/** Something the ore and gem shop sells: its value, and how many it has when fully stocked. */
	enum Stock
	{
		COAL(45, 20),
		MITHRIL_ORE(162, 4),
		ADAMANTITE_ORE(400, 2),
		SAPPHIRE(25, 16),
		RUBY(100, 8),
		DIAMOND(200, 6);

		final int value;
		final int stock;

		Stock(int value, int stock)
		{
			this.value = value;
			this.stock = stock;
		}

		/** Tokkul for this many, buying the shop out each time it is fully stocked. */
		long cost(int amount)
		{
			return amount / stock * costFromFullStock(stock) + costFromFullStock(amount % stock);
		}

		/** How many times the shop has to be fully stocked. */
		int restocks(int amount)
		{
			return divideUp(amount, stock);
		}

		private long costFromFullStock(int amount)
		{
			long total = 0;
			for (int bought = 0; bought < amount; bought++)
			{
				total += value * (130 + 2 * bought) / 100;
			}
			return total;
		}
	}

	private TzhaarShop()
	{
	}

	/** Chaos runes to sell for at least this much Tokkul. */
	static int chaosRunesFor(long tokkul)
	{
		return Math.toIntExact((tokkul + CHAOS_RUNE_PRICE - 1) / CHAOS_RUNE_PRICE);
	}

	static int divideUp(int amount, int by)
	{
		return (amount + by - 1) / by;
	}
}
