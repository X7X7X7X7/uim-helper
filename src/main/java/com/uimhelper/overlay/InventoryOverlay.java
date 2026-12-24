package com.uimhelper.overlay;

import com.uimhelper.UimHelperConfig;
import com.uimhelper.UimHelperPlugin;
import com.uimhelper.task.TaskProgress;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import javax.inject.Inject;
import net.runelite.api.widgets.WidgetItem;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.overlay.WidgetItemOverlay;

/** Outlines the inventory items to use for the current step. */
public class InventoryOverlay extends WidgetItemOverlay
{
	private final UimHelperPlugin plugin;
	private final UimHelperConfig config;
	private final ItemManager itemManager;

	@Inject
	InventoryOverlay(UimHelperPlugin plugin, UimHelperConfig config, ItemManager itemManager)
	{
		this.plugin = plugin;
		this.config = config;
		this.itemManager = itemManager;
		showOnInventory();
	}

	@Override
	public void renderItemOverlay(Graphics2D graphics, int itemId, WidgetItem widgetItem)
	{
		TaskProgress progress = plugin.getProgress();
		if (progress == null || progress.getCurrent() == null
			|| !progress.getCurrent().getUseItemIds().contains(itemId))
		{
			return;
		}
		Rectangle bounds = widgetItem.getCanvasBounds();
		BufferedImage outline = itemManager.getItemOutline(itemId, widgetItem.getQuantity(), config.highlightColor());
		graphics.drawImage(outline, bounds.x, bounds.y, null);
	}
}
