package com.NeonLabs.UI;

import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;

/**
 * Custom scrollbar UI with minimal neon-themed styling.
 *
 * <p>
 * Purpose: - Replace Swing's default scrollbar appearance with a sleek, modern
 * design that fits the neon aesthetic. - Provides fine control over track and
 * thumb colors.
 *
 * Implementation details: - Extends BasicScrollBarUI to override track and
 * thumb painting. - Removes increase/decrease buttons (arrows) by returning
 * zero-sized buttons. - The thumb includes a thin accent line (in the
 * thumbColor) to suggest the neon theme even when scrolling.
 *
 * TODOs/Known issues: - The color calculation for the main thumb body uses
 * integer division (/ 3) which may produce unexpected colors if thumbColor has
 * very low RGB values; consider using a more robust darkening method. - No
 * hover or active state styling; the scrollbar appearance remains static
 * regardless of user interaction.
 */
public class NeonScrollBarUI extends BasicScrollBarUI {

    private final Color trackColor;
    private final Color thumbColor;

    /**
     * Creates a neon-styled scrollbar with custom colors.
     *
     * @param thumbColor the color used for the thumb (main slider)
     * @param trackColor the color used for the track (background)
     */
    public NeonScrollBarUI(Color thumbColor, Color trackColor) {
        this.thumbColor = thumbColor;
        this.trackColor = trackColor;
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return createZeroButton();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return createZeroButton();
    }

    /**
     * Helper to create a button with zero dimensions.
     *
     * <p>
     * This is used to hide the increase/decrease arrow buttons that
     * BasicScrollBarUI normally renders. We do not need them in this minimal
     * design.
     *
     * @return a JButton with zero width and height
     */
    private JButton createZeroButton() {
        JButton button = new JButton();
        Dimension zeroDim = new Dimension(0, 0);
        button.setPreferredSize(zeroDim);
        button.setMinimumSize(zeroDim);
        button.setMaximumSize(zeroDim);
        return button;
    }

    @Override
    protected void configureScrollBarColors() {
        this.thumbColor.darker();
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
        g.setColor(trackColor);
        g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
        if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int x = thumbBounds.x;
        int y = thumbBounds.y;
        int width = thumbBounds.width;
        int height = thumbBounds.height;

        // Main thumb body (darker version of the accent color)
        g2.setColor(new Color(
                thumbColor.getRed() / 3,
                thumbColor.getGreen() / 3,
                thumbColor.getBlue() / 3
        ));

        if (scrollbar.getOrientation() == JScrollBar.VERTICAL) {
            // Vertical scrollbar: center the thumb horizontally, render rounded
            g2.fillRoundRect(x + 2, y, width - 4, height, 4, 4);
        } else {
            // Horizontal scrollbar: center the thumb vertically
            g2.fillRoundRect(x, y + 2, width, height - 4, 4, 4);
        }

        // Neon accent line (small highlight in the bright thumb color)
        g2.setColor(thumbColor);
        if (scrollbar.getOrientation() == JScrollBar.VERTICAL) {
            // Vertical: vertical accent stripe on the right edge
            g2.fillRoundRect(x + width - 3, y + 4, 2, height - 8, 2, 2);
        } else {
            // Horizontal: horizontal accent stripe on the bottom edge
            g2.fillRoundRect(x + 4, y + height - 3, width - 8, 2, 2, 2);
        }

        g2.dispose();
    }
}
