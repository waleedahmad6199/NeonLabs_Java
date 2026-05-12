package com.NeonLabs.UI;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.border.AbstractBorder;

/**
 * Custom border with rounded corners for modern, sleek component styling.
 *
 * <p>
 * Purpose: - Provides a simple, reusable border implementation that Swing's
 * built-in borders do not offer with full control. - Supports configurable
 * corner radius, thickness, and color.
 *
 * Implementation notes: - Uses a RoundRectangle2D with Graphics2D antialiasing
 * for smooth edges. - Implements getBorderInsets to ensure proper spacing
 * around the border. - Not opaque (isBorderOpaque = false) so the component
 * background shows through.
 *
 * TODOs/Known limitations: - Does not support gradient or multi-color borders
 * (single solid color only). - Corner rendering may have slight pixel
 * misalignment depending on the radius and thickness combination; minor
 * rendering artifacts are expected for very small radii or thick borders.
 */
public class RoundedBorder extends AbstractBorder {

    private final Color color;
    private final int radius;
    private final int thickness;

    /**
     * Creates a rounded border with the specified parameters.
     *
     * @param color the border color
     * @param thickness the line thickness in pixels (0 for hairline)
     * @param radius the corner radius in pixels
     */
    public RoundedBorder(Color color, int thickness, int radius) {
        this.color = color;
        this.thickness = thickness;
        this.radius = radius;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(thickness));

        // Adjust for stroke thickness to prevent clipping at edges
        int offset = thickness / 2;
        g2.draw(new RoundRectangle2D.Double(
                x + offset,
                y + offset,
                width - thickness,
                height - thickness,
                radius,
                radius
        ));

        g2.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) {
        int inset = thickness + 2;
        return new Insets(inset, inset, inset, inset);
    }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        int inset = thickness + 2;
        insets.left = insets.top = insets.right = insets.bottom = inset;
        return insets;
    }

    @Override
    public boolean isBorderOpaque() {
        return false;
    }
}
