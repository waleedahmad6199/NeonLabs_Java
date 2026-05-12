package com.NeonLabs.UI;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.plaf.basic.BasicSplitPaneUI;

/**
 * Main landing/home panel for the demo application.
 *
 * <p>
 * Responsibilities: - Render a hero section and product grid showcasing
 * components. - Provide lightweight filtering controls in the left pane.
 *
 * Design notes: - Visual tokens (colors) are exposed as public static constants
 * so other classes (e.g. AppFrame) can reference the theme without a separate
 * theme object. Consider extracting a Theme abstraction if usage grows. -
 * Images are loaded from resources; if unavailable, an unobtrusive fallback
 * glyph is used to preserve layout.
 *
 * TODOs/WARNINGS: - TODO: move strings to resource bundles for i18n. - WARN:
 * heavy image usage can increase memory; consider lazy loading or scaled
 * thumbnails for large catalogs.
 */
public class HomePanel extends JPanel {

    public static final Color BG_DEEP = new Color(12, 12, 15);
    public static final Color BG_ELEVATED = new Color(18, 18, 22);
    public static final Color CARD_BG = new Color(22, 22, 28);
    public static final Color NEON_PURPLE = new Color(168, 85, 247);
    public static final Color NEON_PINK = new Color(236, 72, 153);
    public static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    public static final Color TEXT_SECONDARY = new Color(148, 163, 184);
    public static final Color DIVIDER = new Color(30, 30, 38);
    public static final Color HOVER_OVERLAY = new Color(168, 85, 247, 15);

    // Paths to sample product images stored in resources. Entries are used
    // by the product card factory below; missing resources are handled
    // gracefully in the UI.
    private static final String[] IMAGES_ARRAY = {
        "/images/cpu.png", "/images/gpu.png", "/images/motherboard.png",
        "/images/ram.png", "/images/storage.png", "/images/case.png",
        "/images/cooler.png", "/images/psu.png", "/images/monitor.png"
    };

    public HomePanel() {
        setLayout(new BorderLayout());
        setBackground(BG_DEEP);
        add(createHeroSection(), BorderLayout.NORTH);
        add(createContentSection(), BorderLayout.CENTER);
    }

    /**
     * Creates the hero (top) section with gradient background and a CTA.
     *
     * <p>
     * Implementation note: the background uses manual painting with a gradient
     * and radial glow to achieve the neon visual effect. Custom painting is
     * isolated to this component to avoid affecting child component rendering.
     */
    private JPanel createHeroSection() {
        JPanel hero = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                GradientPaint gradient = new GradientPaint(
                        0, 0, BG_ELEVATED,
                        0, h, BG_DEEP);
                g2.setPaint(gradient);
                g2.fillRect(0, 0, w, h);

                Color glow = new Color(168, 85, 247, 20);
                g2.setPaint(new RadialGradientPaint(
                        new Point(w / 5, h / 2),
                        Math.max(w, h) / 2.2f,
                        new float[]{0f, 1f},
                        new Color[]{glow, new Color(0, 0, 0, 0)}));
                g2.fillRect(0, 0, w, h);
                g2.dispose();
            }
        };
        hero.setBackground(BG_ELEVATED);
        hero.setPreferredSize(new Dimension(10, 480));
        hero.setBorder(BorderFactory.createEmptyBorder(60, 60, 60, 60));

        JPanel textPanel = new JPanel(new GridBagLayout());
        textPanel.setOpaque(false);
        textPanel.setMaximumSize(new Dimension(600, Integer.MAX_VALUE));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel overline = new JLabel("ADVANCED PC CONFIGURATOR");
        overline.setFont(new Font("Inter", Font.BOLD, 11));
        overline.setForeground(NEON_PURPLE);
        overline.setOpaque(false);
        gbc.insets = new Insets(0, 0, 12, 0);
        textPanel.add(overline, gbc);

        JLabel title = new JLabel("<html><div style='width:540px;'>Build Your<br/>Ultimate Setup</div></html>");
        title.setFont(new Font("Inter", Font.BOLD, 52));
        title.setForeground(TEXT_PRIMARY);
        title.setOpaque(false);
        gbc.insets = new Insets(0, 0, 20, 0);
        textPanel.add(title, gbc);

        JLabel subtitle = new JLabel(
                "<html><div style='width:480px;line-height:1.6;'>Professional-grade PC builder with real-time compatibility validation, "
                + "performance optimization, and seamless component integration.</div></html>");
        subtitle.setFont(new Font("Inter", Font.PLAIN, 15));
        subtitle.setForeground(TEXT_SECONDARY);
        subtitle.setOpaque(false);
        gbc.insets = new Insets(0, 0, 36, 0);
        textPanel.add(subtitle, gbc);

        JButton ctaButton = createPrimaryButton("Start Building");
        JPanel buttonWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttonWrapper.setOpaque(false);
        buttonWrapper.add(ctaButton);
        gbc.insets = new Insets(0, 0, 0, 0);
        textPanel.add(buttonWrapper, gbc);

        gbc.weighty = 1.0;
        textPanel.add(Box.createVerticalGlue(), gbc);

        hero.add(textPanel, BorderLayout.WEST);

        JLabel visual = new JLabel();
        visual.setHorizontalAlignment(SwingConstants.CENTER);
        visual.setVerticalAlignment(SwingConstants.CENTER);
        visual.setOpaque(false);
        visual.setPreferredSize(new Dimension(380, 380));

        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/images/Pc.jpg"));
            Image img = icon.getImage().getScaledInstance(380, 380, Image.SCALE_SMOOTH);
            visual.setIcon(new ImageIcon(img));
        } catch (Exception e) {
            visual.setText("⚡");
            visual.setFont(new Font("Inter", Font.PLAIN, 80));
            visual.setForeground(new Color(168, 85, 247, 40));
        }

        hero.add(visual, BorderLayout.EAST);
        return hero;
    }

    /**
     * Build the main content area including filters and product grid.
     *
     * The implementation uses a JSplitPane with custom scrollbars and separates
     * filter and product content into scrollable panes.
     */
    private JComponent createContentSection() {
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerSize(1);
        splitPane.setDividerLocation(280);
        splitPane.setContinuousLayout(true);
        splitPane.setBorder(null);
        splitPane.setBackground(BG_DEEP);

        if (splitPane.getUI() instanceof BasicSplitPaneUI) {
            ((BasicSplitPaneUI) splitPane.getUI()).getDivider().setBackground(DIVIDER);
        }

        JScrollPane filterScroll = new JScrollPane(createFilterPanel());
        filterScroll.setPreferredSize(new Dimension(280, Integer.MAX_VALUE));
        filterScroll.setBorder(null);
        filterScroll.getViewport().setBackground(BG_DEEP);
        filterScroll.getVerticalScrollBar().setUnitIncrement(16);
        filterScroll.getVerticalScrollBar().setUI(new NeonScrollBarUI(NEON_PURPLE, BG_DEEP));

        JScrollPane productScroll = new JScrollPane(createProductGrid());
        productScroll.setBorder(null);
        productScroll.getViewport().setBackground(BG_DEEP);
        productScroll.getVerticalScrollBar().setUnitIncrement(16);
        productScroll.getVerticalScrollBar().setUI(new NeonScrollBarUI(NEON_PURPLE, BG_DEEP));

        splitPane.setLeftComponent(filterScroll);
        splitPane.setRightComponent(productScroll);

        return splitPane;
    }

    private JPanel createFilterPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_DEEP);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Filters");
        title.setFont(new Font("Inter", Font.BOLD, 18));
        title.setForeground(TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 24)));

        addFilterCategory(panel, "Category",
                new String[]{"Processors", "Graphics Cards", "Motherboards", "Memory", "Storage"});
        addPriceRangeFilter(panel);
        addFilterCategory(panel, "Brand", new String[]{"Intel", "AMD", "NVIDIA", "Corsair", "ASUS"});

        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private void addFilterCategory(JPanel container, String title, String[] options) {
        JLabel categoryTitle = new JLabel(title);
        categoryTitle.setFont(new Font("Inter", Font.BOLD, 13));
        categoryTitle.setForeground(TEXT_SECONDARY);
        categoryTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        container.add(categoryTitle);
        container.add(Box.createRigidArea(new Dimension(0, 12)));

        for (String option : options) {
            JCheckBox checkBox = new JCheckBox(option);
            checkBox.setBackground(BG_DEEP);
            checkBox.setForeground(TEXT_PRIMARY);
            checkBox.setFont(new Font("Inter", Font.PLAIN, 13));
            checkBox.setFocusPainted(false);
            checkBox.setAlignmentX(Component.LEFT_ALIGNMENT);
            checkBox.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));

            checkBox.setIcon(new CheckBoxIcon(false));
            checkBox.setSelectedIcon(new CheckBoxIcon(true));

            container.add(checkBox);
        }
        container.add(Box.createRigidArea(new Dimension(0, 24)));
    }

    private void addPriceRangeFilter(JPanel container) {
        JLabel title = new JLabel("Price Range");
        title.setFont(new Font("Inter", Font.BOLD, 13));
        title.setForeground(TEXT_SECONDARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        container.add(title);
        container.add(Box.createRigidArea(new Dimension(0, 12)));

        JPanel pricePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pricePanel.setBackground(BG_DEEP);

        JTextField minPrice = new JTextField("100");
        JTextField maxPrice = new JTextField("2000");

        styleFilterInput(minPrice);
        styleFilterInput(maxPrice);

        pricePanel.add(minPrice);

        JLabel separator = new JLabel("—");
        separator.setForeground(TEXT_SECONDARY);
        separator.setFont(new Font("Inter", Font.PLAIN, 13));
        pricePanel.add(separator);

        pricePanel.add(maxPrice);
        pricePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        container.add(pricePanel);
        container.add(Box.createRigidArea(new Dimension(0, 24)));
    }

    private void styleFilterInput(JTextField field) {
        field.setBackground(CARD_BG);
        field.setForeground(TEXT_PRIMARY);
        field.setFont(new Font("Inter", Font.PLAIN, 13));
        field.setPreferredSize(new Dimension(80, 36));
        field.setCaretColor(NEON_PURPLE);
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(DIVIDER, 1, 8),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
    }

    /**
     * Create a vertically stacked product grid (3 columns) using a lightweight
     * grid layout and product card factory.
     */
    private JPanel createProductGrid() {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setBackground(BG_DEEP);
        wrapper.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel grid = new JPanel(new GridLayout(0, 3, 20, 20));
        grid.setBackground(BG_DEEP);

        String[] productNames = {
            "Ryzen 9 7950X", "RTX 4090", "X670E Motherboard",
            "64GB DDR5", "2TB NVMe SSD", "Lian Li Case",
            "360mm AIO", "1000W PSU", "4K Monitor"
        };

        for (int i = 0; i < 9; i++) {
            grid.add(createProductCard(
                    productNames[i],
                    "Premium gaming component",
                    799.99 + (i * 150),
                    IMAGES_ARRAY[i % IMAGES_ARRAY.length]));
        }

        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrapper.add(grid);
        wrapper.add(Box.createVerticalGlue());

        return wrapper;
    }

    /**
     * Factory that builds a single product card component.
     *
     * <p>
     * Notes: - Uses custom painting for card background and mouse hover
     * interactions to emphasize selection. - Loads images from resource paths;
     * if loading fails, the UI uses a fallback glyph so the layout remains
     * intact.
     *
     * @param name product name
     * @param description short description text
     * @param price product price
     * @param imagePath resource path for the product image
     * @return configured JPanel representing the product card
     */
    private JPanel createProductCard(String name, String description, double price, String imagePath) {
        JPanel card = new JPanel() {

            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gradient = new GradientPaint(
                        0, 0, CARD_BG,
                        0, getHeight(), new Color(18, 18, 24));
                g2.setPaint(gradient);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
        };

        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(DIVIDER, 1, 12),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(new Color(168, 85, 247, 80), 1, 12),
                        BorderFactory.createEmptyBorder(16, 16, 16, 16)));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(DIVIDER, 1, 12),
                        BorderFactory.createEmptyBorder(16, 16, 16, 16)));
            }
        });

        JLabel imageLabel;
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource(imagePath));
            imageLabel = new JLabel(icon);
            if (icon.getImageLoadStatus() != MediaTracker.COMPLETE) {
                throw new Exception("Image not loaded");
            }
        } catch (Exception e) {
            imageLabel = new JLabel("⚡");
            imageLabel.setFont(new Font("Inter", Font.PLAIN, 48));
            imageLabel.setForeground(new Color(168, 85, 247, 30));
        }

        imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        imageLabel.setPreferredSize(new Dimension(160, 100));
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(imageLabel);
        card.add(Box.createRigidArea(new Dimension(0, 16)));

        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(new Font("Inter", Font.BOLD, 15));
        nameLabel.setForeground(TEXT_PRIMARY);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(nameLabel);
        card.add(Box.createRigidArea(new Dimension(0, 6)));

        JLabel descLabel = new JLabel(description);
        descLabel.setFont(new Font("Inter", Font.PLAIN, 12));
        descLabel.setForeground(TEXT_SECONDARY);
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(descLabel);
        card.add(Box.createRigidArea(new Dimension(0, 16)));

        JLabel priceLabel = new JLabel(String.format("$%.0f", price));
        priceLabel.setFont(new Font("Inter", Font.BOLD, 22));
        priceLabel.setForeground(TEXT_PRIMARY);
        priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(priceLabel);
        card.add(Box.createRigidArea(new Dimension(0, 16)));

        JButton addButton = createSecondaryButton("Add to Build");
        addButton.addActionListener(e -> {
            Cart.add(name, price);
            JOptionPane.showMessageDialog(card, "Added to cart!");
        });
        JPanel buttonWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        buttonWrapper.setOpaque(false);
        buttonWrapper.add(addButton);
        buttonWrapper.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(buttonWrapper);

        return card;
    }

    private JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Inter", Font.BOLD, 14));
        btn.setBackground(NEON_PURPLE);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(180, 48));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new RoundedBorder(NEON_PURPLE, 0, 10));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(147, 51, 234));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(NEON_PURPLE);
            }
        });

        return btn;
    }

    private JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Inter", Font.PLAIN, 13));
        btn.setBackground(CARD_BG);
        btn.setForeground(TEXT_PRIMARY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(140, 38));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new RoundedBorder(DIVIDER, 1, 8));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(30, 30, 38));
                btn.setBorder(new RoundedBorder(NEON_PURPLE, 1, 8));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(CARD_BG);
                btn.setBorder(new RoundedBorder(DIVIDER, 1, 8));
            }
        });

        return btn;
    }

    /**
     * Small icon used for custom checkboxes in the filters pane.
     *
     * <p>
     * Implementation details: this is a simple custom Icon that draws a rounded
     * box and an optional checkmark. Kept private and minimal to avoid adding
     * image assets for small UI decorations.
     */
    private static class CheckBoxIcon implements Icon {

        private final boolean selected;
        private static final int SIZE = 16;

        public CheckBoxIcon(boolean selected) {
            this.selected = selected;
        }

        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (selected) {
                g2.setColor(NEON_PURPLE);
                g2.fillRoundRect(x, y, SIZE, SIZE, 4, 4);

                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2));
                g2.drawPolyline(new int[]{x + 4, x + 7, x + 12}, new int[]{y + 8, y + 11, y + 5}, 3);
            } else {
                g2.setColor(new Color(30, 30, 38));
                g2.fillRoundRect(x, y, SIZE, SIZE, 4, 4);

                g2.setColor(new Color(60, 60, 68));
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(x, y, SIZE - 1, SIZE - 1, 4, 4);
            }
            g2.dispose();
        }

        public int getIconWidth() {
            return SIZE;
        }

        public int getIconHeight() {
            return SIZE;
        }
    }
}
