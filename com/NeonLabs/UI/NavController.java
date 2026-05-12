package com.NeonLabs.UI;

import java.awt.CardLayout;
import java.awt.Container;

/**
 * Singleton controller for managing view switching via CardLayout.
 *
 * <p>
 * Responsibilities: - Maintain a reference to the main CardLayout container and
 * provide a centralized navigation API. - Delegate view switching to the
 * underlying CardLayout and log navigation events.
 *
 * Design notes & rationale: - Implemented as a Singleton to ensure a single
 * point of control for navigation across the application. Other UI components
 * call {@link #getInstance()} and {@link #navigateTo(String)} without needing
 * to pass container references. - Uses a simple String-based key system
 * matching CardLayout's contract. This is straightforward but lacks type
 * safety; consider using an enum for views in a production system.
 *
 * Constraints & TODOs: - TODO: Replace string-based navigation with a type-safe
 * enum for view keys (e.g. ViewType.HOME). - TODO: Consider adding navigation
 * history (back/forward) if the app requires it. - TODO: Add lifecycle hooks
 * (onBeforeNavigate, onAfterNavigate) if views need to perform setup or cleanup
 * on transition.
 */
public class NavController {

    private static NavController instance;
    private Container viewContainer; // The JPanel that uses CardLayout
    private CardLayout cardLayout;

    /**
     * Private constructor for Singleton pattern.
     *
     * @param container the container (usually a JPanel with CardLayout) that
     * holds all navigable views
     */
    private NavController(Container container) {
        this.viewContainer = container;
        this.cardLayout = (CardLayout) container.getLayout();
    }

    /**
     * Initializes the NavController with the main content container.
     *
     * <p>
     * Must be called exactly once during application startup before any
     * navigation occurs. Typically called from the main frame constructor.
     *
     * @param container the main content panel with CardLayout set as its layout
     * manager
     *
     * @throws IllegalStateException if called more than once
     */
    public static void initialize(Container container) {
        if (instance == null) {
            instance = new NavController(container);
        }
    }

    /**
     * Returns the singleton instance of NavController.
     *
     * @return the active NavController instance
     *
     * @throws IllegalStateException if {@link #initialize(Container)} was not
     * called before this method
     */
    public static NavController getInstance() {
        if (instance == null) {
            throw new IllegalStateException("NavController must be initialized first!");
        }
        return instance;
    }

    /**
     * Switches the visible view to the specified view by name.
     *
     * <p>
     * This method delegates to the CardLayout to swap the active card and logs
     * the navigation event to stdout for debugging.
     *
     * @param viewName the key of the view to show (must match a view previously
     * added to the CardLayout container)
     */
    public void navigateTo(String viewName) {
        cardLayout.show(viewContainer, viewName);
        System.out.println("Navigated to: " + viewName);
    }
}
