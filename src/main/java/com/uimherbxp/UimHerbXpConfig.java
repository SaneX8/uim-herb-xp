package com.uimherbxp;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("uimherbxp")
public interface UimHerbXpConfig extends Config
{
	@ConfigItem(
		keyName = "includeCleaningXp",
		name = "Include cleaning XP",
		description = "Add the XP for cleaning grimy herbs to the total",
		position = 1
	)
	default boolean includeCleaningXp()
	{
		return true;
	}

	@ConfigItem(
		keyName = "autoRefresh",
		name = "Auto refresh",
		description = "Update the panel whenever your inventory or looting bag changes",
		position = 2
	)
	default boolean autoRefresh()
	{
		return true;
	}
}
