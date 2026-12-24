package com.uimhelper.panel;

import com.uimhelper.UimHelperPlugin;
import com.uimhelper.task.ItemRequirement;
import com.uimhelper.task.NumberInput;
import com.uimhelper.task.PlayerState;
import com.uimhelper.task.TaskProgress;
import com.uimhelper.task.TaskProgress.StepStatus;
import com.uimhelper.task.Total;
import com.uimhelper.task.UimTask;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import javax.annotation.Nullable;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import net.runelite.api.Quest;
import net.runelite.api.Skill;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.DynamicGridLayout;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;

/** Sidebar: the list of tasks, and the items and steps of whichever one is open. Swing thread only. */
public class UimHelperPanel extends PluginPanel
{
	private static final Color MET = ColorScheme.PROGRESS_COMPLETE_COLOR;
	private static final Color UNMET = ColorScheme.PROGRESS_ERROR_COLOR;
	// Swing draws HTML pixels about 1.3x larger than screen pixels.
	private static final int TEXT_WIDTH = 150;
	private static final int STEP_TEXT_WIDTH = 130;
	private static final int ICON_TEXT_WIDTH = 112;
	private static final int INPUT_TEXT_WIDTH = 80;

	private final UimHelperPlugin plugin;
	private final ItemManager itemManager;
	private List<UimTask> tasks = List.of();
	/** The task being viewed, which is also the active one. Null shows the list. */
	private UimTask open;
	private TaskProgress progress;
	/** Holds the number boxes, so it is only rebuilt when the open task changes and typing is not interrupted. */
	private final JPanel header = column();
	private final JPanel body = column();
	private String headerFor = "";

	public UimHelperPanel(UimHelperPlugin plugin, ItemManager itemManager)
	{
		this.plugin = plugin;
		this.itemManager = itemManager;
		setLayout(new DynamicGridLayout(0, 1, 0, 5));
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		add(header);
		add(body);
		rebuild();
	}

	public void setTasks(List<UimTask> newTasks, @Nullable UimTask active)
	{
		tasks = newTasks;
		open = active;
		progress = null;
		rebuild();
	}

	public void setProgress(@Nullable TaskProgress newProgress)
	{
		progress = newProgress;
		rebuild();
	}

	private void rebuild()
	{
		String showing = open == null ? null : open.getId();
		if (!Objects.equals(showing, headerFor))
		{
			headerFor = showing;
			header.removeAll();
			if (open == null)
			{
				header.add(heading("UIM Helper"));
			}
			else
			{
				buildHeader(open);
			}
		}
		body.removeAll();
		if (open == null)
		{
			buildList();
		}
		else
		{
			buildTask(open);
		}
		revalidate();
		repaint();
	}

	private void buildList()
	{
		body.add(text("Pick something to make. Steps you've already covered are skipped.", ColorScheme.LIGHT_GRAY_COLOR));
		for (UimTask task : tasks)
		{
			JPanel card = card();
			card.add(icon(task.getIconItemId()), BorderLayout.WEST);
			JPanel words = new JPanel(new DynamicGridLayout(0, 1, 0, 3));
			words.setOpaque(false);
			words.add(text(task.getName(), Color.WHITE, ICON_TEXT_WIDTH));
			words.add(text(task.getDescription(), ColorScheme.LIGHT_GRAY_COLOR, ICON_TEXT_WIDTH));
			card.add(words, BorderLayout.CENTER);
			onClick(card, () ->
			{
				open = task;
				progress = null;
				rebuild();
				plugin.startTask(task);
			});
			body.add(card);
		}
	}

	private void buildHeader(UimTask task)
	{
		JButton back = new JButton("Stop and go back");
		back.setFocusable(false);
		back.addActionListener(e ->
		{
			open = null;
			progress = null;
			rebuild();
			plugin.stopTask();
		});
		header.add(back);
		header.add(heading(task.getName()));
		for (NumberInput input : task.getInputs())
		{
			header.add(inputRow(input));
		}
	}

	private JComponent inputRow(NumberInput input)
	{
		JSpinner spinner = new JSpinner(new SpinnerNumberModel(
			Math.max(input.getMin(), Math.min(input.getMax(), input.getValue())),
			input.getMin(), input.getMax(), input.getStep()));
		spinner.setPreferredSize(new Dimension(75, 24));
		spinner.addChangeListener(e -> plugin.setInput(input.getKey(), (Integer) spinner.getValue()));
		JPanel row = card();
		row.add(text(input.getLabel(), Color.WHITE, INPUT_TEXT_WIDTH), BorderLayout.CENTER);
		row.add(spinner, BorderLayout.EAST);
		return row;
	}

	private void buildTask(UimTask task)
	{
		// Progress for the previous task can still be in flight just after switching.
		TaskProgress current = progress != null && progress.getTask().getId().equals(task.getId()) ? progress : null;
		PlayerState state = current == null ? null : current.getState();
		if (current == null)
		{
			body.add(text("Log in to track your items and steps.", ColorScheme.LIGHT_GRAY_COLOR));
		}
		else if (current.isComplete())
		{
			body.add(text("Complete!", MET));
		}

		if (!task.getTotals().isEmpty())
		{
			body.add(heading("Calculator"));
			task.getTotals().forEach(total -> body.add(totalRow(total)));
		}

		body.add(heading("Requirements"));
		task.getLevels().forEach((skill, level) -> body.add(levelRow(skill, level, state)));
		for (Quest quest : task.getQuests())
		{
			body.add(text(quest.getName(), color(state, state != null && state.getFinishedQuests().contains(quest))));
		}

		body.add(heading("Items"));
		task.getItems().forEach(item -> body.add(itemRow(item, state)));

		if (!task.getNotes().isEmpty())
		{
			body.add(heading("Notes"));
			task.getNotes().forEach(note -> body.add(text(note, ColorScheme.LIGHT_GRAY_COLOR)));
		}

		TaskProgress steps = current != null ? current
			: TaskProgress.evaluate(task, new PlayerState(Map.of(), Map.of(), Set.of(), Map.of(), 0, null), Set.of());
		String section = null;
		for (TaskProgress.Entry entry : steps.getEntries())
		{
			if (!entry.getStep().getSection().equals(section))
			{
				section = entry.getStep().getSection();
				body.add(heading(section));
			}
			body.add(stepRow(entry, current != null));
		}
	}

	private static JComponent totalRow(Total total)
	{
		JPanel row = card();
		JPanel words = column();
		words.add(text(String.format("%,d x %s", total.getAmount(), total.getName()), Color.WHITE));
		if (!total.getNote().isEmpty())
		{
			words.add(text(total.getNote(), ColorScheme.LIGHT_GRAY_COLOR));
		}
		row.add(words, BorderLayout.CENTER);
		return row;
	}

	private JComponent levelRow(Skill skill, int level, @Nullable PlayerState state)
	{
		return text(level + " " + skill.getName(), color(state, state != null && state.level(skill) >= level));
	}

	private JComponent itemRow(ItemRequirement item, @Nullable PlayerState state)
	{
		JPanel row = card();
		row.add(icon(item.getIds()[0]), BorderLayout.WEST);
		JPanel words = new JPanel(new DynamicGridLayout(0, 1, 0, 2));
		words.setOpaque(false);
		words.add(text(item.label(), state != null && item.isMet(state) ? MET : Color.WHITE, ICON_TEXT_WIDTH));
		if (!item.getSource().isEmpty())
		{
			words.add(text(item.getSource(), ColorScheme.LIGHT_GRAY_COLOR, ICON_TEXT_WIDTH));
		}
		row.add(words, BorderLayout.CENTER);
		return row;
	}

	private JComponent stepRow(TaskProgress.Entry entry, boolean interactive)
	{
		boolean done = entry.getStatus() == StepStatus.DONE;
		boolean current = interactive && entry.getStatus() == StepStatus.CURRENT;
		JPanel row = card();
		JLabel marker = new JLabel(done ? "\u2713" : current ? "\u25B6" : "\u2022");
		marker.setForeground(done ? MET : current ? ColorScheme.BRAND_ORANGE : ColorScheme.LIGHT_GRAY_COLOR);
		row.add(marker, BorderLayout.WEST);
		row.add(text(entry.getStep().getText(), done ? ColorScheme.MEDIUM_GRAY_COLOR.brighter()
			: current ? Color.WHITE : ColorScheme.LIGHT_GRAY_COLOR, STEP_TEXT_WIDTH), BorderLayout.CENTER);
		if (interactive)
		{
			row.setToolTipText("Click to skip this step, or to undo skipping it");
			onClick(row, () -> plugin.toggleStep(entry.getStep()));
		}
		return row;
	}

	private static Color color(@Nullable PlayerState state, boolean met)
	{
		return state == null ? Color.WHITE : met ? MET : UNMET;
	}

	private JLabel icon(int itemId)
	{
		JLabel label = new JLabel();
		itemManager.getImage(itemId).addTo(label);
		return label;
	}

	private static JPanel column()
	{
		JPanel column = new JPanel(new DynamicGridLayout(0, 1, 0, 5));
		column.setOpaque(false);
		return column;
	}

	private static JPanel card()
	{
		JPanel card = new JPanel(new BorderLayout(8, 0));
		card.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		card.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
		return card;
	}

	private static JLabel heading(String title)
	{
		JLabel label = new JLabel(title);
		label.setFont(FontManager.getRunescapeBoldFont());
		label.setForeground(ColorScheme.BRAND_ORANGE);
		return label;
	}

	private static JLabel text(String content, Color color)
	{
		return text(content, color, TEXT_WIDTH);
	}

	private static JLabel text(String content, Color color, int width)
	{
		JLabel label = new JLabel("<html><body style='width:" + width + "px'>"
			+ content + "</body></html>");
		label.setFont(FontManager.getRunescapeSmallFont());
		label.setForeground(color);
		return label;
	}

	private static void onClick(JComponent component, Runnable action)
	{
		component.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		component.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mousePressed(MouseEvent e)
			{
				action.run();
			}
		});
	}
}
