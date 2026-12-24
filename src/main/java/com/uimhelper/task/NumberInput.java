package com.uimhelper.task;

import lombok.Value;

/** A number the player sets in the sidebar, such as how many bolts to make. */
@Value
public class NumberInput
{
	/** Saved under this key. Tasks that use the same key share the number. */
	String key;
	String label;
	int value;
	int min;
	int max;
	int step;
}
