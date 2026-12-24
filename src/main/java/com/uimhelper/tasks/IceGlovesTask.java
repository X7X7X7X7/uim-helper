package com.uimhelper.tasks;

import com.uimhelper.task.ItemRequirement;
import com.uimhelper.task.PlayerState;
import com.uimhelper.task.TaskStep;
import com.uimhelper.task.UimTask;
import com.uimhelper.task.Zone;
import java.util.List;
import java.util.function.Predicate;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;

/**
 * The way to the Ice Queen alternates between tunnels and small walled-off patches of mountain, so
 * the current step depends on where the player is standing. Ladders follow Quest Helper's Heroes'
 * Quest guide, and the tunnel lines were traced from the wiki's route map.
 * https://oldschool.runescape.wiki/w/Ice_Queen%27s_Lair
 */
final class IceGlovesTask
{
	/** Stages of the route, in order. */
	private static final int OUTSIDE = 0;
	private static final int PAST_ROCKS = 1;
	private static final int FIRST_TUNNEL = 2;
	private static final int GIANTS = 3;
	private static final int LONG_TUNNEL = 4;
	private static final int LAST_LADDER = 5;
	private static final int LAIR = 6;

	private static final List<Zone> LAIR_ZONES = List.of(
		cave(2859, 9916, 2867, 9918), cave(2855, 9919, 2871, 9927),
		cave(2857, 9928, 2873, 9936), cave(2850, 9937, 2879, 9965));
	private static final List<Zone> LONG_TUNNEL_ZONES = List.of(
		cave(2825, 9909, 2831, 9924), cave(2824, 9925, 2831, 9949), cave(2822, 9950, 2832, 9977),
		cave(2833, 9966, 2879, 9977), cave(2854, 9907, 2879, 9918), cave(2872, 9919, 2880, 9927),
		cave(2874, 9926, 2889, 9931), cave(2874, 9932, 2899, 9936), cave(2880, 9937, 2899, 9977));
	private static final List<Zone> FIRST_TUNNEL_ZONES = List.of(
		cave(2811, 9896, 2831, 9908), cave(2811, 9909, 2824, 9965), cave(2832, 9896, 2853, 9965));
	private static final List<Zone> LAST_LADDER_ZONES = List.of(new Zone(2852, 3515, 2862, 3522, 0));
	private static final List<Zone> GIANTS_ZONES = List.of(
		new Zone(2799, 3500, 2811, 3515, 0), new Zone(2811, 3503, 2828, 3514, 0),
		new Zone(2811, 3514, 2825, 3518, 0));
	private static final List<Zone> PAST_ROCKS_ZONES = List.of(new Zone(2840, 3512, 2851, 3522, 0));

	private IceGlovesTask()
	{
	}

	static UimTask create()
	{
		Predicate<PlayerState> hasGloves = s -> s.has(ItemID.ICE_GLOVES, ItemID.SMITHING_UNIFORM_GLOVES_ICE);
		ItemRequirement pickaxe = Items.pickaxe().from("Bob's Brilliant Axes, Lumbridge (bronze, 1 coin)");

		return UimTask.builder()
			.id("ice-gloves")
			.name("Get Ice gloves")
			.description("Find the way through the caves under White Wolf Mountain and kill the Ice Queen.")
			.iconItemId(ItemID.ICE_GLOVES)
			.level(Skill.MINING, 50)
			.item(pickaxe)
			.item(new ItemRequirement("Ice gloves", 1, ItemID.ICE_GLOVES, ItemID.SMITHING_UNIFORM_GLOVES_ICE)
				.from("Always dropped by the Ice Queen"))
			.note("The 50 Mining can be boosted. Heroes' Quest doesn't need to be started.")
			.note("Bring a weapon and food. The Ice Queen is level 111 and hits up to 10 with melee. "
				+ "She is weak to fire spells.")
			.note("Take a teleport for the way out.")
			.note("The other ladders lead to dead ends. If you end up somewhere unexpected, climb back.")
			.step(TaskStep.builder()
				.id("get-pickaxe").section("Prepare")
				.text("Buy a bronze pickaxe from Bob in Lumbridge, or bring any other pickaxe.")
				.travelTip("Lumbridge Home Teleport")
				.location(new WorldPoint(3231, 3203, 0)).npc(NpcID.BOB)
				.requirement(Items.coins(1))
				.doneWhen(hasGloves.or(pickaxe::isMet).or(beyond(OUTSIDE)))
				.build())
			.step(TaskStep.builder()
				.id("mine-rockslide").section("White Wolf Mountain")
				.text("Mine the rockslide at the northern tip of White Wolf Mountain (50 Mining).")
				.travelTip("Gnome glider to Sindarpos").travelTip("Games necklace to Burthorpe")
				.travelTip("Taverley teleport tablet").travelTip("Catherby teleport")
				.location(new WorldPoint(2839, 3518, 0)).object(ObjectID.HEROROCKSLIDE)
				.requirement(pickaxe)
				.doneWhen(hasGloves.or(beyond(OUTSIDE)))
				.build())
			.step(ladder("ladder-1", "Climb down the southernmost of the three ladders. Ice warriors are nearby.",
				new WorldPoint(2848, 3513, 0), true, hasGloves.or(beyond(PAST_ROCKS))))
			.step(ladder("ladder-2", "Follow the tunnel south-west and climb up the ladder at its end.",
				new WorldPoint(2824, 9907, 0), false, hasGloves.or(beyond(FIRST_TUNNEL)),
				2847, 9914, 2842, 9914, 2839, 9911, 2838, 9908, 2831, 9901, 2828, 9900, 2823, 9900, 2819, 9904,
				2821, 9907, 2823, 9907))
			.step(ladder("ladder-3", "Climb down the easternmost ladder. Avoid the ice giants.",
				new WorldPoint(2827, 3510, 0), true, hasGloves.or(beyond(GIANTS))))
			.step(ladder("ladder-4", "Follow the long tunnel north and all the way around, then climb up the ladder.",
				new WorldPoint(2857, 9917, 0), false, hasGloves.or(beyond(LONG_TUNNEL)),
				2827, 9912, 2825, 9953, 2827, 9955, 2827, 9964, 2833, 9971, 2849, 9969, 2853, 9973, 2873, 9973,
				2885, 9962, 2885, 9957, 2891, 9951, 2891, 9941, 2878, 9926, 2872, 9915, 2866, 9911, 2859, 9911,
				2857, 9913, 2857, 9916))
			.step(ladder("ladder-5", "Climb down the ladder right next to you.",
				new WorldPoint(2859, 3519, 0), true, hasGloves.or(beyond(LAST_LADDER))))
			.step(TaskStep.builder()
				.id("kill-queen").section("Ice Queen")
				.text("Head north, kill the Ice Queen and take the ice gloves she drops.")
				.location(new WorldPoint(2865, 9948, 0)).npc(NpcID.ICE_QUEEN)
				.groundItem(ItemID.ICE_GLOVES)
				.path(path(2860, 9919, 2863, 9919, 2865, 9921, 2866, 9949))
				.doneWhen(hasGloves)
				.build())
			.completeWhen(hasGloves)
			.build();
	}

	private static TaskStep ladder(String id, String text, WorldPoint location, boolean down,
		Predicate<PlayerState> doneWhen, int... pathCoordinates)
	{
		return TaskStep.builder()
			.id(id).section("Way to the Ice Queen").text(text)
			.location(location)
			.object(down ? ObjectID.LADDER_OUTSIDE_TO_UNDERGROUND : ObjectID.LADDER_FROM_CELLAR)
			// The wrong ladders are identical and only three tiles away.
			.matchDistance(1)
			.path(path(pathCoordinates))
			.doneWhen(doneWhen)
			.build();
	}

	/** Reads x, y pairs. */
	private static List<WorldPoint> path(int... coordinates)
	{
		WorldPoint[] points = new WorldPoint[coordinates.length / 2];
		for (int i = 0; i < points.length; i++)
		{
			points[i] = new WorldPoint(coordinates[i * 2], coordinates[i * 2 + 1], 0);
		}
		return List.of(points);
	}

	private static Predicate<PlayerState> beyond(int stage)
	{
		return state -> stage(state.getLocation()) > stage;
	}

	/** Neighbouring caves touch at their edges, so the order of these checks matters. */
	private static int stage(WorldPoint location)
	{
		return in(LAIR_ZONES, location) ? LAIR
			: in(LONG_TUNNEL_ZONES, location) ? LONG_TUNNEL
			: in(FIRST_TUNNEL_ZONES, location) ? FIRST_TUNNEL
			: in(LAST_LADDER_ZONES, location) ? LAST_LADDER
			: in(GIANTS_ZONES, location) ? GIANTS
			: in(PAST_ROCKS_ZONES, location) ? PAST_ROCKS
			: OUTSIDE;
	}

	private static boolean in(List<Zone> zones, WorldPoint location)
	{
		return zones.stream().anyMatch(zone -> zone.contains(location));
	}

	private static Zone cave(int minX, int minY, int maxX, int maxY)
	{
		return new Zone(minX, minY, maxX, maxY, 0);
	}
}
