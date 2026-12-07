package com.uimherbxp;

/** Something a herb can be turned into, with the Herblore XP for one of them. */
final class Potion
{
	/** Name of the option that only cleans the herb and makes nothing. */
	static final String CLEAN_ONLY = "Clean only";

	/** Name of the option that leaves the herb out of the total. */
	static final String IGNORE = "Don't count";

	final String name;
	final int itemId;
	final double xp;

	Potion(String name, int itemId, double xp)
	{
		this.name = name;
		this.itemId = itemId;
		this.xp = xp;
	}

	/** True for the option that leaves the herb out of the total. */
	boolean ignored()
	{
		return IGNORE.equals(name);
	}

	@Override
	public String toString()
	{
		return name;
	}
}
