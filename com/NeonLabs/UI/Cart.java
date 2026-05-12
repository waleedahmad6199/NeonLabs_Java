package com.NeonLabs.UI;

import java.awt.*;
import javax.swing.*;

/**
 * Simple in-memory shopping cart panel used by the demo application.
 *
 * <p>
 * Responsibilities: - Render the current contents of the cart. - Provide a
 * minimal static API used elsewhere in the demo to add/remove items and query
 * totals.
 *
 * <p>
 * Design decisions & trade-offs: - This component stores items in static lists
 * for simplicity. This intentionally keeps the demo lightweight but is NOT
 * suitable for production (no persistence, no concurrency control, and tight
 * coupling via static state). - For a production system, use a dedicated Cart
 * model, observers for view updates, and persistent storage as appropriate.
 *
 * <p>
 * Warnings / TODOs: - WARN: static storage is not thread-safe. If background
 * threads will modify the cart, synchronize access or migrate to a thread-safe
 * model. - TODO: replace static API with an injectable CartService and fire
 * events to update UI views instead of re-navigating.
 */
public class Cart extends JPanel {

    // Internal storage for cart items. Kept private to encourage encapsulation
    // NOTE: static lists are an intentional simplification for this demo.
    private static final java.util.List<String> items = new java.util.ArrayList<>();
    private static final java.util.List<Double> prices = new java.util.ArrayList<>();

    /**
     * Creates the cart UI and renders the current static cart contents.
     *
     * <p>
     * Why this exists: UI is built on-demand when the Cart view is navigated
     * to. The constructor performs layout and reads the static lists to render
     * items.
     */
    public Cart() {
        setLayout(new BorderLayout());
        setBackground(new Color(12, 12, 15));

        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(new Color(12, 12, 15));
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel t = new JLabel("Cart");
        t.setFont(new Font("Inter", Font.BOLD, 32));
        t.setForeground(new Color(248, 250, 252));
        p.add(t);
        p.add(Box.createRigidArea(new Dimension(0, 20)));

        if (items.isEmpty()) {
            JLabel e = new JLabel("No items");
            e.setForeground(new Color(148, 163, 184));
            p.add(e);
        } else {
            for (int i = 0; i < items.size(); i++) {
                JPanel ip = new JPanel(new BorderLayout());
                ip.setBackground(new Color(22, 22, 28));
                ip.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
                ip.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

                JLabel n = new JLabel(items.get(i));
                n.setForeground(new Color(248, 250, 252));
                n.setFont(new Font("Inter", Font.PLAIN, 14));

                JLabel pr = new JLabel("$" + prices.get(i));
                pr.setForeground(new Color(168, 85, 247));
                pr.setFont(new Font("Inter", Font.BOLD, 14));

                JButton b = new JButton("X");
                b.setBackground(new Color(220, 38, 38));
                b.setForeground(Color.WHITE);
                int idx = i;
                b.addActionListener(e -> {
                    // Use provided API to remove item by index then refresh view.
                    // We re-navigate to the Cart view so the CardLayout panel is
                    // recreated/refreshed from the static model. This is simple
                    // but not optimal for large UIs; consider firing an event
                    // to update the existing view instead.
                    removeAt(idx);
                    NavController.getInstance().navigateTo("Cart");
                });

                ip.add(n, BorderLayout.WEST);
                ip.add(pr, BorderLayout.CENTER);
                ip.add(b, BorderLayout.EAST);

                p.add(ip);
                p.add(Box.createRigidArea(new Dimension(0, 10)));
            }

            double tot = 0;
            for (double pr : prices) {
                tot += pr;
            }

            JLabel tl = new JLabel("Total: $" + tot);
            tl.setForeground(new Color(168, 85, 247));
            tl.setFont(new Font("Inter", Font.BOLD, 20));
            p.add(Box.createRigidArea(new Dimension(0, 20)));
            p.add(tl);
        }

        JScrollPane s = new JScrollPane(p);
        s.setBorder(null);
        s.getViewport().setBackground(new Color(12, 12, 15));
        add(s, BorderLayout.CENTER);
    }

    public static void add(String n, double p) {
        items.add(n);
        prices.add(p);
    }

    /**
     * Removes an item at the specified index if present. Safe for use from UI
     * action listeners.
     *
     * @param index index of the item to remove
     */
    public static void removeAt(int index) {
        if (index >= 0 && index < items.size()) {
            items.remove(index);
            prices.remove(index);
        }
    }

    /**
     * Returns the current number of items in the cart.
     *
     * @return item count
     */
    public static int getItemCount() {
        return items.size();
    }

    /**
     * Returns the current total price of items in the cart.
     *
     * @return total price
     */
    public static double getTotal() {
        double tot = 0;
        for (Double pr : prices) {
            tot += pr;
        }
        return tot;
    }
}
