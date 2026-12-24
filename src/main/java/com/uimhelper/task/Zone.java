package com.uimhelper.task;

import java.util.function.Predicate;
import lombok.Value;
import net.runelite.api.coords.WorldPoint;

/** An inclusive rectangle of tiles on one plane. */
@Value
public class Zone
{
	int minX;
	int minY;
	int maxX;
	int maxY;
	int plane;

	public boolean contains(WorldPoint point)
	{
		return point != null && point.getPlane() == plane
			&& point.getX() >= minX && point.getX() <= maxX
			&& point.getY() >= minY && point.getY() <= maxY;
	}

	/** True while the player is standing in this zone. */
	public Predicate<PlayerState> occupied()
	{
		return state -> contains(state.getLocation());
	}
}
