package com.NeonLabs.UI;

import java.awt.*;
import javax.swing.*;

/**
 * About panel for the application.
 *
 * <p>
 * Responsibilities: - Render an informational, styled HTML representation of
 * the product and technical stack.
 *
 * Design notes: - HTML is used inside a non-editable {@link JTextPane} to get
 * rich typographic control without adding additional heavy UI dependencies. -
 * Colors are pulled from {@link HomePanel} to maintain consistent theming
 * across the app.
 *
 * Warnings/TODOs: - WARN: Content is rendered as HTML and includes inline
 * styles. For production, externalize content and use resource bundles for
 * i18n. - TODO: ensure the HTML/CSS used here is accessible and responsive.
 */
public class AboutPanel extends JPanel {

    // Import colors from HomePanel for consistency
    private static final Color BG_DEEP = HomePanel.BG_DEEP;
    private static final Color BG_ELEVATED = HomePanel.BG_ELEVATED;
    private static final Color CARD_BG = HomePanel.CARD_BG;
    private static final Color NEON_PURPLE = HomePanel.NEON_PURPLE;
    private static final Color TEXT_PRIMARY = HomePanel.TEXT_PRIMARY;
    private static final Color TEXT_SECONDARY = HomePanel.TEXT_SECONDARY;
    private static final Color DIVIDER = HomePanel.DIVIDER;

    private String toHex(Color color) {
        return String.format("#%06x", color.getRGB() & 0x00FFFFFF);
    }

    public AboutPanel() {
        setLayout(new BorderLayout());
        setBackground(BG_DEEP);
        setBorder(BorderFactory.createEmptyBorder(60, 120, 60, 120));

        // Content pane with HTML
        JTextPane contentPane = new JTextPane();
        contentPane.setEditable(false);
        contentPane.setContentType("text/html");
        contentPane.setBackground(BG_DEEP);

        JScrollPane scrollPane = new JScrollPane(contentPane);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(BG_DEEP);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getVerticalScrollBar().setUI(new NeonScrollBarUI(NEON_PURPLE, BG_DEEP));

        // Modern HTML content
        String content = "<html>";
        content += "<head><style>";
        content += "body { font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif; ";
        content += "font-size: 15px; line-height: 1.7; ";
        content += "background-color: " + toHex(BG_DEEP) + "; ";
        content += "color: " + toHex(TEXT_PRIMARY) + "; ";
        content += "padding: 40px; margin: 0; }";

        content += "h1 { color: " + toHex(TEXT_PRIMARY) + "; ";
        content += "font-size: 42px; font-weight: 700; margin: 0 0 12px 0; letter-spacing: -0.5px; }";

        content += "h2 { color: " + toHex(NEON_PURPLE) + "; ";
        content += "font-size: 24px; font-weight: 600; margin: 40px 0 16px 0; }";

        content += ".subtitle { color: " + toHex(TEXT_SECONDARY) + "; ";
        content += "font-size: 18px; margin-bottom: 48px; }";

        content += "p { color: " + toHex(TEXT_SECONDARY) + "; margin: 12px 0; }";

        content += ".card { background-color: " + toHex(CARD_BG) + "; ";
        content += "border: 1px solid " + toHex(DIVIDER) + "; ";
        content += "border-radius: 12px; padding: 24px; margin: 24px 0; }";

        content += ".highlight { color: " + toHex(NEON_PURPLE) + "; font-weight: 600; }";

        content += "ul { color: " + toHex(TEXT_SECONDARY) + "; padding-left: 20px; }";
        content += "li { margin: 8px 0; }";

        content += ".tech-badge { display: inline-block; background-color: " + toHex(BG_ELEVATED) + "; ";
        content += "color: " + toHex(NEON_PURPLE) + "; padding: 6px 12px; ";
        content += "border-radius: 6px; margin: 4px 4px 4px 0; font-size: 13px; font-weight: 500; }";

        content += "</style></head>";

        content += "<body>";

        // Header
        content += "<h1>About Neon Labs</h1>";
        content += "<p class='subtitle'>Professional PC Building Platform</p>";

        // Overview
        content += "<div class='card'>";
        content += "<h2>Project Overview</h2>";
        content += "<p>Neon Labs is a modern desktop application built with <span class='highlight'>Java Swing</span>, ";
        content += "designed to demonstrate professional UI/UX principles in desktop application development. ";
        content += "The platform simulates a PC component configurator with real-time compatibility validation.</p>";
        content += "</div>";

        // Technical Stack
        content += "<div class='card'>";
        content += "<h2>Technical Stack</h2>";
        content += "<p><span class='tech-badge'>Java 21+</span>";
        content += "<span class='tech-badge'>Swing Framework</span>";
        content += "<span class='tech-badge'>MVC Architecture</span>";
        content += "<span class='tech-badge'>Custom UI Components</span></p>";
        content += "<p style='margin-top: 20px;'>The application follows industry best practices including:</p>";
        content += "<ul>";
        content += "<li>Clean separation of concerns with MVC pattern</li>";
        content += "<li>Event-driven architecture using Swing's EDT</li>";
        content += "<li>Custom component styling for modern aesthetics</li>";
        content += "<li>Responsive layout management</li>";
        content += "<li>Professional color theory and typography</li>";
        content += "</ul>";
        content += "</div>";

        // Features
        content += "<div class='card'>";
        content += "<h2>Key Features</h2>";
        content += "<ul>";
        content += "<li><span class='highlight'>Component Catalog:</span> Browse processors, graphics cards, and peripherals</li>";
        content += "<li><span class='highlight'>Advanced Filtering:</span> Sort by category, price range, and manufacturer</li>";
        content += "<li><span class='highlight'>Modern UI:</span> Dark theme with neon purple accents</li>";
        content += "<li><span class='highlight'>Responsive Design:</span> Adaptive layouts for different screen sizes</li>";
        content += "<li><span class='highlight'>User Authentication:</span> Login and registration flows</li>";
        content += "</ul>";
        content += "</div>";

        // Design Philosophy
        content += "<div class='card'>";
        content += "<h2>Design Philosophy</h2>";
        content += "<p>The interface combines <span class='highlight'>minimalism with gaming aesthetics</span>, ";
        content += "creating a professional yet engaging experience. The purple neon accent color provides ";
        content += "visual hierarchy without overwhelming the user, while the dark theme reduces eye strain ";
        content += "during extended use.</p>";
        content += "<p>Every component is carefully crafted with attention to spacing, typography, and color ";
        content += "harmony to create a cohesive and premium user experience.</p>";
        content += "</div>";

        // Footer
        content += "<p style='margin-top: 48px; text-align: center; color: " + toHex(TEXT_SECONDARY) + ";'>";
        content += "Built with passion for desktop application development<br/>";
        content += "<span style='color: " + toHex(NEON_PURPLE) + ";'>© 2025 Neon Labs</span></p>";

        content += "</body></html>";

        contentPane.setText(content);
        contentPane.setCaretPosition(0); // Scroll to top

        add(scrollPane, BorderLayout.CENTER);
    }
}
