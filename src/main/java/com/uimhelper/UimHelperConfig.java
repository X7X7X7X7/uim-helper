package com.uimhelper;

import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;

@ConfigGroup(UimHelperConfig.GROUP)
public interface UimHelperConfig extends Config
{
	String GROUP = "uim-helper";

	@ConfigItem(keyName = "gemShop", name = "Gem shop", position = 0,
		description = "Which gem shop to route to when a task needs a gem")
	default GemShop gemShop()
	{
		return GemShop.AL_KHARID;
	}

	@ConfigItem(keyName = "cosmicRuneShop", name = "Cosmic rune shop", position = 1,
		description = "Which shop to route to for cosmic runes. Ali's needs the runes part of Rogue Trader")
	default CosmicRuneShop cosmicRuneShop()
	{
		return CosmicRuneShop.ALI_MORRISANE;
	}

	@ConfigItem(keyName = "chaosRuneShop", name = "Chaos rune shop", position = 2,
		description = "Where to buy chaos runes for the bolt tasks. Prifddinas also sells every enchanting rune")
	default ChaosRuneShop chaosRuneShop()
	{
		return ChaosRuneShop.VARROCK;
	}

	@Range(max = 2000)
	@ConfigItem(keyName = "moonlightBolts", name = "Moonlight bolts", position = 3,
		description = "How many moonlight antler bolts to make with the sunlight crossbow. 0 makes only the crossbow")
	default int moonlightBolts()
	{
		return 120;
	}

	@Alpha
	@ConfigItem(keyName = "highlightColor", name = "Highlight colour", position = 4,
		description = "Colour used to highlight NPCs, objects, tiles and items")
	default Color highlightColor()
	{
		return Color.CYAN;
	}

	@ConfigItem(keyName = "showHintArrow", name = "Show hint arrow", position = 5,
		description = "Point the game's hint arrow at the current step")
	default boolean showHintArrow()
	{
		return true;
	}

	@ConfigItem(keyName = "showWorldMap", name = "Mark on world map", position = 6,
		description = "Mark the current step on the world map")
	default boolean showWorldMap()
	{
		return true;
	}

	@ConfigItem(keyName = "useShortestPath", name = "Use Shortest Path plugin", position = 7,
		description = "Draw a route to the current step. Needs the Shortest Path plugin from the Plugin Hub")
	default boolean useShortestPath()
	{
		return false;
	}
}
