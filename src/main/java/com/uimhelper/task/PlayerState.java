package com.uimhelper.task;

import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import lombok.Value;
import net.runelite.api.Quest;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;

/**
 * Immutable snapshot of everything the routes look at. A UIM has no bank, so only the
 * inventory and worn equipment are counted.
 */
@Value
public class PlayerState
{
	Map<Integer, Integer> items;
	Map<Skill, Integer> levels;
	Set<Quest> finishedQuests;
	Map<Integer, Integer> varbits;
	/** Empty inventory slots. */
	int freeSlots;
	@Nullable
	WorldPoint location;

	public int count(int... ids)
	{
		int total = 0;
		for (int id : ids)
		{
			total += items.getOrDefault(id, 0);
		}
		return total;
	}

	public boolean has(int... ids)
	{
		return count(ids) > 0;
	}

	public int varbit(int id)
	{
		return varbits.getOrDefault(id, 0);
	}

	public int level(Skill skill)
	{
		return levels.getOrDefault(skill, 1);
	}
}
