package com.uimherbxp;

import com.google.inject.Provides;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.InventoryID;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.Skill;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.StatChanged;
import net.runelite.api.widgets.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.util.ImageUtil;

import javax.inject.Inject;
import javax.swing.SwingUtilities;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@PluginDescriptor(
	name = "UIM Herb XP",
	description = "Shows the Herblore XP in the herbs in your inventory and looting bag",
	tags = {"uim", "herblore", "xp", "herbs", "looting bag"}
)
public class UimHerbXpPlugin extends Plugin
{
	/** Child of the looting bag interface that holds its items; used when the container is not loaded yet. */
	private static final int LOOTING_BAG_ITEMS_CHILD = 5;

	/** Indexes into the per-herb count arrays. */
	private static final int GRIMY = 0;
	private static final int CLEAN = 1;
	private static final int SEED = 2;
	private static final int LOOTING_BAG_ID = net.runelite.api.gameval.InventoryID.LOOTING_BAG;
	/** The seed box's contents reach the client once it has been opened or checked. */
	private static final int SEED_BOX_ID = net.runelite.api.gameval.InventoryID.SEED_BOX;
	/** Containers the game only sends now and then, so their last known contents are kept. */
	private static final int[] REMEMBERED_CONTAINERS = {LOOTING_BAG_ID, SEED_BOX_ID};
	/** Per-account config key prefix for the remembered contents, as "itemId:quantity,...". */
	private static final String STORED_KEY_PREFIX = "stored_";

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private ItemManager itemManager;

	@Inject
	private UimHerbXpConfig config;

	@Inject
	private ConfigManager configManager;

	private HerbPanel panel;
	private NavigationButton navButton;

	/**
	 * Last known herbs and seeds in the looting bag and seed box, by container id.
	 * The client can drop these containers (opening a shop, for example), so the
	 * plugin keeps its own copy, saved per account.
	 */
	private final Map<Integer, Map<Integer, Integer>> remembered = new HashMap<>();

	@Provides
	UimHerbXpConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(UimHerbXpConfig.class);
	}

	@Override
	protected void startUp()
	{
		panel = new HerbPanel(
			(itemId, quantity) -> quantity > 1
				? itemManager.getImage(itemId, quantity, true)
				: itemManager.getImage(itemId),
			this::choosePotion);
		panel.getRefreshButton().addActionListener(e -> clientThread.invoke(this::scan));

		BufferedImage icon = ImageUtil.loadImageResource(getClass(), "/com/uimherbxp/icon.png");
		navButton = NavigationButton.builder()
			.tooltip("UIM Herb XP")
			.icon(icon)
			.priority(7)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navButton);

		clientThread.invokeLater(() ->
		{
			if (client.getGameState() == GameState.LOGGED_IN)
			{
				loadRemembered();
			}
			scan();
		});
	}

	@Override
	protected void shutDown()
	{
		clientToolbar.removeNavigation(navButton);
		panel = null;
		navButton = null;
		remembered.clear();
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		int id = event.getContainerId();
		boolean remembers = id == LOOTING_BAG_ID || id == SEED_BOX_ID;
		if (remembers)
		{
			remember(id, event.getItemContainer().getItems());
		}
		if (config.autoRefresh() && (remembers || id == InventoryID.INVENTORY.getId()))
		{
			scan();
		}
	}

	@Subscribe
	public void onStatChanged(StatChanged event)
	{
		if (config.autoRefresh() && event.getSkill() == Skill.HERBLORE)
		{
			scan();
		}
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		GameState state = event.getGameState();
		if (state == GameState.LOGIN_SCREEN)
		{
			// Another account may log in next
			remembered.clear();
			scan();
		}
		else if (state == GameState.LOGGED_IN)
		{
			if (remembered.isEmpty())
			{
				loadRemembered();
			}
			scan();
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		// Saving remembered contents is not a settings change
		if (UimHerbXpConfig.GROUP.equals(event.getGroup())
			&& (event.getKey() == null || !event.getKey().startsWith(STORED_KEY_PREFIX)))
		{
			clientThread.invoke(this::scan);
		}
	}

	/** Counts herbs on the client thread, then hands the result to the panel on the Swing thread. */
	private void scan()
	{
		if (panel == null)
		{
			return;
		}

		Map<HerbData, int[]> counts = new EnumMap<>(HerbData.class);

		ItemContainer inventory = client.getItemContainer(InventoryID.INVENTORY);
		if (inventory != null)
		{
			for (Item item : inventory.getItems())
			{
				count(item.getId(), item.getQuantity(), counts);
			}
		}

		// The live containers, when the client has them, are the freshest copy
		for (int containerId : REMEMBERED_CONTAINERS)
		{
			ItemContainer live = client.getItemContainer(containerId);
			if (live != null)
			{
				remember(containerId, live.getItems());
			}
		}

		// The open looting bag interface also shows its contents
		if (client.getItemContainer(LOOTING_BAG_ID) == null)
		{
			Widget bagWidget = client.getWidget(InterfaceID.LOOTING_BAG, LOOTING_BAG_ITEMS_CHILD);
			if (bagWidget != null && !bagWidget.isHidden() && bagWidget.getDynamicChildren() != null)
			{
				Widget[] children = bagWidget.getDynamicChildren();
				Item[] items = new Item[children.length];
				for (int i = 0; i < children.length; i++)
				{
					items[i] = new Item(children[i].getItemId(), children[i].getItemQuantity());
				}
				remember(LOOTING_BAG_ID, items);
			}
		}

		for (Map<Integer, Integer> stored : remembered.values())
		{
			stored.forEach((itemId, quantity) -> count(itemId, quantity, counts));
		}

		boolean includeCleaning = config.includeCleaningXp();
		boolean includeSeeds = config.includeSeeds();
		double herbsPerSeed = Math.max(0, config.herbsPerSeed());

		List<HerbPanel.Entry> entries = new ArrayList<>();
		for (Map.Entry<HerbData, int[]> e : counts.entrySet())
		{
			HerbData herb = e.getKey();
			int grimy = e.getValue()[GRIMY];
			int clean = e.getValue()[CLEAN];
			int seeds = e.getValue()[SEED];
			Potion potion = herb.potion(configManager.getConfiguration(UimHerbXpConfig.GROUP,
				UimHerbXpConfig.POTION_KEY_PREFIX + herb.name()));

			// Grown herbs come out grimy
			double seedHerbs = includeSeeds ? seeds * herbsPerSeed : 0;
			double xp = 0;
			if (!potion.ignored())
			{
				xp = (grimy + clean + seedHerbs) * potion.xp;
				if (includeCleaning)
				{
					xp += (grimy + seedHerbs) * herb.cleanXp;
				}
			}
			entries.add(new HerbPanel.Entry(herb, grimy, clean, seeds, seedHerbs, potion, xp));
		}
		// Herbs left out of the total go last
		entries.sort(Comparator.comparing((HerbPanel.Entry e) -> e.potion.ignored())
			.thenComparing(Comparator.comparingDouble((HerbPanel.Entry e) -> e.xp).reversed())
			.thenComparing(e -> e.herb));

		int currentXp = client.getGameState() == GameState.LOGGED_IN
			? client.getSkillExperience(Skill.HERBLORE)
			: -1;

		HerbPanel target = panel;
		SwingUtilities.invokeLater(() -> target.update(entries, currentXp, includeCleaning));
	}

	private void count(int itemId, int quantity, Map<HerbData, int[]> counts)
	{
		if (itemId <= 0 || quantity <= 0)
		{
			return;
		}

		// Treat noted herbs and seeds like unnoted ones
		int id = itemManager.canonicalize(itemId);
		HerbData herb = HerbData.forItem(id);
		if (herb == null)
		{
			return;
		}

		int[] c = counts.computeIfAbsent(herb, h -> new int[3]);
		c[id == herb.grimyId ? GRIMY : id == herb.seedId ? SEED : CLEAN] += quantity;
	}

	/** Keeps the herbs and seeds of a looting bag or seed box update, and saves them for this account. */
	private void remember(int containerId, Item[] items)
	{
		Map<Integer, Integer> stored = new LinkedHashMap<>();
		for (Item item : items)
		{
			if (item.getId() > 0 && item.getQuantity() > 0
				&& HerbData.forItem(itemManager.canonicalize(item.getId())) != null)
			{
				stored.merge(item.getId(), item.getQuantity(), Integer::sum);
			}
		}

		if (stored.equals(remembered.get(containerId)))
		{
			return;
		}
		remembered.put(containerId, stored);

		StringBuilder value = new StringBuilder();
		stored.forEach((id, qty) -> value.append(value.length() > 0 ? "," : "").append(id).append(':').append(qty));
		configManager.setRSProfileConfiguration(UimHerbXpConfig.GROUP, STORED_KEY_PREFIX + containerId, value.toString());
	}

	/** Loads the saved looting bag and seed box contents of the account that is logged in. */
	private void loadRemembered()
	{
		remembered.clear();
		for (int containerId : REMEMBERED_CONTAINERS)
		{
			String value = configManager.getRSProfileConfiguration(UimHerbXpConfig.GROUP, STORED_KEY_PREFIX + containerId);
			if (value == null || value.isEmpty())
			{
				continue;
			}

			Map<Integer, Integer> stored = new LinkedHashMap<>();
			for (String pair : value.split(","))
			{
				String[] parts = pair.split(":");
				try
				{
					stored.put(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
				}
				catch (NumberFormatException | ArrayIndexOutOfBoundsException ignored)
				{
					// Skip a damaged entry
				}
			}
			remembered.put(containerId, stored);
		}
	}

	/** Remembers the potion picked in the panel; the config change triggers a rescan. */
	private void choosePotion(HerbData herb, Potion potion)
	{
		configManager.setConfiguration(UimHerbXpConfig.GROUP,
			UimHerbXpConfig.POTION_KEY_PREFIX + herb.name(), potion.name);
	}
}
