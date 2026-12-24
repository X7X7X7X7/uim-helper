package com.uimhelper.task;

import lombok.Value;

/** A line in the sidebar's calculator. */
@Value
public class Total
{
	String name;
	long amount;
	/** Shown underneath. May be empty. */
	String note;
}
