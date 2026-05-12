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
 * User registration panel.
 *
 * <p>
 * Responsibilities: - Collects username, email and password input and delegates
 * user creation to {@link UserSession#registerUser}.
 *
 * <p>
 * Important notes: - This implementation is intentionally simple for the demo
 * and does not include robust input validation, password strength checks, or
 * server-side verification. Do not reuse this code for production
 * authentication/storage without securing the backend.
 *
 * TODOs/WARNINGS: - TODO: add email format validation and password strength
 * meter. - WARN: avoid storing raw passwords; use secure hashing and a backend.
 */
public class RegisterPanel extends JPanel {

    // Visual tokens reused from HomePanel for consistency
    private static final Color BG_DEEP = HomePanel.BG_DEEP;
    private static final Color BG_ELEVATED = HomePanel.BG_ELEVATED;
    private static final Color CARD_BG = HomePanel.CARD_BG;
    private static final Color ACCENT_NEON = HomePanel.NEON_PURPLE;
    private static final Color TEXT_PRIMARY = HomePanel.TEXT_PRIMARY;
    private static final Color TEXT_SECONDARY = HomePanel.TEXT_SECONDARY;
    private static final Color DIVIDER = HomePanel.DIVIDER;

    JTextField uf;
    JTextField ef;
    JPasswordField pf;
    JPasswordField cf;

    /**
     * Builds the registration form and attaches simple submit behavior.
     *
     * Side-effects: calls {@link UserSession#registerUser} on submit and
     * navigates to the Login view on success.
     */
    public RegisterPanel() {
        setLayout(new GridBagLayout());
        setBackground(BG_DEEP);

        JPanel fp = new JPanel(new GridBagLayout());
        fp.setBackground(CARD_BG);
        fp.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(DIVIDER, 1, 16),
                BorderFactory.createEmptyBorder(60, 60, 60, 60)));
        fp.setPreferredSize(new Dimension(500, 720));

        GridBagConstraints g = new GridBagConstraints();
        g.gridwidth = GridBagConstraints.REMAINDER;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        JLabel t = new JLabel("Create Account");
        t.setFont(new Font("Inter", Font.BOLD, 36));
        t.setForeground(TEXT_PRIMARY);
        g.insets = new Insets(0, 0, 8, 0);
        fp.add(t, g);

        JLabel st = new JLabel("Join Neon Labs today");
        st.setFont(new Font("Inter", Font.PLAIN, 14));
        st.setForeground(TEXT_SECONDARY);
        g.insets = new Insets(0, 0, 32, 0);
        fp.add(st, g);

        JLabel ul = new JLabel("Username");
        ul.setForeground(TEXT_PRIMARY);
        ul.setFont(new Font("Inter", Font.PLAIN, 13));
        g.insets = new Insets(0, 0, 8, 0);
        fp.add(ul, g);

        uf = new JTextField();
        styleInput(uf, "Choose a username");
        g.insets = new Insets(0, 0, 20, 0);
        fp.add(uf, g);

        JLabel el = new JLabel("Email");
        el.setForeground(TEXT_PRIMARY);
        el.setFont(new Font("Inter", Font.PLAIN, 13));
        g.insets = new Insets(0, 0, 8, 0);
        fp.add(el, g);

        ef = new JTextField();
        styleInput(ef, "you@example.com");
        g.insets = new Insets(0, 0, 20, 0);
        fp.add(ef, g);

        JLabel pl = new JLabel("Password");
        pl.setForeground(TEXT_PRIMARY);
        pl.setFont(new Font("Inter", Font.PLAIN, 13));
        g.insets = new Insets(0, 0, 8, 0);
        fp.add(pl, g);

        pf = new JPasswordField();
        styleInput(pf, "Create a password");
        g.insets = new Insets(0, 0, 20, 0);
        fp.add(pf, g);

        JLabel cl = new JLabel("Confirm Password");
        cl.setForeground(TEXT_PRIMARY);
        cl.setFont(new Font("Inter", Font.PLAIN, 13));
        g.insets = new Insets(0, 0, 8, 0);
        fp.add(cl, g);

        cf = new JPasswordField();
        styleInput(cf, "Confirm your password");
        g.insets = new Insets(0, 0, 32, 0);
        fp.add(cf, g);

        JButton rb = createPrimaryButton("Create Account");
        rb.addActionListener(e -> {
            String usr = uf.getText();
            String em = ef.getText();
            String pw = new String(pf.getPassword());
            String cpw = new String(cf.getPassword());

            if (pw.equals(cpw)) {
                UserSession.registerUser(usr, em, pw);
                JOptionPane.showMessageDialog(this, "Registration successful!");
                NavController.getInstance().navigateTo("Login");
            } else {
                JOptionPane.showMessageDialog(this, "Passwords don't match!");
            }
        });
        g.insets = new Insets(0, 0, 24, 0);
        fp.add(rb, g);

        JPanel lp = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        lp.setOpaque(false);

        JLabel lt = new JLabel("Already have an account?");
        lt.setForeground(TEXT_SECONDARY);
        lt.setFont(new Font("Inter", Font.PLAIN, 13));

        JLabel ll = new JLabel("<html><u>Sign in</u></html>");
        ll.setForeground(ACCENT_NEON);
        ll.setFont(new Font("Inter", Font.BOLD, 13));
        ll.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        ll.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                NavController.getInstance().navigateTo("Login");
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                ll.setForeground(new Color(147, 51, 234));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                ll.setForeground(ACCENT_NEON);
            }
        });

        lp.add(lt);
        lp.add(ll);
        g.insets = new Insets(0, 0, 0, 0);
        fp.add(lp, g);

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
