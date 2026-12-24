package com.uimhelper.overlay;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;
import java.util.function.Function;
import net.runelite.api.Point;
import net.runelite.api.coords.WorldPoint;

/** Joins up whichever tiles of a path can currently be seen. */
final class PathLines
{
	private PathLines()
	{
	}

	/** @param toScreen returns null for tiles that are not visible */
	static void draw(Graphics2D graphics, List<WorldPoint> tiles, Color color, Function<WorldPoint, Point> toScreen)
	{
		if (tiles.isEmpty())
		{
			return;
		}
		graphics.setColor(color);
		graphics.setStroke(new BasicStroke(2));
		Point previous = null;
		for (WorldPoint tile : tiles)
		{
			Point point = toScreen.apply(tile);
			if (previous != null && point != null)
			{
				graphics.drawLine(previous.getX(), previous.getY(), point.getX(), point.getY());
			}
			previous = point;
		}
	}
}
