package com.uimhelper.overlay;

import com.uimhelper.UimHelperConfig;
import com.uimhelper.task.PathLine;
import com.uimhelper.task.TaskStep;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.GameState;
import net.runelite.api.NPC;
import net.runelite.api.Perspective;
import net.runelite.api.Tile;
import net.runelite.api.TileItem;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.GameObjectDespawned;
import net.runelite.api.events.GameObjectSpawned;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.ItemDespawned;
import net.runelite.api.events.ItemSpawned;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;

/**
 * Highlights the current step's NPCs, objects, ground items and tile. Objects and ground items
 * are found once when the step changes and then followed through spawn events, so the scene is
 * never searched while drawing.
 */
public class WorldOverlay extends Overlay
{
	private final Client client;
	private final UimHelperConfig config;
	private final Set<GameObject> objects = new HashSet<>();
	private final Set<Tile> itemTiles = new HashSet<>();
	private TaskStep step;
	private List<WorldPoint> pathTiles = List.of();

	@Inject
	WorldOverlay(Client client, UimHelperConfig config)
	{
		this.client = client;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	/** Client thread only. */
	public void setStep(@Nullable TaskStep newStep)
	{
		step = newStep;
		pathTiles = step == null ? List.of() : PathLine.tiles(step.getPath());
		objects.clear();
		itemTiles.clear();
		if (step == null || client.getGameState() != GameState.LOGGED_IN
			|| step.getObjectIds().isEmpty() && step.getGroundItemIds().isEmpty())
		{
			return;
		}
		WorldView view = client.getTopLevelWorldView();
		if (view == null || view.getScene() == null)
		{
			return;
		}
		for (Tile[][] plane : view.getScene().getTiles())
		{
			for (Tile[] column : plane)
			{
				for (Tile tile : column)
				{
					if (tile != null)
					{
						scan(tile);
					}
				}
			}
		}
	}

	private void scan(Tile tile)
	{
		for (GameObject object : tile.getGameObjects())
		{
			if (object != null && isTarget(object))
			{
				objects.add(object);
			}
		}
		if (tile.getGroundItems() != null)
		{
			for (TileItem item : tile.getGroundItems())
			{
				if (step.getGroundItemIds().contains(item.getId()))
				{
					itemTiles.add(tile);
				}
			}
		}
	}

	private boolean isTarget(GameObject object)
	{
		return step != null && step.getObjectIds().contains(object.getId()) && isNear(object.getWorldLocation());
	}

	private boolean isNear(WorldPoint point)
	{
		return step.getLocation() == null || step.getLocation().distanceTo(point) <= step.getMatchDistance();
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() != GameState.LOGGED_IN)
		{
			// The new scene reports its contents through spawn events.
			objects.clear();
			itemTiles.clear();
		}
	}

	@Subscribe
	public void onGameObjectSpawned(GameObjectSpawned event)
	{
		if (isTarget(event.getGameObject()))
		{
			objects.add(event.getGameObject());
		}
	}

	@Subscribe
	public void onGameObjectDespawned(GameObjectDespawned event)
	{
		objects.remove(event.getGameObject());
	}

	@Subscribe
	public void onItemSpawned(ItemSpawned event)
	{
		if (step != null && step.getGroundItemIds().contains(event.getItem().getId()))
		{
			itemTiles.add(event.getTile());
		}
	}

	@Subscribe
	public void onItemDespawned(ItemDespawned event)
	{
		if (step != null && step.getGroundItemIds().contains(event.getItem().getId()))
		{
			itemTiles.remove(event.getTile());
		}
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		WorldView view = client.getTopLevelWorldView();
		if (step == null || view == null)
		{
			return null;
		}
		Color color = config.highlightColor();
		PathLines.draw(graphics, pathTiles, color, point ->
		{
			LocalPoint local = LocalPoint.fromWorld(view, point);
			return local == null ? null : Perspective.localToCanvas(client, local, view.getPlane());
		});
		boolean found = false;

		for (GameObject object : objects)
		{
			if (object.getPlane() == view.getPlane())
			{
				draw(graphics, object.getClickbox(), color);
				found = true;
			}
		}
		for (Tile tile : itemTiles)
		{
			if (tile.getPlane() == view.getPlane())
			{
				draw(graphics, Perspective.getCanvasTilePoly(client, tile.getLocalLocation()), color);
				found = true;
			}
		}
		if (!step.getNpcIds().isEmpty() || step.getNpcName() != null)
		{
			for (NPC npc : view.npcs())
			{
				if (npc != null && isTarget(npc))
				{
					draw(graphics, npc.getConvexHull(), color);
					found = true;
				}
			}
		}
		if (!found && step.getLocation() != null && step.getLocation().getPlane() == view.getPlane())
		{
			LocalPoint local = LocalPoint.fromWorld(view, step.getLocation());
			if (local != null)
			{
				draw(graphics, Perspective.getCanvasTilePoly(client, local), color);
			}
		}
		return null;
	}

	private boolean isTarget(NPC npc)
	{
		return step.getNpcIds().contains(npc.getId())
			|| step.getNpcName() != null && step.getNpcName().equalsIgnoreCase(npc.getName())
			&& isNear(npc.getWorldLocation());
	}

	private static void draw(Graphics2D graphics, @Nullable Shape shape, Color color)
	{
		if (shape != null)
		{
			OverlayUtil.renderPolygon(graphics, shape, color);
		}
	}
}
