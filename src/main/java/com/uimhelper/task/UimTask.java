package com.uimhelper.task;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import lombok.Builder;
import lombok.NonNull;
import lombok.Singular;
import lombok.Value;
import net.runelite.api.Quest;
import net.runelite.api.Skill;

/** A goal, such as "Craft Sapphire lantern", and the ordered route to it. */
@Value
@Builder
public class UimTask
{
	@NonNull
	String id;
	@NonNull
	String name;
	@NonNull
	String description;
	int iconItemId;
	@Singular
	Map<Skill, Integer> levels;
	@Singular
	List<Quest> quests;
	/** Numbers the player can change in the sidebar, and what they add up to. */
	@Singular
	List<NumberInput> inputs;
	@Singular
	List<Total> totals;
	/** Varbits the steps look at, such as unlocks. */
	@Singular
	Set<Integer> varbits;
	/** Everything the whole task uses, for the overview list. */
	@Singular
	List<ItemRequirement> items;
	@Singular
	List<String> notes;
	@Singular
	List<TaskStep> steps;
	@NonNull
	Predicate<PlayerState> completeWhen;
}
