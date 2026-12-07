package com.uimherbxp;

import net.runelite.api.ItemID;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Every herb the plugin knows about, the potion it is usually made into and
 * the Herblore XP for cleaning it and for finishing that potion.
 */
public enum HerbData
{
	GUAM(ItemID.GRIMY_GUAM_LEAF, ItemID.GUAM_LEAF, "Guam leaf", "Attack potion", ItemID.ATTACK_POTION3, 25, 2.5),
	MARRENTILL(ItemID.GRIMY_MARRENTILL, ItemID.MARRENTILL, "Marrentill", "Antipoison", ItemID.ANTIPOISON3, 37.5, 3.8),
	TARROMIN(ItemID.GRIMY_TARROMIN, ItemID.TARROMIN, "Tarromin", "Strength potion", ItemID.STRENGTH_POTION3, 50, 5),
	HARRALANDER(ItemID.GRIMY_HARRALANDER, ItemID.HARRALANDER, "Harralander", "Restore potion", ItemID.RESTORE_POTION3, 62.5, 6.3),
	RANARR(ItemID.GRIMY_RANARR_WEED, ItemID.RANARR_WEED, "Ranarr weed", "Prayer potion", ItemID.PRAYER_POTION3, 87.5, 7.5),
	TOADFLAX(ItemID.GRIMY_TOADFLAX, ItemID.TOADFLAX, "Toadflax", "Agility potion", ItemID.AGILITY_POTION3, 80, 8),
	IRIT(ItemID.GRIMY_IRIT_LEAF, ItemID.IRIT_LEAF, "Irit leaf", "Super attack", ItemID.SUPER_ATTACK3, 100, 8.8),
	AVANTOE(ItemID.GRIMY_AVANTOE, ItemID.AVANTOE, "Avantoe", "Super energy", ItemID.SUPER_ENERGY3, 117.5, 10),
	KWUARM(ItemID.GRIMY_KWUARM, ItemID.KWUARM, "Kwuarm", "Super strength", ItemID.SUPER_STRENGTH3, 125, 11.3),
	SNAPDRAGON(ItemID.GRIMY_SNAPDRAGON, ItemID.SNAPDRAGON, "Snapdragon", "Super restore", ItemID.SUPER_RESTORE3, 142.5, 11.8),
	CADANTINE(ItemID.GRIMY_CADANTINE, ItemID.CADANTINE, "Cadantine", "Super defence", ItemID.SUPER_DEFENCE3, 150, 12.5),
	LANTADYME(ItemID.GRIMY_LANTADYME, ItemID.LANTADYME, "Lantadyme", "Antifire potion", ItemID.ANTIFIRE_POTION3, 157.5, 13.1),
	DWARF_WEED(ItemID.GRIMY_DWARF_WEED, ItemID.DWARF_WEED, "Dwarf weed", "Ranging potion", ItemID.RANGING_POTION3, 162.5, 13.8),
	TORSTOL(ItemID.GRIMY_TORSTOL, ItemID.TORSTOL, "Torstol", "Zamorak brew", ItemID.ZAMORAK_BREW3, 175, 15);

	private static final Map<Integer, HerbData> BY_ITEM_ID;

	static
	{
		Map<Integer, HerbData> map = new HashMap<>();
		for (HerbData herb : values())
		{
			map.put(herb.grimyId, herb);
			map.put(herb.cleanId, herb);
		}
		BY_ITEM_ID = Collections.unmodifiableMap(map);
	}

	final int grimyId;
	final int cleanId;
	final String herbName;
	final String potionName;
	final int potionId;
	final double potionXp;
	final double cleanXp;

	HerbData(int grimyId, int cleanId, String herbName, String potionName, int potionId, double potionXp, double cleanXp)
	{
		this.grimyId = grimyId;
		this.cleanId = cleanId;
		this.herbName = herbName;
		this.potionName = potionName;
		this.potionId = potionId;
		this.potionXp = potionXp;
		this.cleanXp = cleanXp;
	}

	/** Returns the herb for a grimy or clean (unnoted) item id, or null. */
	static HerbData forItem(int itemId)
	{
		return BY_ITEM_ID.get(itemId);
	}
}
