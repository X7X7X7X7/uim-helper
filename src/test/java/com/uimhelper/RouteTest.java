package com.uimhelper;

import com.uimhelper.task.PathLine;
import com.uimhelper.task.PlayerState;
import com.uimhelper.task.TaskProgress;
import com.uimhelper.task.TaskStep;
import com.uimhelper.task.UimTask;
import com.uimhelper.task.Total;
import com.uimhelper.tasks.RouteSettings;
import com.uimhelper.tasks.TaskRegistry;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarbitID;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

/** Plays each route through by changing the inventory the way the game would. */
public class RouteTest
{
	private static final WorldPoint LUMBRIDGE = new WorldPoint(3222, 3218, 0);

	private final Map<Integer, Integer> inventory = new HashMap<>();
	private WorldPoint location = LUMBRIDGE;
	private Set<String> tickedOff = Set.of();
	private RouteSettings settings = RouteSettings.builder().build();
	private int freeSlots = 20;
	private Map<Integer, Integer> varbits = Map.of();

	private UimTask task(String id)
	{
		return TaskRegistry.create(settings).stream().filter(t -> t.getId().equals(id)).findFirst().orElseThrow();
	}

	private TaskProgress progress(String id)
	{
		return TaskProgress.evaluate(task(id), new PlayerState(Map.copyOf(inventory), Map.of(), Set.of(), varbits, freeSlots, location), tickedOff);
	}

	private void expect(String taskId, String stepId)
	{
		TaskStep current = progress(taskId).getCurrent();
		assertEquals(stepId, current == null ? null : current.getId());
	}

	private void gain(int id, int quantity)
	{
		inventory.merge(id, quantity, Integer::sum);
	}

	private void lose(int id, int quantity)
	{
		inventory.computeIfPresent(id, (k, v) -> v > quantity ? v - quantity : null);
	}

	@Test
	public void sapphireLantern()
	{
		String id = "sapphire-lantern";
		expect(id, "enter-house");
		location = new WorldPoint(3613, 3342, 1);
		expect(id, "take-lantern");
		gain(ItemID.BULLSEYE_LANTERN_UNLIT, 1);
		location = LUMBRIDGE;
		expect(id, "buy-chisel");
		gain(ItemID.CHISEL, 1);
		expect(id, "buy-tinderbox");
		gain(ItemID.TINDERBOX, 1);
		expect(id, "buy-sapphire");
		gain(ItemID.UNCUT_SAPPHIRE, 1);
		expect(id, "cut-sapphire");
		lose(ItemID.UNCUT_SAPPHIRE, 1);
		gain(ItemID.SAPPHIRE, 1);
		expect(id, "insert-sapphire");
		lose(ItemID.SAPPHIRE, 1);
		lose(ItemID.BULLSEYE_LANTERN_UNLIT, 1);
		gain(ItemID.BULLSEYE_LANTERN_LENS, 1);
		gain(ItemID.TOG_SAPPHIRE_LANTERN_UNLIT, 1);
		expect(id, "light-lantern");
		lose(ItemID.TOG_SAPPHIRE_LANTERN_UNLIT, 1);
		gain(ItemID.TOG_SAPPHIRE_LANTERN_LIT, 1);
		assertTrue(progress(id).isComplete());
		assertNull(progress(id).getCurrent());
	}

	@Test
	public void lanternDetoursOnlyAppearWhenNeeded()
	{
		String id = "sapphire-lantern";
		assertFalse(progress(id).getEntries().stream().anyMatch(e -> e.getStep().getId().matches("fill-lantern|extinguish")));

		gain(ItemID.TINDERBOX, 1);
		gain(ItemID.SAPPHIRE, 1);
		gain(ItemID.BULLSEYE_LANTERN_LIT, 1);
		expect(id, "extinguish");

		inventory.clear();
		gain(ItemID.TINDERBOX, 1);
		gain(ItemID.TOG_SAPPHIRE_LANTERN_EMPTY, 1);
		expect(id, "fill-lantern");
	}

	@Test
	public void gemShopSettingMovesTheStop()
	{
		gain(ItemID.BULLSEYE_LANTERN_UNLIT, 1);
		gain(ItemID.CHISEL, 1);
		gain(ItemID.TINDERBOX, 1);
		assertEquals(new WorldPoint(3286, 3211, 0), progress("sapphire-lantern").getCurrent().getLocation());
		settings = RouteSettings.builder().gemShop(GemShop.ALDARIN).build();
		assertEquals(new WorldPoint(1430, 2975, 0), progress("sapphire-lantern").getCurrent().getLocation());
	}

	@Test
	public void largeFurPouch()
	{
		String id = "fur-pouch-large";
		expect(id, "buy-needle");
		gain(ItemID.NEEDLE, 1);
		expect(id, "buy-thread");
		gain(ItemID.THREAD, 5);
		expect(id, "buy-axe");
		gain(ItemID.BRONZE_AXE, 1);
		expect(id, "buy-stick");
		gain(ItemID.HUNTING_TEASING_STICK, 1);
		expect(id, "take-knife");
		gain(ItemID.KNIFE, 1);
		expect(id, "hunt-larupia");
		gain(ItemID.HUNTING_FUR_JAGUAR_SHABBY, 4);
		gain(ItemID.HUNTING_FUR_JAGUAR_PERFECT, 3);
		expect(id, "hunt-larupia");
		gain(ItemID.HUNTING_FUR_JAGUAR_PERFECT, 1);
		expect(id, "craft-small");
		lose(ItemID.HUNTING_FUR_JAGUAR_PERFECT, 4);
		gain(ItemID.HG_FURPOUCH_SMALL, 1);
		assertTrue(progress("fur-pouch-small").isComplete());
		expect(id, "hunt-graahk");
		gain(ItemID.HUNTING_FUR_LEOPARD_PERFECT, 3);
		expect(id, "craft-medium");
		lose(ItemID.HUNTING_FUR_LEOPARD_PERFECT, 3);
		lose(ItemID.HG_FURPOUCH_SMALL, 1);
		gain(ItemID.HG_FURPOUCH_MED_OPEN, 1);
		assertTrue(progress("fur-pouch-medium").isComplete());
		expect(id, "hunt-kyatt");
		gain(ItemID.HUNTING_FUR_TIGER_PERFECT, 3);
		// A UIM drops tools as soon as they stop being useful.
		lose(ItemID.HUNTING_TEASING_STICK, 1);
		lose(ItemID.KNIFE, 1);
		lose(ItemID.BRONZE_AXE, 1);
		expect(id, "craft-large");
		lose(ItemID.HUNTING_FUR_TIGER_PERFECT, 3);
		lose(ItemID.HG_FURPOUCH_MED_OPEN, 1);
		gain(ItemID.HG_FURPOUCH_LARGE, 1);
		assertTrue(progress(id).isComplete());
	}

	@Test
	public void iceGloves()
	{
		String id = "ice-gloves";
		expect(id, "get-pickaxe");
		gain(ItemID.BRONZE_PICKAXE, 1);
		expect(id, "mine-rockslide");
		// Where each obstacle puts the player.
		location = new WorldPoint(2840, 3517, 0);
		expect(id, "ladder-1");
		location = new WorldPoint(2847, 9913, 0);
		expect(id, "ladder-2");
		location = new WorldPoint(2823, 3507, 0);
		expect(id, "ladder-3");
		location = new WorldPoint(2827, 9911, 0);
		expect(id, "ladder-4");
		location = new WorldPoint(2857, 3518, 0);
		expect(id, "ladder-5");
		location = new WorldPoint(2859, 9918, 0);
		expect(id, "kill-queen");
		// Going back up a ladder goes back a step.
		location = new WorldPoint(2858, 3519, 0);
		expect(id, "ladder-5");
		gain(ItemID.ICE_GLOVES, 1);
		assertTrue(progress(id).isComplete());
	}

	@Test
	public void walkingTheDrawnPathNeverChangesTheStep()
	{
		gain(ItemID.BRONZE_PICKAXE, 1);
		int walked = 0;
		for (TaskStep step : task("ice-gloves").getSteps())
		{
			for (WorldPoint tile : PathLine.tiles(step.getPath()))
			{
				location = tile;
				expect("ice-gloves", step.getId());
				walked++;
			}
		}
		assertTrue("Only walked " + walked + " tiles", walked > 200);
	}

	@Test
	public void salveAmulet()
	{
		String id = "salve-amulet-e";
		expect(id, "buy-chisel");
		gain(ItemID.CHISEL, 1);
		expect(id, "buy-wool");
		gain(ItemID.BALL_OF_WOOL, 1);
		expect(id, "enter-mine");
		location = new WorldPoint(3436, 9637, 0);
		expect(id, "crystal-tunnel");
		location = new WorldPoint(2800, 4429, 0);
		expect(id, "cut-shard");
		gain(ItemID.CRYSTALSHARD_NECKLACE_UNSTRUNG, 1);
		expect(id, "string-amulet");
		lose(ItemID.CRYSTALSHARD_NECKLACE_UNSTRUNG, 1);
		lose(ItemID.BALL_OF_WOOL, 1);
		gain(ItemID.CRYSTALSHARD_NECKLACE, 1);
		location = LUMBRIDGE;
		expect(id, "take-diary");
		gain(ItemID.LOTR_DIARY, 1);
		expect(id, "enchant");
		lose(ItemID.CRYSTALSHARD_NECKLACE, 1);
		gain(ItemID.LOTR_CRYSTALSHARD_NECKLACE_UPGRADE, 1);
		assertTrue(progress(id).isComplete());
	}

	@Test
	public void avasAccumulator()
	{
		String id = "avas-accumulator";
		gain(ItemID.STEEL_ARROW, 74);
		expect(id, "buy-arrows");
		gain(ItemID.STEEL_ARROW, 1);
		expect(id, "open-bookcase");
		location = new WorldPoint(3096, 3358, 0);
		expect(id, "trade-coins");
		gain(ItemID.ANMA_30_REWARD, 1);
		expect(id, "trade-attractor");
		lose(ItemID.STEEL_ARROW, 75);
		lose(ItemID.ANMA_30_REWARD, 1);
		gain(ItemID.ANMA_50_REWARD, 1);
		assertTrue(progress(id).isComplete());
	}

	@Test
	public void dramenStaff()
	{
		String id = "dramen-staff";
		expect(id, "sail");
		location = new WorldPoint(2834, 3331, 1);
		expect(id, "enter-dungeon");
		location = new WorldPoint(2822, 9774, 0);
		expect(id, "get-axe");
		gain(ItemID.BRONZE_AXE, 1);
		expect(id, "cut-branch");
		gain(ItemID.DRAMEN_BRANCH, 1);
		location = LUMBRIDGE;
		expect(id, "take-knife");
		gain(ItemID.KNIFE, 1);
		expect(id, "carve-staff");
		lose(ItemID.DRAMEN_BRANCH, 1);
		gain(ItemID.DRAMEN_STAFF, 1);
		assertTrue(progress(id).isComplete());
	}

	@Test
	public void slayerRing()
	{
		String id = "slayer-ring";
		expect(id, "unlock");
		varbits = Map.of(VarbitID.SLAYER_RING_UNLOCKED, 1);
		expect(id, "buy-gem");
		gain(ItemID.SLAYER_GEM, 1);
		expect(id, "buy-pickaxe");
		gain(ItemID.BRONZE_PICKAXE, 1);
		expect(id, "buy-mould");
		gain(ItemID.RING_MOULD, 1);
		expect(id, "mine-ore");
		gain(ItemID.GOLD_ORE, 1);
		expect(id, "smelt-bar");
		lose(ItemID.GOLD_ORE, 1);
		gain(ItemID.GOLD_BAR, 1);
		expect(id, "craft-ring");
		lose(ItemID.GOLD_BAR, 1);
		lose(ItemID.SLAYER_GEM, 1);
		gain(ItemID.SLAYER_RING_8, 1);
		assertTrue(progress(id).isComplete());
	}

	@Test
	public void ringOfRecoil()
	{
		String id = "ring-of-recoil";
		expect(id, "buy-pickaxe");
		gain(ItemID.BRONZE_PICKAXE, 1);
		expect(id, "take-runes");
		gain(ItemID.WATERRUNE, 4);
		expect(id, "buy-chisel");
		gain(ItemID.CHISEL, 1);
		expect(id, "buy-mould");
		gain(ItemID.RING_MOULD, 1);
		expect(id, "buy-cosmic");
		gain(ItemID.COSMICRUNE, 1);
		expect(id, "mine-ore");
		gain(ItemID.GOLD_ORE, 1);
		expect(id, "smelt-bar");
		lose(ItemID.GOLD_ORE, 1);
		gain(ItemID.GOLD_BAR, 1);
		expect(id, "buy-sapphire");
		gain(ItemID.UNCUT_SAPPHIRE, 1);
		expect(id, "cut-sapphire");
		lose(ItemID.UNCUT_SAPPHIRE, 1);
		gain(ItemID.SAPPHIRE, 1);
		expect(id, "craft-ring");
		lose(ItemID.SAPPHIRE, 1);
		lose(ItemID.GOLD_BAR, 1);
		gain(ItemID.SAPPHIRE_RING, 1);
		// Tools can go once the ring is crafted.
		lose(ItemID.CHISEL, 1);
		lose(ItemID.RING_MOULD, 1);
		lose(ItemID.BRONZE_PICKAXE, 1);
		expect(id, "enchant");
		lose(ItemID.SAPPHIRE_RING, 1);
		gain(ItemID.RING_OF_RECOIL, 1);
		assertTrue(progress(id).isComplete());
	}

	@Test
	public void braceletOfSlaughter()
	{
		String id = "bracelet-of-slaughter";
		gain(ItemID.RUNE_PICKAXE, 1);
		gain(ItemID.FIRERUNE, 3);
		expect(id, "take-runes");
		// A staff replaces the runes.
		gain(ItemID.STAFF_OF_FIRE, 1);
		expect(id, "buy-chisel");
		gain(ItemID.CHISEL, 1);
		expect(id, "buy-mould");
		gain(ItemID.JEWL_BRACELET_MOULD, 1);
		expect(id, "buy-cosmic");
		gain(ItemID.COSMICRUNE, 1);
		expect(id, "mine-ore");
		gain(ItemID.SILVER_ORE, 1);
		expect(id, "smelt-bar");
		lose(ItemID.SILVER_ORE, 1);
		gain(ItemID.SILVER_BAR, 1);
		expect(id, "mine-topaz");
		gain(ItemID.UNCUT_RED_TOPAZ, 1);
		expect(id, "cut-topaz");
		// Crushed: back to the rocks.
		lose(ItemID.UNCUT_RED_TOPAZ, 1);
		expect(id, "mine-topaz");
		gain(ItemID.RED_TOPAZ, 1);
		expect(id, "craft-bracelet");
		lose(ItemID.RED_TOPAZ, 1);
		lose(ItemID.SILVER_BAR, 1);
		gain(ItemID.TOPAZ_BRACELET, 1);
		expect(id, "enchant");
		lose(ItemID.TOPAZ_BRACELET, 1);
		gain(ItemID.BRACELET_OF_SLAUGHTER, 1);
		assertTrue(progress(id).isComplete());
	}

	@Test
	public void sunlightCrossbow()
	{
		String id = "sunlight-crossbow";
		settings = RouteSettings.builder().moonlightBolts(30).build();
		expect(id, "buy-axe");
		gain(ItemID.BRONZE_AXE, 1);
		expect(id, "buy-chisel");
		gain(ItemID.CHISEL, 1);
		expect(id, "buy-stick");
		gain(ItemID.HUNTING_TEASING_STICK, 1);
		expect(id, "buy-crossbow");
		gain(ItemID.HUNTING_CROSSBOW, 1);
		expect(id, "take-knife");
		gain(ItemID.KNIFE, 1);
		expect(id, "hunt-sunlight");
		gain(ItemID.HUNTING_ANTELOPESUN_HORN, 1);
		lose(ItemID.BRONZE_AXE, 1);
		expect(id, "upgrade-crossbow");
		lose(ItemID.HUNTING_ANTELOPESUN_HORN, 1);
		lose(ItemID.HUNTING_CROSSBOW, 1);
		gain(ItemID.HUNTING_CROSSBOW_SUNLIGHT, 1);
		expect(id, "enter-guild");
		location = new WorldPoint(1558, 9451, 0);
		expect(id, "hunt-moonlight");
		// 30 bolts take 3 antlers. Cutting one early still counts.
		gain(ItemID.HUNTING_ANTELOPEMOON_HORN, 2);
		lose(ItemID.HUNTING_ANTELOPEMOON_HORN, 1);
		gain(ItemID.MOONLIGHT_ANTELOPE_BOLT, 12);
		expect(id, "hunt-moonlight");
		gain(ItemID.HUNTING_ANTELOPEMOON_HORN, 1);
		expect(id, "make-bolts");
		lose(ItemID.HUNTING_ANTELOPEMOON_HORN, 2);
		gain(ItemID.MOONLIGHT_ANTELOPE_BOLT, 24);
		assertTrue(progress(id).isComplete());
	}

	@Test
	public void sunlightCrossbowWithoutBolts()
	{
		settings = RouteSettings.builder().moonlightBolts(0).build();
		gain(ItemID.HUNTING_CROSSBOW_SUNLIGHT, 1);
		assertTrue(progress("sunlight-crossbow").isComplete());
	}

	@Test
	public void purgingStaff()
	{
		String id = "purging-staff";
		gain(ItemID.TORMENTED_SYNAPSE, 1);
		expect(id, "buy-battlestaff");
		gain(ItemID.BATTLESTAFF, 1);
		expect(id, "buy-hammer");
		gain(ItemID.HAMMER, 1);
		expect(id, "take-bar");
		gain(ItemID.IRON_BAR, 1);
		expect(id, "make-staff");
		inventory.clear();
		gain(ItemID.PURGING_STAFF, 1);
		assertTrue(progress(id).isComplete());
	}

	@Test
	public void scorchingBow()
	{
		String id = "scorching-bow";
		gain(ItemID.TORMENTED_SYNAPSE, 1);
		expect(id, "buy-axe");
		gain(ItemID.RUNE_AXE, 1);
		expect(id, "take-knife");
		gain(ItemID.KNIFE, 1);
		expect(id, "cut-logs");
		gain(ItemID.MAGIC_LOGS, 1);
		expect(id, "fletch-longbow");
		lose(ItemID.MAGIC_LOGS, 1);
		// A strung bow doesn't count.
		gain(ItemID.MAGIC_LONGBOW, 1);
		expect(id, "cut-logs");
		gain(ItemID.UNSTRUNG_MAGIC_LONGBOW, 1);
		expect(id, "make-bow");
		inventory.clear();
		gain(ItemID.SCORCHING_BOW, 1);
		assertTrue(progress(id).isComplete());
	}

	private long total(String taskId, String name)
	{
		return task(taskId).getTotals().stream().filter(t -> t.getName().equals(name)).mapToLong(Total::getAmount)
			.findFirst().orElseThrow();
	}

	@Test
	public void rubyBoltsInTwoTrips()
	{
		String id = "ruby-bolts-e";
		settings = RouteSettings.builder().inputs(Map.of("ruby-bolts-e.quantity", 60)).build();
		gain(ItemID.CHISEL, 1);
		gain(ItemID.HAMMER, 1);
		expect(id, "buy-feathers");
		gain(ItemID.FEATHER, 60);
		expect(id, "buy-runes");
		gain(ItemID.FIRERUNE, 30);
		expect(id, "buy-catalytic");
		gain(ItemID.COSMICRUNE, 6);
		gain(ItemID.BLOODRUNE, 6);
		expect(id, "buy-chaos");
		gain(ItemID.CHAOSRUNE, (int) total(id, "Chaos runes") - 1);
		expect(id, "buy-chaos");
		gain(ItemID.CHAOSRUNE, 1);
		location = new WorldPoint(2462, 5124, 0);
		expect(id, "sell-chaos");
		// Half way through selling, the rest are still enough.
		lose(ItemID.CHAOSRUNE, 300);
		gain(ItemID.TZHAAR_TOKEN, 300 * 9);
		expect(id, "sell-chaos");
		inventory.remove(ItemID.TZHAAR_TOKEN);
		inventory.remove(ItemID.CHAOSRUNE);
		gain(ItemID.TZHAAR_TOKEN, (int) total(id, "Tokkul"));
		expect(id, "make-tips");
		gain(ItemID.XBOWS_BOLT_TIPS_RUBY, 60);
		lose(ItemID.TZHAAR_TOKEN, 5 * 134);
		expect(id, "make-bars");

		// First load: room runs out at 4 of 6 bars.
		gain(ItemID.ADAMANTITE_BAR, 4);
		lose(ItemID.TZHAAR_TOKEN, 2 * (520 + 528) + 24 * 58);
		expect(id, "make-bars");
		freeSlots = 5;
		expect(id, "smith-bolts");
		location = new WorldPoint(3188, 3425, 0);
		for (int smithed = 0; smithed < 4; smithed++)
		{
			expect(id, "smith-bolts");
			lose(ItemID.ADAMANTITE_BAR, 1);
			gain(ItemID.XBOWS_CROSSBOW_BOLTS_ADAMANTITE_UNFEATHERED, 10);
			freeSlots++;
		}

		// Second load.
		expect(id, "make-bars");
		location = new WorldPoint(2524, 5075, 0);
		gain(ItemID.ADAMANTITE_BAR, 1);
		expect(id, "make-bars");
		gain(ItemID.ADAMANTITE_BAR, 1);
		expect(id, "smith-bolts");
		lose(ItemID.ADAMANTITE_BAR, 2);
		gain(ItemID.XBOWS_CROSSBOW_BOLTS_ADAMANTITE_UNFEATHERED, 20);
		expect(id, "add-feathers");
		inventory.remove(ItemID.XBOWS_CROSSBOW_BOLTS_ADAMANTITE_UNFEATHERED);
		inventory.remove(ItemID.FEATHER);
		gain(ItemID.XBOWS_CROSSBOW_BOLTS_ADAMANTITE, 60);
		expect(id, "add-tips");
		inventory.remove(ItemID.XBOWS_CROSSBOW_BOLTS_ADAMANTITE);
		inventory.remove(ItemID.XBOWS_BOLT_TIPS_RUBY);
		gain(ItemID.XBOWS_CROSSBOW_BOLTS_ADAMANTITE_TIPPED_RUBY, 60);
		expect(id, "enchant");
		lose(ItemID.XBOWS_CROSSBOW_BOLTS_ADAMANTITE_TIPPED_RUBY, 30);
		gain(ItemID.XBOWS_CROSSBOW_BOLTS_ADAMANTITE_TIPPED_RUBY_ENCHANTED, 30);
		inventory.remove(ItemID.FIRERUNE);
		gain(ItemID.FIRERUNE, 15);
		lose(ItemID.COSMICRUNE, 3);
		lose(ItemID.BLOODRUNE, 3);
		expect(id, "enchant");
		lose(ItemID.XBOWS_CROSSBOW_BOLTS_ADAMANTITE_TIPPED_RUBY, 30);
		gain(ItemID.XBOWS_CROSSBOW_BOLTS_ADAMANTITE_TIPPED_RUBY_ENCHANTED, 30);
		assertTrue(progress(id).isComplete());
	}

	@Test
	public void boltCalculator()
	{
		settings = RouteSettings.builder().inputs(Map.of("ruby-bolts-e.quantity", 1000, "sapphire-bolts-e.quantity", 995,
			"diamond-bolts-e.quantity", 1000)).build();
		assertEquals(100, total("ruby-bolts-e", "Adamantite ore"));
		assertEquals(600, total("ruby-bolts-e", "Coal"));
		assertEquals(103852, total("ruby-bolts-e", "Tokkul"));
		assertEquals(11540, total("ruby-bolts-e", "Chaos runes"));
		assertEquals(84, total("ruby-bolts-e", "Uncut ruby"));
		assertEquals(1000, total("ruby-bolts-e", "Feathers"));
		assertEquals(500, total("ruby-bolts-e", "Fire runes"));
		assertEquals(100, total("ruby-bolts-e", "Blood runes"));
		assertEquals(1000, total("diamond-bolts-e", "Earth runes"));
		assertEquals(200, total("diamond-bolts-e", "Law runes"));
		// Rounded up to the next ten.
		assertEquals(1000, total("sapphire-bolts-e", "Feathers"));
		assertEquals(400, total("sapphire-bolts-e", "Coal"));
	}

	@Test
	public void costumeNeedleNeedsNoThread()
	{
		gain(ItemID.COSTUMENEEDLE, 1);
		expect("fur-pouch-small", "buy-axe");
	}

	@Test
	public void skippedStepsAreNotShownAsCurrent()
	{
		tickedOff = Set.of("buy-needle", "buy-thread");
		expect("fur-pouch-small", "buy-axe");
	}

	@Test
	public void taskAndStepIdsAreUnique()
	{
		Set<String> taskIds = new HashSet<>();
		for (UimTask task : TaskRegistry.create(settings))
		{
			assertTrue(taskIds.add(task.getId()));
			Set<String> stepIds = new HashSet<>();
			for (TaskStep step : task.getSteps())
			{
				assertTrue(task.getId() + "/" + step.getId(), stepIds.add(step.getId()));
			}
		}
	}
}
