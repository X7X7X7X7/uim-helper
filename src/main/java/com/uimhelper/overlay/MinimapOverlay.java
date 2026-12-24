package com.uimhelper.overlay;

import com.uimhelper.UimHelperConfig;
import com.uimhelper.task.PathLine;
import com.uimhelper.task.TaskStep;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.util.List;
import javax.annotation.Nullable;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.Perspective;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/** Draws the current step's path on the minimap. */
public class MinimapOverlay extends Overlay
{
	private final Client client;
	private final UimHelperConfig config;
	private List<WorldPoint> pathTiles = List.of();

	@Inject
	MinimapOverlay(Client client, UimHelperConfig config)
	{
		this.client = client;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
	}

	public void setStep(@Nullable TaskStep step)
	{
		pathTiles = step == null ? List.of() : PathLine.tiles(step.getPath());
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		WorldView view = client.getTopLevelWorldView();
		if (view != null)
		{
			PathLines.draw(graphics, pathTiles, config.highlightColor(), point ->
			{
				LocalPoint local = LocalPoint.fromWorld(view, point);
				return local == null ? null : Perspective.localToMinimap(client, local);
			});
		}
		return null;
	}
}
