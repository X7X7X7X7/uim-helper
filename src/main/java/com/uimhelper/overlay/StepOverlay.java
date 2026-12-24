package com.uimhelper.overlay;

import com.uimhelper.UimHelperPlugin;
import com.uimhelper.task.ItemRequirement;
import com.uimhelper.task.TaskProgress;
import com.uimhelper.task.TaskStep;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

/** On-screen box with the current instruction and the items it needs. */
public class StepOverlay extends OverlayPanel
{
	private final UimHelperPlugin plugin;

	@Inject
	StepOverlay(UimHelperPlugin plugin)
	{
		super(plugin);
		this.plugin = plugin;
		setPosition(OverlayPosition.TOP_LEFT);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		TaskProgress progress = plugin.getProgress();
		if (progress == null)
		{
			return null;
		}

		panelComponent.setPreferredSize(new Dimension(220, 0));
		panelComponent.getChildren().add(TitleComponent.builder().text(progress.getTask().getName()).build());

		TaskStep step = progress.getCurrent();
		if (step == null)
		{
			panelComponent.getChildren().add(LineComponent.builder()
				.left(progress.isComplete() ? "Complete!" : "No steps left. Untick a skipped step to go back to it.")
				.leftColor(Color.GREEN).build());
			return super.render(graphics);
		}

		panelComponent.getChildren().add(LineComponent.builder().left(step.getText()).build());
		if (!step.getTravelTips().isEmpty())
		{
			panelComponent.getChildren().add(LineComponent.builder()
				.left("Travel: " + String.join(", or ", step.getTravelTips())).leftColor(Color.LIGHT_GRAY).build());
		}
		for (ItemRequirement item : step.getRequirements())
		{
			panelComponent.getChildren().add(LineComponent.builder()
				.left(item.getName())
				.leftColor(item.isMet(progress.getState()) ? Color.GREEN : Color.RED)
				.right(item.count(progress.getState()) + "/" + item.getQuantity())
				.build());
		}
		return super.render(graphics);
	}
}
