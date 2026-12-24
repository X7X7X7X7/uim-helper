package com.uimhelper.task;

import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import lombok.Builder;
import lombok.NonNull;
import lombok.Singular;
import lombok.Value;
import net.runelite.api.coords.WorldPoint;

/**
 * One instruction in a route. Completion is worked out from what the player is carrying rather
 * than from what they last did, so a route can be started half way through, or resumed later.
 */
@Value
@Builder
public class TaskStep
{
	/** Stable key, used to remember steps the player ticked off by hand. */
	@NonNull
	String id;
	/** Heading the step is grouped under in the sidebar. */
	@NonNull
	String section;
	@NonNull
	String text;
	/** How to get there, best option first. */
	@Singular
	List<String> travelTips;
	/** Where to go. Null for steps that can be done anywhere. */
	WorldPoint location;
	@Singular("npc")
	Set<Integer> npcIds;
	/** Used where a shopkeeper's id is not unique. Only matched close to {@link #location}. */
	String npcName;
	@Singular("object")
	Set<Integer> objectIds;
	@Singular("groundItem")
	Set<Integer> groundItemIds;
	/** How far from {@link #location} an object can be. Lower it when lookalikes are close by. */
	@Builder.Default
	int matchDistance = 12;
	/** Corners of a line to draw along the ground, for places where the way is hard to find. */
	@Builder.Default
	List<WorldPoint> path = List.of();
	/** Inventory items to click for this step. */
	@Singular("useItem")
	Set<Integer> useItemIds;
	/** Items to have on hand for this step. */
	@Singular
	List<ItemRequirement> requirements;
	/** True once the step no longer needs doing, including when a later step used up its result. */
	@NonNull
	Predicate<PlayerState> doneWhen;
	/** Steps that only apply in some situations are hidden the rest of the time. */
	@Builder.Default
	Predicate<PlayerState> onlyWhen = state -> true;
}
