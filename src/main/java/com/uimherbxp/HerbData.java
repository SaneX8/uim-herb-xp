package com.uimherbxp;

import net.runelite.api.ItemID;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Every herb the plugin knows about: its grimy, clean and seed item ids, the
 * XP for cleaning it and the potions it can be made into. The first potion is
 * the default; "Clean only" and "Don't count" are always offered last.
 */
public enum HerbData
{
	GUAM(ItemID.GRIMY_GUAM_LEAF, ItemID.GUAM_LEAF, ItemID.GUAM_SEED, "Guam leaf", 2.5,
		new Potion("Attack potion", ItemID.ATTACK_POTION3, 25)),
	MARRENTILL(ItemID.GRIMY_MARRENTILL, ItemID.MARRENTILL, ItemID.MARRENTILL_SEED, "Marrentill", 3.8,
		new Potion("Antipoison", ItemID.ANTIPOISON3, 37.5)),
	TARROMIN(ItemID.GRIMY_TARROMIN, ItemID.TARROMIN, ItemID.TARROMIN_SEED, "Tarromin", 5,
		new Potion("Strength potion", ItemID.STRENGTH_POTION3, 50),
		new Potion("Serum 207", ItemID.SERUM_207_3, 50)),
	HARRALANDER(ItemID.GRIMY_HARRALANDER, ItemID.HARRALANDER, ItemID.HARRALANDER_SEED, "Harralander", 6.3,
		new Potion("Restore potion", ItemID.RESTORE_POTION3, 62.5),
		new Potion("Energy potion", ItemID.ENERGY_POTION3, 67.5),
		new Potion("Combat potion", ItemID.COMBAT_POTION3, 84)),
	RANARR(ItemID.GRIMY_RANARR_WEED, ItemID.RANARR_WEED, ItemID.RANARR_SEED, "Ranarr weed", 7.5,
		new Potion("Prayer potion", ItemID.PRAYER_POTION3, 87.5),
		new Potion("Defence potion", ItemID.DEFENCE_POTION3, 75)),
	TOADFLAX(ItemID.GRIMY_TOADFLAX, ItemID.TOADFLAX, ItemID.TOADFLAX_SEED, "Toadflax", 8,
		new Potion("Agility potion", ItemID.AGILITY_POTION3, 80),
		new Potion("Saradomin brew", ItemID.SARADOMIN_BREW3, 180)),
	IRIT(ItemID.GRIMY_IRIT_LEAF, ItemID.IRIT_LEAF, ItemID.IRIT_SEED, "Irit leaf", 8.8,
		new Potion("Super attack", ItemID.SUPER_ATTACK3, 100),
		new Potion("Superantipoison", ItemID.SUPERANTIPOISON3, 106.3)),
	AVANTOE(ItemID.GRIMY_AVANTOE, ItemID.AVANTOE, ItemID.AVANTOE_SEED, "Avantoe", 10,
		new Potion("Super energy", ItemID.SUPER_ENERGY3, 117.5),
		new Potion("Fishing potion", ItemID.FISHING_POTION3, 112.5),
		new Potion("Hunter potion", ItemID.HUNTER_POTION3, 120)),
	KWUARM(ItemID.GRIMY_KWUARM, ItemID.KWUARM, ItemID.KWUARM_SEED, "Kwuarm", 11.3,
		new Potion("Super strength", ItemID.SUPER_STRENGTH3, 125),
		new Potion("Weapon poison", ItemID.WEAPON_POISON, 137.5)),
	SNAPDRAGON(ItemID.GRIMY_SNAPDRAGON, ItemID.SNAPDRAGON, ItemID.SNAPDRAGON_SEED, "Snapdragon", 11.8,
		new Potion("Super restore", ItemID.SUPER_RESTORE3, 142.5)),
	CADANTINE(ItemID.GRIMY_CADANTINE, ItemID.CADANTINE, ItemID.CADANTINE_SEED, "Cadantine", 12.5,
		new Potion("Super defence", ItemID.SUPER_DEFENCE3, 150)),
	LANTADYME(ItemID.GRIMY_LANTADYME, ItemID.LANTADYME, ItemID.LANTADYME_SEED, "Lantadyme", 13.1,
		new Potion("Antifire potion", ItemID.ANTIFIRE_POTION3, 157.5),
		new Potion("Magic potion", ItemID.MAGIC_POTION3, 172.5)),
	DWARF_WEED(ItemID.GRIMY_DWARF_WEED, ItemID.DWARF_WEED, ItemID.DWARF_WEED_SEED, "Dwarf weed", 13.8,
		new Potion("Ranging potion", ItemID.RANGING_POTION3, 162.5)),
	TORSTOL(ItemID.GRIMY_TORSTOL, ItemID.TORSTOL, ItemID.TORSTOL_SEED, "Torstol", 15,
		new Potion("Zamorak brew", ItemID.ZAMORAK_BREW3, 175));

	private static final Map<Integer, HerbData> BY_ITEM_ID;

	static
	{
		Map<Integer, HerbData> map = new HashMap<>();
		for (HerbData herb : values())
		{
			map.put(herb.grimyId, herb);
			map.put(herb.cleanId, herb);
			map.put(herb.seedId, herb);
		}
		BY_ITEM_ID = Collections.unmodifiableMap(map);
	}

	final int grimyId;
	final int cleanId;
	final int seedId;
	final String herbName;
	final double cleanXp;
	final List<Potion> potions;

	HerbData(int grimyId, int cleanId, int seedId, String herbName, double cleanXp, Potion... potions)
	{
		this.grimyId = grimyId;
		this.cleanId = cleanId;
		this.seedId = seedId;
		this.herbName = herbName;
		this.cleanXp = cleanXp;

		List<Potion> list = new ArrayList<>(potions.length + 1);
		Collections.addAll(list, potions);
		list.add(new Potion(Potion.CLEAN_ONLY, cleanId, 0));
		list.add(new Potion(Potion.IGNORE, cleanId, 0));
		this.potions = Collections.unmodifiableList(list);
	}

	/** The potion with this name, or the default potion if there is none. */
	Potion potion(String name)
	{
		for (Potion p : potions)
		{
			if (p.name.equals(name))
			{
				return p;
			}
		}
		return potions.get(0);
	}

	/** Returns the herb for a grimy, clean or seed (unnoted) item id, or null. */
	static HerbData forItem(int itemId)
	{
		return BY_ITEM_ID.get(itemId);
	}
}
