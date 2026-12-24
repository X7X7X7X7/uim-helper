package com.uimhelper.tasks;

import com.uimhelper.tasks.TzhaarShop.Stock;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

/** Checked against the prices on the wiki's shop pages. */
public class TzhaarShopTest
{
	@Test
	public void firstItemMatchesTheListedPrice()
	{
		assertEquals(520, Stock.ADAMANTITE_ORE.cost(1));
		assertEquals(210, Stock.MITHRIL_ORE.cost(1));
		assertEquals(58, Stock.COAL.cost(1));
		assertEquals(32, Stock.SAPPHIRE.cost(1));
		assertEquals(130, Stock.RUBY.cost(1));
		assertEquals(260, Stock.DIAMOND.cost(1));
	}

	@Test
	public void pricesMoveByTwoPercentAndResetInAFreshShop()
	{
		assertEquals(520 + 528, Stock.ADAMANTITE_ORE.cost(2));
		assertEquals(520 + 528 + 520, Stock.ADAMANTITE_ORE.cost(3));
	}

	@Test
	public void chaosRunesRoundUp()
	{
		assertEquals(0, TzhaarShop.chaosRunesFor(0));
		assertEquals(1, TzhaarShop.chaosRunesFor(9));
		assertEquals(2, TzhaarShop.chaosRunesFor(10));
	}
}
