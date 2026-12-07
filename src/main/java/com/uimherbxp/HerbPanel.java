package com.uimherbxp;

import net.runelite.api.Experience;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.util.AsyncBufferedImage;
import net.runelite.client.util.QuantityFormatter;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class HerbPanel extends PluginPanel
{
	private static final Color XP_GREEN = new Color(0x4CAF50);
	private static final Color MUTED = ColorScheme.LIGHT_GRAY_COLOR.darker();
	private static final Dimension ICON_SIZE = new Dimension(36, 32);

	/** One herb line shown in the panel. */
	static class Entry
	{
		final HerbData herb;
		final int grimy;
		final int clean;
		final double xp;

		Entry(HerbData herb, int grimy, int clean, double xp)
		{
			this.herb = herb;
			this.grimy = grimy;
			this.clean = clean;
			this.xp = xp;
		}

		int total()
		{
			return grimy + clean;
		}
	}

	private final ItemManager itemManager;

	private final JButton refreshButton = new JButton("Refresh");
	private final JLabel totalXpLabel = new JLabel("0");
	private final JLabel levelLabel = new JLabel(" ");
	private final JLabel countsLabel = new JLabel(" ");
	private final JProgressBar levelBar = new JProgressBar(0, 100);
	private final JPanel listPanel = new JPanel();

	HerbPanel(ItemManager itemManager)
	{
		super(true);
		this.itemManager = itemManager;

		setBorder(new EmptyBorder(10, 10, 10, 10));
		setBackground(ColorScheme.DARK_GRAY_COLOR);
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

		JPanel header = buildHeader();
		header.setAlignmentX(LEFT_ALIGNMENT);
		JPanel summary = buildSummary();
		summary.setAlignmentX(LEFT_ALIGNMENT);
		listPanel.setAlignmentX(LEFT_ALIGNMENT);

		add(header);
		add(Box.createVerticalStrut(10));
		add(summary);
		add(Box.createVerticalStrut(12));

		JLabel listTitle = new JLabel("HERBS");
		listTitle.setFont(FontManager.getRunescapeSmallFont());
		listTitle.setForeground(MUTED);
		listTitle.setBorder(new EmptyBorder(0, 2, 6, 0));
		add(wrapLeft(listTitle));

		listPanel.setLayout(new GridLayout(0, 1, 0, 6));
		listPanel.setOpaque(false);
		add(listPanel);

		showEmpty("Press Refresh or log in to scan.");
	}

	JButton getRefreshButton()
	{
		return refreshButton;
	}

	private JPanel buildHeader()
	{
		JLabel title = new JLabel("UIM Herb XP");
		title.setFont(FontManager.getRunescapeBoldFont());
		title.setForeground(Color.WHITE);

		refreshButton.setFont(FontManager.getRunescapeSmallFont());
		refreshButton.setFocusPainted(false);
		refreshButton.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		refreshButton.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		refreshButton.setBorder(new EmptyBorder(4, 10, 4, 10));
		refreshButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		refreshButton.setToolTipText("Rescan inventory and looting bag");
		addHover(refreshButton, ColorScheme.DARKER_GRAY_COLOR, ColorScheme.DARKER_GRAY_HOVER_COLOR);

		JPanel header = new JPanel(new BorderLayout());
		header.setOpaque(false);
		header.add(title, BorderLayout.WEST);
		header.add(refreshButton, BorderLayout.EAST);
		return header;
	}

	private JPanel buildSummary()
	{
		JPanel card = new JPanel();
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		card.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createMatteBorder(0, 3, 0, 0, XP_GREEN),
			new EmptyBorder(10, 10, 10, 10)));

		JLabel caption = new JLabel("AVAILABLE HERBLORE XP");
		caption.setFont(FontManager.getRunescapeSmallFont());
		caption.setForeground(MUTED);

		totalXpLabel.setFont(FontManager.getRunescapeBoldFont().deriveFont(24f));
		totalXpLabel.setForeground(XP_GREEN);

		levelLabel.setFont(FontManager.getRunescapeSmallFont());
		levelLabel.setForeground(ColorScheme.LIGHT_GRAY_COLOR);

		countsLabel.setFont(FontManager.getRunescapeSmallFont());
		countsLabel.setForeground(MUTED);

		levelBar.setForeground(XP_GREEN);
		levelBar.setBackground(ColorScheme.MEDIUM_GRAY_COLOR);
		levelBar.setBorder(BorderFactory.createEmptyBorder());
		levelBar.setPreferredSize(new Dimension(0, 6));
		levelBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
		levelBar.setAlignmentX(LEFT_ALIGNMENT);

		card.add(wrapLeft(caption));
		card.add(Box.createVerticalStrut(2));
		card.add(wrapLeft(totalXpLabel));
		card.add(Box.createVerticalStrut(6));
		card.add(wrapLeft(levelLabel));
		card.add(Box.createVerticalStrut(4));
		card.add(levelBar);
		card.add(Box.createVerticalStrut(6));
		card.add(wrapLeft(countsLabel));
		return card;
	}

	/**
	 * Replaces the panel's contents. Must be called on the Swing thread.
	 *
	 * @param currentXp the player's Herblore XP, or -1 when unknown (logged out)
	 */
	void update(List<Entry> entries, int currentXp, boolean includeCleaning)
	{
		double total = 0;
		int herbs = 0;
		int grimy = 0;
		for (Entry e : entries)
		{
			total += e.xp;
			herbs += e.total();
			grimy += e.grimy;
		}

		totalXpLabel.setText(formatXp(total) + " xp");
		countsLabel.setText(herbs + " herbs" + (grimy > 0 ? " · " + grimy + " grimy" : "")
			+ (includeCleaning ? "" : " · cleaning excluded"));
		updateLevel(currentXp, total);

		listPanel.removeAll();
		if (entries.isEmpty())
		{
			showEmpty("No herbs found. Open your looting bag once so it can be included.");
		}
		else
		{
			for (Entry e : entries)
			{
				listPanel.add(buildRow(e, includeCleaning));
			}
		}
		listPanel.revalidate();
		listPanel.repaint();
	}

	private void updateLevel(int currentXp, double gained)
	{
		if (currentXp < 0)
		{
			levelLabel.setText("Log in to see level progress");
			levelBar.setVisible(false);
			return;
		}

		int afterXp = (int) Math.min(Experience.MAX_SKILL_XP, currentXp + gained);
		int levelNow = Experience.getLevelForXp(currentXp);
		int levelAfter = Experience.getLevelForXp(afterXp);

		levelLabel.setText(levelAfter > levelNow
			? "Level " + levelNow + "  →  " + levelAfter
			: "Level " + levelNow + " (no level gained)");

		levelBar.setVisible(true);
		if (levelAfter >= Experience.MAX_REAL_LEVEL)
		{
			levelBar.setValue(100);
			levelBar.setToolTipText("Level 99");
			return;
		}

		int start = Experience.getXpForLevel(levelAfter);
		int end = Experience.getXpForLevel(levelAfter + 1);
		int pct = (int) ((afterXp - start) * 100L / (end - start));
		levelBar.setValue(pct);
		levelBar.setToolTipText(pct + "% to level " + (levelAfter + 1) + " after making everything ("
			+ QuantityFormatter.formatNumber(end - afterXp) + " xp left)");
	}

	private JPanel buildRow(Entry e, boolean includeCleaning)
	{
		JPanel row = new JPanel(new BorderLayout(8, 0));
		row.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		row.setBorder(new EmptyBorder(6, 6, 6, 8));

		JLabel herbIcon = iconLabel(e.grimy > 0 && e.clean == 0 ? e.herb.grimyId : e.herb.cleanId, e.total());

		JLabel name = new JLabel(e.herb.herbName);
		name.setFont(FontManager.getRunescapeSmallFont());
		name.setForeground(Color.WHITE);

		JLabel potion = new JLabel("→ " + e.herb.potionName);
		potion.setFont(FontManager.getRunescapeSmallFont());
		potion.setForeground(MUTED);

		JPanel text = new JPanel(new GridLayout(2, 1));
		text.setOpaque(false);
		text.add(name);
		text.add(potion);

		JLabel xp = new JLabel("+" + formatXp(e.xp));
		xp.setFont(FontManager.getRunescapeSmallFont());
		xp.setForeground(XP_GREEN);
		xp.setHorizontalAlignment(SwingConstants.RIGHT);

		JLabel potionIcon = iconLabel(e.herb.potionId, 0);

		JPanel right = new JPanel(new BorderLayout(4, 0));
		right.setOpaque(false);
		right.add(xp, BorderLayout.CENTER);
		right.add(potionIcon, BorderLayout.EAST);

		row.add(herbIcon, BorderLayout.WEST);
		row.add(text, BorderLayout.CENTER);
		row.add(right, BorderLayout.EAST);

		StringBuilder tip = new StringBuilder("<html>")
			.append(e.total()).append("x ").append(e.herb.herbName);
		if (e.grimy > 0)
		{
			tip.append(" (").append(e.grimy).append(" grimy)");
		}
		tip.append("<br>").append(formatXp(e.herb.potionXp)).append(" xp per ").append(e.herb.potionName);
		if (includeCleaning && e.grimy > 0)
		{
			tip.append("<br>+").append(formatXp(e.herb.cleanXp)).append(" xp per herb cleaned");
		}
		row.setToolTipText(tip.append("</html>").toString());

		addHover(row, ColorScheme.DARKER_GRAY_COLOR, ColorScheme.DARKER_GRAY_HOVER_COLOR);
		return row;
	}

	private JLabel iconLabel(int itemId, int quantity)
	{
		JLabel label = new JLabel();
		label.setPreferredSize(ICON_SIZE);
		label.setHorizontalAlignment(SwingConstants.CENTER);
		AsyncBufferedImage image = quantity > 1
			? itemManager.getImage(itemId, quantity, true)
			: itemManager.getImage(itemId);
		image.addTo(label);
		return label;
	}

	private void showEmpty(String message)
	{
		JLabel label = new JLabel("<html><div style='text-align:center'>" + message + "</div></html>");
		label.setFont(FontManager.getRunescapeSmallFont());
		label.setForeground(MUTED);
		label.setHorizontalAlignment(SwingConstants.CENTER);
		label.setBorder(new EmptyBorder(16, 8, 16, 8));

		JPanel box = new JPanel(new BorderLayout());
		box.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		box.add(label, BorderLayout.CENTER);
		listPanel.add(box);
	}

	private static JPanel wrapLeft(JLabel label)
	{
		JPanel p = new JPanel(new BorderLayout());
		p.setOpaque(false);
		p.setAlignmentX(LEFT_ALIGNMENT);
		p.add(label, BorderLayout.WEST);
		return p;
	}

	private static void addHover(javax.swing.JComponent c, Color normal, Color hover)
	{
		c.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mouseEntered(MouseEvent e)
			{
				c.setBackground(hover);
			}

			@Override
			public void mouseExited(MouseEvent e)
			{
				c.setBackground(normal);
			}
		});
	}

	static String formatXp(double xp)
	{
		if (xp % 1 == 0)
		{
			return QuantityFormatter.formatNumber((long) xp);
		}
		return QuantityFormatter.formatNumber(xp);
	}
}
