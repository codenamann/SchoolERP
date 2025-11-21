package ui;

import backend.Database;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

public class DashboardPanel extends JPanel {
    private MainFrame parent;
    private Database db;
    private JLabel lblStudents, lblRevenue;

    public DashboardPanel(MainFrame parent, Database db) {
        this.parent = parent;
        this.db = db;
        setLayout(new BorderLayout(0, 0));
        setBackground(MainFrame.COL_BG);

        // --- 1. TOP BAR ---
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(30, 50, 10, 50));

        JLabel title = new JLabel("School Overview");
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(Color.WHITE);

        // Settings Gear
        JButton btnSettings = new JButton(new SimpleIcon(SimpleIcon.Type.SETTINGS, 26, new Color(148, 163, 184)));
        btnSettings.setContentAreaFilled(false);
        btnSettings.setBorderPainted(false);
        btnSettings.setFocusPainted(false);
        btnSettings.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSettings.addActionListener(e -> openBackdoor());

        topBar.add(title, BorderLayout.WEST);
        topBar.add(btnSettings, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // --- 2. CENTER CONTENT ---
        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.BOTH;

        // Metric 1: Students
        lblStudents = new JLabel("0", SwingConstants.LEFT);
        JPanel card1 = createMetricCard("Active Students", lblStudents, new Color(16, 185, 129));
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 0.5; gbc.weighty = 0.0; // Don't stretch vertically
        gbc.ipady = 40; // Make cards taller
        content.add(card1, gbc);

        // Metric 2: Revenue
        lblRevenue = new JLabel("$0", SwingConstants.LEFT);
        JPanel card2 = createMetricCard("Total Revenue", lblRevenue, new Color(245, 158, 11));
        gbc.gridx = 1; gbc.gridy = 0;
        content.add(card2, gbc);

        // --- HERO CALL TO ACTION BUTTON ---
        // Using a custom JPanel that acts like a button for maximum styling control
        HeroButton btnHero = new HeroButton("Access Student Directory", "Manage Admissions, Fees & Profiles");
        btnHero.addActionListener(e -> parent.showCard("list"));

        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.weighty = 0.0;
        gbc.ipady = 20; // Padding inside the hero button area
        content.add(btnHero, gbc);

        // Wrapper for alignment
        JPanel paddingWrap = new JPanel(new BorderLayout());
        paddingWrap.setOpaque(false);
        paddingWrap.setBorder(BorderFactory.createEmptyBorder(10, 50, 50, 50));
        paddingWrap.add(content, BorderLayout.NORTH); // Align to top

        add(paddingWrap, BorderLayout.CENTER);
    }

    // --- CUSTOM HERO BUTTON COMPONENT ---
    private class HeroButton extends JButton {
        private Color col1 = new Color(59, 130, 246); // Blue 500
        private Color col2 = new Color(37, 99, 235);  // Blue 600
        private boolean isHovered = false;

        public HeroButton(String title, String sub) {
            super();
            setLayout(new BorderLayout(20, 0));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

            // Label Logic
            JLabel lblTitle = new JLabel(title);
            lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
            lblTitle.setForeground(Color.WHITE);

            JLabel lblSub = new JLabel(sub);
            lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            lblSub.setForeground(new Color(219, 234, 254)); // Light Blue Text

            JPanel textPanel = new JPanel(new GridLayout(2, 1));
            textPanel.setOpaque(false);
            textPanel.add(lblTitle);
            textPanel.add(lblSub);

            // Icon
            JLabel icon = new JLabel(new SimpleIcon(SimpleIcon.Type.PROFILE, 40, Color.WHITE));

            add(textPanel, BorderLayout.CENTER);
            add(icon, BorderLayout.EAST); // Icon on the right

            // Hover Animation Logic
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { isHovered = true; repaint(); }
                public void mouseExited(MouseEvent e) { isHovered = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // 1. Draw Shadow
            g2.setColor(new Color(0, 0, 0, 50));
            g2.fillRoundRect(5, 8, w - 10, h - 10, 30, 30);

            // 2. Draw Gradient Background
            GradientPaint gp;
            if (isHovered) {
                // Brighter gradient on hover
                gp = new GradientPaint(0, 0, col1.brighter(), w, h, col2.brighter());
            } else {
                gp = new GradientPaint(0, 0, col1, w, h, col2);
            }
            g2.setPaint(gp);
            g2.fillRoundRect(0, 0, w, h - 5, 30, 30); // -5 to leave room for shadow

            g2.dispose();
            super.paintComponent(g);
        }
    }

    private JPanel createMetricCard(String title, JLabel valueLabel, Color accent) {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(MainFrame.COL_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 6, 0, 0, accent),
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(148, 163, 184));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        valueLabel.setForeground(Color.WHITE);

        p.add(lblTitle, BorderLayout.NORTH);
        p.add(valueLabel, BorderLayout.CENTER);
        return p;
    }

    private void openBackdoor() {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.add(new JLabel("Enter Administrator Key:"), BorderLayout.NORTH);
        JPasswordField pf = new JPasswordField();
        p.add(pf, BorderLayout.CENTER);

        int res = JOptionPane.showConfirmDialog(this, p, "System Settings", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if(res == JOptionPane.OK_OPTION) {
            if(db.license.attemptUnlock(new String(pf.getPassword()))) {
                JOptionPane.showMessageDialog(this, "License Verified. Lifetime Access Granted.");
                refresh();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Key.", "Access Denied", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void refresh() {
        List<String[]> stus = db.readCSV("students.csv");
        lblStudents.setText(String.valueOf(stus.size()));
        double totalRev = 0;
        List<String[]> fees = db.readCSV("fees.csv");
        for(String[] f : fees) totalRev += Double.parseDouble(f[2]);
        lblRevenue.setText("$" + (int)totalRev);
    }
}