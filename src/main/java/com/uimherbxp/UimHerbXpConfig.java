package com.uimherbxp;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup(UimHerbXpConfig.GROUP)
public interface UimHerbXpConfig extends Config
{
	String GROUP = "uimherbxp";

	/** Prefix of the hidden keys that remember the chosen potion for each herb. */
	String POTION_KEY_PREFIX = "potion_";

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
		keyName = "includeSeeds",
		name = "Include seeds",
		description = "Count herb seeds as the herbs they are expected to grow",
		position = 2
	)
	default boolean includeSeeds()
	{
		return true;
	}

	@ConfigItem(
		keyName = "herbsPerSeed",
		name = "Herbs per seed",
		description = "Average number of herbs one seed yields. About 6 with no compost,"
			+ " 8 or more with ultracompost and magic secateurs at high Farming",
		position = 3
	)
	default double herbsPerSeed()
	{
		return 8.0;
	}

	@ConfigItem(
		keyName = "autoRefresh",
		name = "Auto refresh",
		description = "Update the panel whenever your inventory, looting bag or seed box changes",
		position = 4
	)
	default boolean autoRefresh()
	{
		return true;
	}
}
