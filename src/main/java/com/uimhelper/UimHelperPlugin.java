package com.uimhelper;

import com.google.inject.Provides;
import com.uimhelper.overlay.InventoryOverlay;
import com.uimhelper.overlay.MinimapOverlay;
import com.uimhelper.overlay.StepOverlay;
import com.uimhelper.overlay.WorldOverlay;
import com.uimhelper.panel.UimHelperPanel;
import com.uimhelper.task.PlayerState;
import com.uimhelper.task.TaskProgress;
import com.uimhelper.task.TaskStep;
import com.uimhelper.task.UimTask;
import com.uimhelper.tasks.RouteSettings;
import com.uimhelper.tasks.TaskRegistry;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import lombok.Getter;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.Player;
import net.runelite.api.Quest;
import net.runelite.api.QuestState;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.gameval.InventoryID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.PluginMessage;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.ui.overlay.worldmap.WorldMapPoint;
import net.runelite.client.ui.overlay.worldmap.WorldMapPointManager;
import net.runelite.client.util.ImageUtil;

@PluginDescriptor(
	name = "UIM Helper",
	description = "Step-by-step routes for Ultimate Ironmen to get useful items from scratch",
	tags = {"uim", "ultimate", "ironman", "ironmen", "guide", "route", "steps", "items", "untradeable", "crafting",
		"hunter", "salve", "dramen", "slayer ring", "recoil", "slaughter", "sunlight crossbow", "purging staff",
		"scorching bow", "ruby bolts", "diamond bolts", "sapphire bolts", "calculator", "fur pouch", "ice gloves"}
)
public class UimHelperPlugin extends Plugin
{
	private static final String ACTIVE_TASK_KEY = "activeTask";
	private static final String INPUT_PREFIX = "input.";
	/** Settings that change the steps themselves. */
	private static final Set<String> ROUTE_SETTINGS = Set.of("gemShop", "cosmicRuneShop", "chaosRuneShop",
		"moonlightBolts");
	private static final int INVENTORY_SIZE = 28;
	private static final String SHORTEST_PATH = "shortestpath";

	@Inject
	private Client client;
	@Inject
	private ClientThread clientThread;
	@Inject
	private UimHelperConfig config;
	@Inject
	private ConfigManager configManager;
	@Inject
	private EventBus eventBus;
	@Inject
	private ClientToolbar clientToolbar;
	@Inject
	private OverlayManager overlayManager;
	@Inject
	private WorldMapPointManager worldMapPointManager;
	@Inject
	private ItemManager itemManager;
	@Inject
	private StepOverlay stepOverlay;
	@Inject
	private WorldOverlay worldOverlay;
	@Inject
	private InventoryOverlay inventoryOverlay;
	@Inject
	private MinimapOverlay minimapOverlay;

	// Everything below is only touched on the client thread, apart from the panel (Swing thread).
	private final Set<String> tickedOff = new HashSet<>();
	private Map<String, UimTask> tasks = Map.of();
	private UimTask activeTask;
	/** Latest progress, or null when no task is active or the player is logged out. */
	@Getter
	@Nullable
	private TaskProgress progress;
	private TaskStep shownStep;
	private WorldMapPoint mapPoint;
	private WorldPoint hintPoint;
	private boolean pathSent;

	private UimHelperPanel panel;
	private NavigationButton navButton;
	private BufferedImage icon;

	@Provides
	UimHelperConfig provideConfig(ConfigManager manager)
	{
		return manager.getConfig(UimHelperConfig.class);
	}

	@Override
	protected void startUp()
	{
		icon = ImageUtil.loadImageResource(UimHelperPlugin.class, "icon.png");
		panel = new UimHelperPanel(this, itemManager);
		navButton = NavigationButton.builder()
			.tooltip("UIM Helper").icon(icon).priority(8).panel(panel).build();
		clientToolbar.addNavigation(navButton);
		overlayManager.add(stepOverlay);
		overlayManager.add(worldOverlay);
		overlayManager.add(inventoryOverlay);
		overlayManager.add(minimapOverlay);
		eventBus.register(worldOverlay);
		clientThread.invoke(this::loadTasks);
	}

	@Override
	protected void shutDown()
	{
		eventBus.unregister(worldOverlay);
		overlayManager.remove(stepOverlay);
		overlayManager.remove(worldOverlay);
		overlayManager.remove(inventoryOverlay);
		overlayManager.remove(minimapOverlay);
		clientToolbar.removeNavigation(navButton);
		clientThread.invoke(() ->
		{
			showStep(null);
			activeTask = null;
			progress = null;
			tickedOff.clear();
		});
	}

	private void loadTasks()
	{
		List<UimTask> list = TaskRegistry.create(readSettings());
		Map<String, UimTask> byId = new HashMap<>();
		list.forEach(task -> byId.put(task.getId(), task));
		tasks = byId;
		String activeId = configManager.getConfiguration(UimHelperConfig.GROUP, ACTIVE_TASK_KEY);
		activeTask = activeId == null ? null : tasks.get(activeId);
		UimTask task = activeTask;
		onPanel(() -> panel.setTasks(list, task));
		refresh();
	}

	private RouteSettings readSettings()
	{
		Map<String, Integer> inputs = new HashMap<>();
		String prefix = UimHelperConfig.GROUP + "." + INPUT_PREFIX;
		for (String fullKey : configManager.getConfigurationKeys(prefix))
		{
			String key = fullKey.substring(prefix.length());
			Integer value = configManager.getConfiguration(UimHelperConfig.GROUP, INPUT_PREFIX + key, Integer.class);
			if (value != null)
			{
				inputs.put(key, value);
			}
		}
		return RouteSettings.builder()
			.gemShop(config.gemShop())
			.cosmicRuneShop(config.cosmicRuneShop())
			.chaosRuneShop(config.chaosRuneShop())
			.moonlightBolts(config.moonlightBolts())
			.inputs(inputs)
			.build();
	}

	/** Called from the sidebar when a number is changed. */
	public void setInput(String key, int value)
	{
		clientThread.invoke(() ->
		{
			configManager.setConfiguration(UimHelperConfig.GROUP, INPUT_PREFIX + key, value);
			loadTasks();
		});
	}

	/** Called from the sidebar. */
	public void startTask(UimTask task)
	{
		clientThread.invoke(() ->
		{
			activeTask = tasks.get(task.getId());
			tickedOff.clear();
			configManager.setConfiguration(UimHelperConfig.GROUP, ACTIVE_TASK_KEY, task.getId());
			refresh();
		});
	}

	/** Called from the sidebar. */
	public void stopTask()
	{
		clientThread.invoke(() ->
		{
			activeTask = null;
			tickedOff.clear();
			configManager.unsetConfiguration(UimHelperConfig.GROUP, ACTIVE_TASK_KEY);
			refresh();
		});
	}

	/** Called from the sidebar, to skip a step or undo skipping it. */
	public void toggleStep(TaskStep step)
	{
		clientThread.invoke(() ->
		{
			if (!tickedOff.remove(step.getId()))
			{
				tickedOff.add(step.getId());
			}
			refresh();
		});
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		if (activeTask != null)
		{
			refresh();
		}
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGIN_SCREEN)
		{
			refresh();
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!UimHelperConfig.GROUP.equals(event.getGroup()) || ACTIVE_TASK_KEY.equals(event.getKey())
			|| event.getKey().startsWith(INPUT_PREFIX))
		{
			return;
		}
		clientThread.invoke(() ->
		{
			showStep(null);
			if (ROUTE_SETTINGS.contains(event.getKey()))
			{
				loadTasks();
			}
			else
			{
				refresh();
			}
		});
	}

	private void refresh()
	{
		TaskProgress next = null;
		if (activeTask != null && client.getGameState() == GameState.LOGGED_IN && client.getLocalPlayer() != null)
		{
			next = TaskProgress.evaluate(activeTask, readState(activeTask), Set.copyOf(tickedOff));
		}

		boolean changed = !samePanelContent(progress, next);
		progress = next;
		showStep(next == null ? null : next.getCurrent());
		if (changed)
		{
			TaskProgress shown = next;
			onPanel(() -> panel.setProgress(shown));
		}
	}

	/** Walking around changes the state every tick, but only some changes are visible in the sidebar. */
	private static boolean samePanelContent(@Nullable TaskProgress a, @Nullable TaskProgress b)
	{
		if (a == null || b == null)
		{
			return a == b;
		}
		return a.getTask() == b.getTask()
			&& a.getEntries().equals(b.getEntries())
			&& a.getState().getItems().equals(b.getState().getItems())
			&& a.getState().getLevels().equals(b.getState().getLevels())
			&& a.getState().getFinishedQuests().equals(b.getState().getFinishedQuests());
	}

	private PlayerState readState(UimTask task)
	{
		Map<Integer, Integer> items = new HashMap<>();
		int freeSlots = INVENTORY_SIZE;
		for (int containerId : new int[]{InventoryID.INV, InventoryID.WORN})
		{
			ItemContainer container = client.getItemContainer(containerId);
			if (container != null)
			{
				for (Item item : container.getItems())
				{
					if (item.getId() >= 0)
					{
						items.merge(item.getId(), item.getQuantity(), Integer::sum);
						if (containerId == InventoryID.INV)
						{
							freeSlots--;
						}
					}
				}
			}
		}

		Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
		task.getLevels().keySet().forEach(skill -> levels.put(skill, client.getRealSkillLevel(skill)));

		Set<Quest> finished = EnumSet.noneOf(Quest.class);
		for (Quest quest : task.getQuests())
		{
			if (quest.getState(client) == QuestState.FINISHED)
			{
				finished.add(quest);
			}
		}

		Map<Integer, Integer> varbits = new HashMap<>();
		task.getVarbits().forEach(varbit -> varbits.put(varbit, client.getVarbitValue(varbit)));

		Player player = client.getLocalPlayer();
		WorldPoint location = WorldPoint.fromLocalInstance(client, player.getLocalLocation());
		return new PlayerState(items, levels, finished, varbits, freeSlots, location);
	}

	/** Moves the map marker, hint arrow and path to a new step. Null clears them. */
	private void showStep(@Nullable TaskStep step)
	{
		if (Objects.equals(step, shownStep))
		{
			return;
		}
		shownStep = step;
		worldOverlay.setStep(step);
		minimapOverlay.setStep(step);

		if (mapPoint != null)
		{
			worldMapPointManager.remove(mapPoint);
			mapPoint = null;
		}
		if (hintPoint != null)
		{
			// Leave the arrow alone if the game or another plugin has since moved it.
			if (hintPoint.equals(client.getHintArrowPoint()))
			{
				client.clearHintArrow();
			}
			hintPoint = null;
		}
		if (pathSent)
		{
			eventBus.post(new PluginMessage(SHORTEST_PATH, "clear"));
			pathSent = false;
		}

		WorldPoint target = step == null ? null : step.getLocation();
		if (target == null)
		{
			return;
		}
		if (config.showWorldMap())
		{
			mapPoint = WorldMapPoint.builder()
				.worldPoint(target).image(icon).name("UIM Helper").tooltip(step.getText())
				.snapToEdge(true).jumpOnClick(true).build();
			worldMapPointManager.add(mapPoint);
		}
		if (config.showHintArrow())
		{
			client.setHintArrow(target);
			hintPoint = target;
		}
		if (config.useShortestPath())
		{
			eventBus.post(new PluginMessage(SHORTEST_PATH, "path", Map.of("target", target)));
			pathSent = true;
		}
	}

	private void onPanel(Runnable update)
	{
		SwingUtilities.invokeLater(update);
	}
}
