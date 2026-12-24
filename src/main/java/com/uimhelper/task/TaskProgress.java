package com.uimhelper.task;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lombok.Value;

/** Result of comparing a route with the player's current state. */
@Value
public class TaskProgress
{
	public enum StepStatus
	{
		DONE, CURRENT, TODO
	}

	@Value
	public static class Entry
	{
		TaskStep step;
		StepStatus status;
	}

	UimTask task;
	PlayerState state;
	List<Entry> entries;
	/** Null when there is nothing left to do. */
	TaskStep current;
	boolean complete;

	public static TaskProgress evaluate(UimTask task, PlayerState state, Set<String> tickedOff)
	{
		boolean complete = task.getCompleteWhen().test(state);
		List<Entry> entries = new ArrayList<>();
		TaskStep current = null;
		for (TaskStep step : task.getSteps())
		{
			if (!step.getOnlyWhen().test(state))
			{
				continue;
			}
			StepStatus status;
			if (complete || tickedOff.contains(step.getId()) || step.getDoneWhen().test(state))
			{
				status = StepStatus.DONE;
			}
			else if (current == null)
			{
				current = step;
				status = StepStatus.CURRENT;
			}
			else
			{
				status = StepStatus.TODO;
			}
			entries.add(new Entry(step, status));
		}
		return new TaskProgress(task, state, entries, current, complete);
	}
}
