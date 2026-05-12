package com.NeonLabs.UI;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.Border;

/*
 * ---------------------------------------------------------------------
 * Neon Labs - Application Frame
 * ---------------------------------------------------------------------
 * Licensed to Neon Labs. This file contains UI wiring and layout for the
 * main application window. Replace this generic header with your
 * project-specific license if required by policy.
 *
 * Copyright (c) 2025 Neon Labs. All rights reserved.
 * ---------------------------------------------------------------------
 */
@SuppressWarnings("serial")
/**
 * Main application window and navigation shell.
 *
 * <p>
 * Responsibilities: - Compose top-level UI (navigation bar, content area,
 * footer). - Register views with the {@link NavController} and provide the
 * CardLayout container used for view switching. - Provide shared visual tokens
 * and small helper factories for commonly used controls (nav buttons, primary
 * action button, search field).
 *
 * <p>
 * Design notes / rationale: - This class is intentionally a thin UI composition
 * layer. Business logic is delegated to controllers and view components (e.g.
 * panels added to the CardLayout). This keeps AppFrame focused on layout and
 * shell-level behavior. - Visual tokens are sourced from {@link HomePanel} to
 * centralize the color palette without introducing a separate theme abstraction
 * at this stage. Consider extracting a Theme class if palette use expands
 * across packages.
 *
 * <p>
 * Constraints & trade-offs: - The implementation uses Swing and relies on the
 * java.desktop module. - Accessibility and internationalization (i18n) are
 * currently partially addressed; strings are inlined and require extraction for
 * production-quality localization.
 *
 * <p>
 * Known limitations / TODOs: - TODO: extract theme tokens into a `Theme` helper
 * to avoid tight coupling with {@link HomePanel}. - TODO: add keyboard
 * navigation and accessibility labels for all buttons (aria-like roles), and
 * ensure color contrast meets WCAG.
 */
public class AppFrame extends JFrame {

    // ------ Visual design tokens (sourced from HomePanel) ------
    private static final Color BG_DEEP = HomePanel.BG_DEEP;
    private static final Color BG_ELEVATED = HomePanel.BG_ELEVATED;
    private static final Color CARD_BG = HomePanel.CARD_BG;
    private static final Color ACCENT_NEON = HomePanel.NEON_PURPLE;
    private static final Color TEXT_PRIMARY = HomePanel.TEXT_PRIMARY;
    private static final Color TEXT_SECONDARY = HomePanel.TEXT_SECONDARY;
    private static final Color DIVIDER = HomePanel.DIVIDER;

    // ------ View keys for CardLayout navigation ------
    private static final String VIEW_HOME = "Home";
    private static final String VIEW_LOGIN = "Login";
    private static final String VIEW_REGISTER = "Register";
    private static final String VIEW_ABOUT = "About";
    private static final String VIEW_CONTACT = "Contact";
    private static final String VIEW_CART = "Cart";

    // UI dimensions and strings - centralized for easier adjustments
    private static final Dimension SEARCH_FIELD_SIZE = new Dimension(400, 40);
    private static final String SEARCH_PLACEHOLDER = "Search components...";
    private static final String APP_TITLE = "Neon Labs";

    // Main content panel that uses CardLayout to switch between views
    private final JPanel contentPanel;

    /**
     * Constructs and displays the main application frame.
     *
     * <p>
     * Behavior: - Initializes frame defaults (size, layout, background). -
     * Builds the navigation bar, content CardLayout, and footer. - Registers
     * views with {@link NavController} and navigates to the default landing
     * view.
     *
     * <p>
     * Why this exists: Centralizes shell composition so individual view
     * components remain responsible for their own UI and logic. Keeping the
     * shell separate improves maintainability and makes it obvious where
     * application-wide wiring is performed.
     *
     * <p>
     * Side effects: - Calls {@link NavController#initialize(JPanel)} to hand
     * off the content container. - Invokes {@link #setVisible(boolean)};
     * callers who need to create the frame without showing it (e.g., tests)
     * should use a factory approach instead of this constructor.
     */
    public AppFrame() {
        super(APP_TITLE);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 900);
        setLayout(new BorderLayout());

        getContentPane().setBackground(BG_DEEP);

        // Create the CardLayout container and handoff to NavController
        contentPanel = new JPanel(new CardLayout());
        contentPanel.setBackground(BG_DEEP);

        NavController.initialize(contentPanel);

        // Register views with their navigation keys
        contentPanel.add(new HomePanel(), VIEW_HOME);
        contentPanel.add(new LoginPanel(), VIEW_LOGIN);
        contentPanel.add(new RegisterPanel(), VIEW_REGISTER);
        contentPanel.add(new AboutPanel(), VIEW_ABOUT);
        contentPanel.add(new ContactPanel(), VIEW_CONTACT);
        contentPanel.add(new Cart(), VIEW_CART);

        // Compose the main frame
        add(createNavigationBar(), BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);

        // Default landing view
        NavController.getInstance().navigateTo(VIEW_HOME);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ---------------------------------------------------------------------
    // Top navigation bar
    // ---------------------------------------------------------------------
    /**
     * Builds the top navigation bar panel.
     *
     * <p>
     * What it does: - Renders brand on the left, a centered search component,
     * and navigation/action controls on the right. - Uses lightweight hover
     * affordances rather than complex state transitions to keep the nav
     * responsive.
     *
     * @return configured navigation bar as a {@link JPanel}
     */
    private JPanel createNavigationBar() {
        JPanel navBar = new JPanel(new BorderLayout());
        navBar.setBackground(BG_ELEVATED);
        navBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, DIVIDER),
                BorderFactory.createEmptyBorder(16, 32, 16, 32)));

        // Left: App brand
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftPanel.setOpaque(false);
        JLabel brand = new JLabel("NEON LABS");
        brand.setFont(new Font("Inter", Font.BOLD, 20));
        brand.setForeground(ACCENT_NEON);
        leftPanel.add(brand);
        navBar.add(leftPanel, BorderLayout.WEST);

        // Center: search bar
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        centerPanel.setOpaque(false);
        centerPanel.add(createSearchBar());
        navBar.add(centerPanel, BorderLayout.CENTER);

        // Right: nav links + actions
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        rightPanel.setOpaque(false);

        // Standard navigation links
        addNavigationLink(rightPanel, "Home", VIEW_HOME);
        addNavigationLink(rightPanel, "About", VIEW_ABOUT);
        addNavigationLink(rightPanel, "Contact", VIEW_CONTACT);

        // Cart button with dynamic count badge text.
        //
        // NOTE: the badge value comes from Cart.getItemCount(). If the
        // cart becomes large or requires a remote lookup, convert this
        // to an observer pattern / listener to avoid synchronous queries
        // during UI layout.
        JButton cartButton = createNavButton("🛒 (" + Cart.getItemCount() + ")");
        // Change foreground color on hover for visual affordance
        cartButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                cartButton.setForeground(TEXT_PRIMARY);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                cartButton.setForeground(TEXT_SECONDARY);
            }
        });
        cartButton.addActionListener(e -> NavController.getInstance().navigateTo(VIEW_CART));
        rightPanel.add(cartButton);

        // Separator between cart and auth actions. Visual divider only; it
        // does not convey interactive semantics.
        JPanel separator = new JPanel();
        separator.setPreferredSize(new Dimension(1, 20));
        separator.setBackground(DIVIDER);
        rightPanel.add(separator);

        addNavigationLink(rightPanel, "Login", VIEW_LOGIN);
        addPrimaryActionButton(rightPanel, "Sign Up", VIEW_REGISTER);

        navBar.add(rightPanel, BorderLayout.EAST);

        return navBar;
    }

    // ---------------------------------------------------------------------
    // Search bar (center of navigation)
    // ---------------------------------------------------------------------
    /**
     * Creates the centered search control used in the navigation bar.
     *
     * <p>
     * Behavior: - Displays a placeholder when empty and not focused. - Clears
     * the placeholder on focus and restores it on blur when no content was
     * entered. - Shows an accent border while editing.
     *
     * Why this exists: A simple search affordance improves discoverability of
     * components in the demo UI without introducing a full search subsystem.
     *
     * Trade-offs: - Placeholder text is inlined; extract into resource bundles
     * for localization when i18n is required. - Uses a plain JTextField rather
     * than a searchable model to keep the example lightweight.
     *
     * @return panel containing the configured search field
     */
    private JPanel createSearchBar() {
        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.setOpaque(false);

        final JTextField searchField = new JTextField();
        searchField.setBackground(CARD_BG);
        searchField.setForeground(TEXT_PRIMARY);
        searchField.setCaretColor(ACCENT_NEON);
        searchField.setFont(new Font("Inter", Font.PLAIN, 14));
        searchField.setPreferredSize(SEARCH_FIELD_SIZE);

        // Default border (rounded) used when field is not focused
        Border defaultBorder = BorderFactory.createCompoundBorder(
                new RoundedBorder(DIVIDER, 1, 10),
                BorderFactory.createEmptyBorder(10, 16, 10, 16));
        searchField.setBorder(defaultBorder);

        // Initial placeholder
        searchField.setText(SEARCH_PLACEHOLDER);
        searchField.setForeground(TEXT_SECONDARY);

        // Focus behavior: clear placeholder on focus, restore on blur.
        //
        // Important: we only clear when the field exactly matches the
        // placeholder to avoid erasing user-entered content. This guards
        // against losing typed text when focus briefly toggles.
        searchField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                // Only clear if the placeholder text is still present
                if (SEARCH_PLACEHOLDER.equals(searchField.getText())) {
                    searchField.setText("");
                    searchField.setForeground(TEXT_PRIMARY);
                }
                // Visible accent border while editing
                searchField.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(ACCENT_NEON, 1, 10),
                        BorderFactory.createEmptyBorder(10, 16, 10, 16)));
            }

            @Override
            public void focusLost(FocusEvent e) {
                // Restore placeholder only when the field is empty to
                // preserve any user-provided search text.
                if (searchField.getText().isEmpty()) {
                    searchField.setText(SEARCH_PLACEHOLDER);
                    searchField.setForeground(TEXT_SECONDARY);
                }
                searchField.setBorder(defaultBorder);
            }
        });

        searchPanel.add(searchField, BorderLayout.CENTER);
        return searchPanel;
    }

    // ---------------------------------------------------------------------
    // Button helpers: centralize styling and common behaviors
    // ---------------------------------------------------------------------
    /**
     * Factory for small navigation-styled buttons used in the top bar.
     *
     * <p>
     * Why this helper exists: centralizing styling here keeps the navigation
     * appearance consistent and makes future design updates (padding, font,
     * cursor) a single change.
     *
     * @param text button label (displayed to the user)
     * @return configured {@link JButton} with nav styling applied
     */
    private JButton createNavButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(BG_ELEVATED);
        button.setForeground(TEXT_SECONDARY);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        button.setFont(new Font("Inter", Font.PLAIN, 14));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    /**
     * Adds a navigation link button to the provided container and wires hover
     * and click behavior to navigate via {@link NavController}.
     *
     * @param container parent panel to add the button to
     * @param label visible label shown on the button
     * @param viewKey navigation target key used by {@link NavController}
     */
    private void addNavigationLink(JPanel container, String label, String viewKey) {
        JButton navButton = createNavButton(label);
        // simple hover effects
        navButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                navButton.setForeground(TEXT_PRIMARY);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                navButton.setForeground(TEXT_SECONDARY);
            }
        });
        navButton.addActionListener(e -> NavController.getInstance().navigateTo(viewKey));
        container.add(navButton);
    }

    /**
     * Adds a prominent primary action button (for calls-to-action such as Sign
     * Up) to the parent container.
     *
     * <p>
     * Why this exists: primary actions should be visually distinct from
     * secondary links to guide users toward important flows.
     *
     * @param container parent panel to which the button is added
     * @param label visible label text for the action
     * @param viewKey navigation target key used by {@link NavController}
     */
    private void addPrimaryActionButton(JPanel container, String label, String viewKey) {
        JButton primary = new JButton(label);
        primary.setBackground(ACCENT_NEON);
        primary.setForeground(Color.WHITE);
        primary.setFocusPainted(false);
        primary.setBorderPainted(false);
        primary.setBorder(new RoundedBorder(ACCENT_NEON, 0, 8));
        primary.setPreferredSize(new Dimension(100, 40));
        primary.setFont(new Font("Inter", Font.BOLD, 14));
        primary.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        primary.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                // Slightly different hover tone; keep within design system
                primary.setBackground(new Color(147, 51, 234));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                primary.setBackground(ACCENT_NEON);
            }
        });

        primary.addActionListener(e -> NavController.getInstance().navigateTo(viewKey));
        container.add(primary);
    }

    // ---------------------------------------------------------------------
    // Footer
    // ---------------------------------------------------------------------
    /**
     * Builds the footer area with copyright, quick links and a version
     * indicator.
     *
     * <p>
     * Design note: footer links currently reuse existing views for
     * demonstration purposes; production should route to dedicated
     * documents/pages (Terms, Privacy, etc.).
     *
     * @return footer panel ready to be added to the frame
     */
    private JPanel createFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(BG_ELEVATED);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, DIVIDER),
                BorderFactory.createEmptyBorder(24, 32, 24, 32)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        JLabel copyright = new JLabel("© 2025 Neon Labs. All rights reserved.");
        copyright.setForeground(TEXT_SECONDARY);
        copyright.setFont(new Font("Inter", Font.PLAIN, 13));
        left.add(copyright);
        footer.add(left, BorderLayout.WEST);

        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 0));
        center.setOpaque(false);
        // Footer link reuse: these navigate to simple pages (some reuse home for now)
        addFooterLink(center, "Home", VIEW_HOME);
        addFooterLink(center, "About", VIEW_ABOUT);
        addFooterLink(center, "Contact", VIEW_CONTACT);
        addFooterLink(center, "Terms", VIEW_HOME); // TODO: wire to actual Terms view when available
        addFooterLink(center, "Privacy", VIEW_HOME); // TODO: wire to actual Privacy view when available
        footer.add(center, BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        JLabel version = new JLabel("v1.0.0");
        version.setForeground(ACCENT_NEON);
        version.setFont(new Font("Inter", Font.BOLD, 13));
        right.add(version);
        footer.add(right, BorderLayout.EAST);

        return footer;
    }

    /**
     * Adds a small, non-prominent footer link styled as a button.
     *
     * @param container parent panel to add the link into
     * @param label visible label for the link
     * @param viewKey navigation target key used by {@link NavController}
     */
    private void addFooterLink(JPanel container, String label, String viewKey) {
        JButton link = new JButton(label);
        link.setBackground(BG_ELEVATED);
        link.setForeground(TEXT_SECONDARY);
        link.setFocusPainted(false);
        link.setBorderPainted(false);
        link.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        link.setFont(new Font("Inter", Font.PLAIN, 13));
        link.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        link.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                link.setForeground(ACCENT_NEON);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                link.setForeground(TEXT_SECONDARY);
            }
        });

        link.addActionListener(e -> NavController.getInstance().navigateTo(viewKey));
        container.add(link);
    }

    /**
     * Main entry point for the Swing application.
     *
     * <p>
     * Notes: - This method uses {@link SwingUtilities#invokeLater(Runnable)} to
     * ensure UI initialization runs on the Event Dispatch Thread. -
     * Command-line arguments are currently unused; add parsing outside the EDT
     * if you need to handle bootstrapping flags.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(AppFrame::new);
    }
}
