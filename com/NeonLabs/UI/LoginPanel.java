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
 * Login form panel.
 *
 * <p>
 * Responsibilities: - Render a simple email/password login form and trigger
 * authentication via {@link UserSession}. - Provide consistent input styling
 * via {@link #styleInput(JTextComponent, String)}.
 *
 * Design notes: - This panel is intentionally simple for demonstration. It
 * performs client-side credential checks via
 * {@link UserSession#checkCredentials} which is an in-memory demo
 * implementation and should not be used in production.
 *
 * TODOs/WARNINGS: - WARN: Password handling here is minimal and not secure;
 * integrate a secure authentication backend and avoid keeping passwords
 * in-memory.
 */
public class LoginPanel extends JPanel {

    // Visual tokens reused from HomePanel for consistency
    private static final Color BG_DEEP = HomePanel.BG_DEEP;
    private static final Color BG_ELEVATED = HomePanel.BG_ELEVATED;
    private static final Color CARD_BG = HomePanel.CARD_BG;
    private static final Color ACCENT_NEON = HomePanel.NEON_PURPLE;
    private static final Color TEXT_PRIMARY = HomePanel.TEXT_PRIMARY;
    private static final Color TEXT_SECONDARY = HomePanel.TEXT_SECONDARY;
    private static final Color DIVIDER = HomePanel.DIVIDER;

    JTextField ef;
    JPasswordField pf;

    public LoginPanel() {
        setLayout(new GridBagLayout());
        setBackground(BG_DEEP);

        JPanel fp = new JPanel(new GridBagLayout());
        fp.setBackground(CARD_BG);
        fp.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(DIVIDER, 1, 16),
                BorderFactory.createEmptyBorder(60, 60, 60, 60)));
        fp.setPreferredSize(new Dimension(500, 600));

        GridBagConstraints g = new GridBagConstraints();
        g.gridwidth = GridBagConstraints.REMAINDER;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        JLabel t = new JLabel("Welcome Back");
        t.setFont(new Font("Inter", Font.BOLD, 36));
        t.setForeground(TEXT_PRIMARY);
        g.insets = new Insets(0, 0, 8, 0);
        fp.add(t, g);

        JLabel st = new JLabel("Sign in to your account");
        st.setFont(new Font("Inter", Font.PLAIN, 14));
        st.setForeground(TEXT_SECONDARY);
        g.insets = new Insets(0, 0, 40, 0);
        fp.add(st, g);

        JLabel el = new JLabel("Email");
        el.setForeground(TEXT_PRIMARY);
        el.setFont(new Font("Inter", Font.PLAIN, 13));
        g.insets = new Insets(0, 0, 8, 0);
        fp.add(el, g);

        ef = new JTextField();
        styleInput(ef, "you@example.com");
        g.insets = new Insets(0, 0, 24, 0);
        fp.add(ef, g);

        JLabel pl = new JLabel("Password");
        pl.setForeground(TEXT_PRIMARY);
        pl.setFont(new Font("Inter", Font.PLAIN, 13));
        g.insets = new Insets(0, 0, 8, 0);
        fp.add(pl, g);

        pf = new JPasswordField();
        styleInput(pf, "Enter your password");
        g.insets = new Insets(0, 0, 12, 0);
        fp.add(pf, g);

        JLabel fl = new JLabel("<html><u>Forgot password?</u></html>");
        fl.setForeground(ACCENT_NEON);
        fl.setFont(new Font("Inter", Font.PLAIN, 13));
        fl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        fl.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                fl.setForeground(new Color(147, 51, 234));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                fl.setForeground(ACCENT_NEON);
            }
        });
        g.insets = new Insets(0, 0, 32, 0);
        fp.add(fl, g);

        JButton lb = createPrimaryButton("Sign In");
        lb.addActionListener(e -> {
            String em = ef.getText();
            String pw = new String(pf.getPassword());

            if (UserSession.checkCredentials(em, pw)) {
                JOptionPane.showMessageDialog(this, "Login successful!");
                NavController.getInstance().navigateTo("Home");
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials!");
            }
        });
        g.insets = new Insets(0, 0, 24, 0);
        fp.add(lb, g);

        JPanel rp = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        rp.setOpaque(false);

        JLabel rt = new JLabel("Don't have an account?");
        rt.setForeground(TEXT_SECONDARY);
        rt.setFont(new Font("Inter", Font.PLAIN, 13));

        JLabel rl = new JLabel("<html><u>Sign up</u></html>");
        rl.setForeground(ACCENT_NEON);
        rl.setFont(new Font("Inter", Font.BOLD, 13));
        rl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        rl.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                NavController.getInstance().navigateTo("Register");
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                rl.setForeground(new Color(147, 51, 234));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                rl.setForeground(ACCENT_NEON);
            }
        });

        rp.add(rt);
        rp.add(rl);
        g.insets = new Insets(0, 0, 0, 0);
        fp.add(rp, g);

        add(fp);
    }

    /**
     * Styles a text component with the app's input appearance and placeholder
     * behavior.
     *
     * @param f input component (text field or password field)
     * @param ph placeholder text to show when empty
     */
    private void styleInput(JTextComponent f, String ph) {
        f.setBackground(BG_ELEVATED);
        f.setForeground(TEXT_PRIMARY);
        f.setCaretColor(ACCENT_NEON);
        f.setFont(new Font("Inter", Font.PLAIN, 14));
        f.setPreferredSize(new Dimension(380, 44));

        Border db = BorderFactory.createCompoundBorder(
                new RoundedBorder(DIVIDER, 1, 8),
                BorderFactory.createEmptyBorder(12, 16, 12, 16));
        f.setBorder(db);

        f.setText(ph);
        f.setForeground(TEXT_SECONDARY);

        f.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (f.getText().equals(ph)) {
                    f.setText("");
                    f.setForeground(TEXT_PRIMARY);
                }
                f.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(ACCENT_NEON, 1, 8),
                        BorderFactory.createEmptyBorder(12, 16, 12, 16)));
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (f.getText().isEmpty()) {
                    f.setText(ph);
                    f.setForeground(TEXT_SECONDARY);
                }
                f.setBorder(db);
            }
        });
    }

    /**
     * Creates a prominent primary-styled button used across auth forms.
     *
     * @param txt visible label
     * @return configured {@link JButton}
     */
    private JButton createPrimaryButton(String txt) {
        JButton b = new JButton(txt);
        b.setFont(new Font("Inter", Font.BOLD, 14));
        b.setBackground(ACCENT_NEON);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setPreferredSize(new Dimension(380, 44));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new RoundedBorder(ACCENT_NEON, 0, 8));

        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                b.setBackground(new Color(147, 51, 234));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                b.setBackground(ACCENT_NEON);
            }
        });

        return b;
    }
}
