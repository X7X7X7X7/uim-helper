package com.uimhelper.task;

import java.util.ArrayList;
import java.util.List;
import net.runelite.api.coords.WorldPoint;

/** Fills in the tiles between the corners of a path, so the part on screen can be drawn on its own. */
public final class PathLine
{
	private PathLine()
	{
	}

	public static List<WorldPoint> tiles(List<WorldPoint> corners)
	{
		List<WorldPoint> tiles = new ArrayList<>();
		for (int i = 1; i < corners.size(); i++)
		{
			WorldPoint from = corners.get(i - 1);
			WorldPoint to = corners.get(i);
			int dx = to.getX() - from.getX();
			int dy = to.getY() - from.getY();
			int length = Math.max(Math.abs(dx), Math.abs(dy));
			for (int step = i == 1 ? 0 : 1; step <= length; step++)
			{
				tiles.add(new WorldPoint(from.getX() + Math.round((float) dx * step / length),
					from.getY() + Math.round((float) dy * step / length), from.getPlane()));
			}
		}
		return tiles;
	}
}
