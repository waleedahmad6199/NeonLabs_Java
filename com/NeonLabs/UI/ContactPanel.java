package com.NeonLabs.UI;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.text.JTextComponent;

/**
 * Contact form panel.
 *
 * <p>
 * Responsibilities: - Provide a simple contact form for demo users to send
 * messages. - Display company contact information in info cards.
 *
 * Design decisions: - Uses a scrollable content wrapper to support smaller
 * window heights. - Form submission is simulated with a success dialog;
 * integrate a backend service for real message delivery.
 *
 * TODOs/WARNINGS: - TODO: add server-side submission and validation for message
 * delivery. - WARN: current form does not perform rich validation (email
 * format, rate-limiting, or spam protection).
 */
@SuppressWarnings({"serial", "unused"})
public class ContactPanel extends JPanel {

    // Import colors from HomePanel for consistency
    private static final Color BG_DEEP = HomePanel.BG_DEEP;
    private static final Color BG_ELEVATED = HomePanel.BG_ELEVATED;
    private static final Color CARD_BG = HomePanel.CARD_BG;
    private static final Color NEON_PURPLE = HomePanel.NEON_PURPLE;
    private static final Color TEXT_PRIMARY = HomePanel.TEXT_PRIMARY;
    private static final Color TEXT_SECONDARY = HomePanel.TEXT_SECONDARY;
    private static final Color DIVIDER = HomePanel.DIVIDER;

    public ContactPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(BG_DEEP);

        // Scrollable content
        JPanel contentWrapper = new JPanel(new GridBagLayout());
        contentWrapper.setBackground(BG_DEEP);
        contentWrapper.setBorder(BorderFactory.createEmptyBorder(60, 80, 60, 80));

        JScrollPane scrollPane = new JScrollPane(contentWrapper);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(BG_DEEP);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getVerticalScrollBar().setUI(new NeonScrollBarUI(NEON_PURPLE, BG_DEEP));

        GridBagConstraints mainGbc = new GridBagConstraints();
        mainGbc.gridwidth = GridBagConstraints.REMAINDER;
        mainGbc.anchor = GridBagConstraints.CENTER;

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 48, 0));

        JLabel title = new JLabel("Get in Touch");
        title.setFont(new Font("Inter", Font.BOLD, 42));
        title.setForeground(TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Have questions? We'd love to hear from you.");
        subtitle.setFont(new Font("Inter", Font.PLAIN, 16));
        subtitle.setForeground(TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(title);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        headerPanel.add(subtitle);

        mainGbc.insets = new Insets(0, 0, 0, 0);
        contentWrapper.add(headerPanel, mainGbc);

        // Content Grid (Form + Info Cards)
        JPanel gridPanel = new JPanel(new GridBagLayout());
        gridPanel.setOpaque(false);
        gridPanel.setMaximumSize(new Dimension(1200, Integer.MAX_VALUE));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 12, 0, 12);

        // Left: Contact Form
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.6;
        gbc.weighty = 1.0;
        gridPanel.add(createContactForm(), gbc);

        // Right: Info Cards
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.4;
        gridPanel.add(createInfoCards(), gbc);

        contentWrapper.add(gridPanel, mainGbc);

        add(scrollPane, BorderLayout.CENTER);
    }

    // --- CONTACT FORM ---
    private JPanel createContactForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD_BG);
        form.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(DIVIDER, 1, 16),
                BorderFactory.createEmptyBorder(40, 40, 40, 40)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Form Title
        JLabel formTitle = new JLabel("Send us a message");
        formTitle.setFont(new Font("Inter", Font.BOLD, 24));
        formTitle.setForeground(TEXT_PRIMARY);
        gbc.insets = new Insets(0, 0, 32, 0);
        form.add(formTitle, gbc);

        // Name Field
        addFormField(form, gbc, "Name", "Your name");

        // Email Field
        addFormField(form, gbc, "Email", "you@example.com");

        // Subject Field
        addFormField(form, gbc, "Subject", "How can we help?");

        // Message Area
        JLabel msgLabel = new JLabel("Message");
        msgLabel.setForeground(TEXT_PRIMARY);
        msgLabel.setFont(new Font("Inter", Font.CENTER_BASELINE, 13));
        gbc.insets = new Insets(0, 0, 8, 0);
        form.add(msgLabel, gbc);

        JTextArea msgArea = new JTextArea(6, 20);
        styleTextArea(msgArea);

        JScrollPane scrollPane = new JScrollPane(msgArea);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(DIVIDER, 1, 8),
                BorderFactory.createEmptyBorder(2, 2, 2, 2)
        ));
        scrollPane.getViewport().setBackground(BG_ELEVATED);
        scrollPane.getVerticalScrollBar().setUI(new NeonScrollBarUI(NEON_PURPLE, BG_ELEVATED));

        gbc.insets = new Insets(0, 0, 32, 0);
        form.add(scrollPane, gbc);

        // Submit Button
        JButton submitBtn = createPrimaryButton("Send Message");
        submitBtn.addActionListener(e
                -> JOptionPane.showMessageDialog(form, "Message sent successfully!", "Success", JOptionPane.INFORMATION_MESSAGE)
        );

        gbc.insets = new Insets(0, 0, 0, 0);
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        form.add(submitBtn, gbc);

        return form;
    }

    // --- INFO CARDS ---
    private JPanel createInfoCards() {
        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setOpaque(false);

        // Email Card
        container.add(createInfoCard(
                "Email",
                "support@neonlabs.com",
                "We'll respond within 24 hours"
        ));
        container.add(Box.createRigidArea(new Dimension(0, 16)));

        // Phone Card
        container.add(createInfoCard(
                "Phone",
                "+1 (555) 123-4567",
                "Mon-Fri, 9AM-5PM EST"
        ));
        container.add(Box.createRigidArea(new Dimension(0, 16)));

        // Location Card
        container.add(createInfoCard(
                "Location",
                "123 Neon Drive, Suite 404",
                "Cyber City, CA 90210"
        ));

        container.add(Box.createVerticalGlue());
        return container;
    }

    // --- INFO CARD ---
    private JPanel createInfoCard(String title, String primary, String secondary) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(DIVIDER, 1, 12),
                BorderFactory.createEmptyBorder(24, 24, 24, 24)
        ));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Inter", Font.BOLD, 14));
        titleLabel.setForeground(NEON_PURPLE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel primaryLabel = new JLabel(primary);
        primaryLabel.setFont(new Font("Inter", Font.BOLD, 16));
        primaryLabel.setForeground(TEXT_PRIMARY);
        primaryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel secondaryLabel = new JLabel(secondary);
        secondaryLabel.setFont(new Font("Inter", Font.PLAIN, 13));
        secondaryLabel.setForeground(TEXT_SECONDARY);
        secondaryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(titleLabel);
        card.add(Box.createRigidArea(new Dimension(0, 12)));
        card.add(primaryLabel);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(secondaryLabel);

        return card;
    }

    // --- FORM FIELD HELPER ---
    private void addFormField(JPanel container, GridBagConstraints gbc, String label, String placeholder) {
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setForeground(TEXT_PRIMARY);
        fieldLabel.setFont(new Font("Inter", Font.CENTER_BASELINE, 13));
        gbc.insets = new Insets(0, 0, 8, 0);
        container.add(fieldLabel, gbc);

        JTextField field = new JTextField();
        styleTextField(field, placeholder);
        gbc.insets = new Insets(0, 0, 20, 0);
        container.add(field, gbc);
    }

    // --- STYLE TEXT FIELD ---
    private void styleTextField(JTextComponent field, String placeholder) {
        field.setBackground(BG_ELEVATED);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(NEON_PURPLE);
        field.setFont(new Font("Inter", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(100, 44));

        Border defaultBorder = BorderFactory.createCompoundBorder(
                new RoundedBorder(DIVIDER, 1, 8),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        );
        field.setBorder(defaultBorder);

        // Placeholder
        field.setText(placeholder);
        field.setForeground(TEXT_SECONDARY);

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(TEXT_PRIMARY);
                }
                field.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(NEON_PURPLE, 1, 8),
                        BorderFactory.createEmptyBorder(12, 16, 12, 16)
                ));
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(TEXT_SECONDARY);
                }
                field.setBorder(defaultBorder);
            }
        });
    }

    // --- STYLE TEXT AREA ---
    private void styleTextArea(JTextArea area) {
        area.setBackground(BG_ELEVATED);
        area.setForeground(TEXT_PRIMARY);
        area.setCaretColor(NEON_PURPLE);
        area.setFont(new Font("Inter", Font.PLAIN, 14));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
    }

    // --- PRIMARY BUTTON ---
    private JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Inter", Font.BOLD, 14));
        btn.setBackground(NEON_PURPLE);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(160, 44));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new RoundedBorder(NEON_PURPLE, 0, 8));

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
}
