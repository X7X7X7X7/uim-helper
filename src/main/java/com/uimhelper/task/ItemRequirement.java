package com.uimhelper.task;

import lombok.Getter;

/** An item, or any one of several interchangeable items, that the player needs to be carrying. */
@Getter
public class ItemRequirement
{
	private final String name;
	private final int quantity;
	/** The first id is used for the icon; all ids count towards the quantity. */
	private final int[] ids;
	private String source = "";
	/** Items that stand in for any quantity, such as an elemental staff for runes. */
	private int[] substitutes = {};

	public ItemRequirement(String name, int quantity, int... ids)
	{
		if (ids.length == 0 || quantity < 1)
		{
			throw new IllegalArgumentException("Item requirement needs an id and a quantity: " + name);
		}
		this.name = name;
		this.quantity = quantity;
		this.ids = ids;
	}

	/** Where to get it, shown in the sidebar. */
	public ItemRequirement from(String source)
	{
		this.source = source;
		return this;
	}

	/** Staves that supply this rune for free. */
	public ItemRequirement orStaff(int... staffIds)
	{
		substitutes = staffIds;
		return this;
	}

	/** How many are held, up to the quantity needed. */
	public int count(PlayerState state)
	{
		return state.has(substitutes) ? quantity : Math.min(state.count(ids), quantity);
	}

	public boolean isMet(PlayerState state)
	{
		return count(state) >= quantity;
	}

	public String label()
	{
		return quantity > 1 ? quantity + " x " + name : name;
	}
}
