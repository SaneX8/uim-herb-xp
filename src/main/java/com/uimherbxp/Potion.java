package com.uimherbxp;

/** Something a herb can be turned into, with the Herblore XP for one of them. */
final class Potion
{
	/** Name of the option that only cleans the herb and makes nothing. */
	static final String CLEAN_ONLY = "Clean only";

	final String name;
	final int itemId;
	final double xp;

	Potion(String name, int itemId, double xp)
	{
		this.name = name;
		this.itemId = itemId;
		this.xp = xp;
	}

	@Override
	public String toString()
	{
		return name;
	}
}
