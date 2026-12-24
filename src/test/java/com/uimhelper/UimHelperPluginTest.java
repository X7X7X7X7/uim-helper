package com.uimhelper;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

/** Starts RuneLite in developer mode with this plugin loaded: run the Gradle "run" task. */
public class UimHelperPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(UimHelperPlugin.class);
		RuneLite.main(args);
	}
}
