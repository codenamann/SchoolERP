package ui;

import backend.Database;
import com.formdev.flatlaf.FlatDarkLaf;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame {

    // --- CHANGE YOUR NAME HERE ---
    public static final String DEVELOPER_NAME = "Rakhi";
    // -----------------------------

    // THEME COLORS
    public static final Color COL_BG = new Color(15, 23, 42);       // Deepest Blue
    public static final Color COL_CARD = new Color(30, 41, 59);     // Card BG
    public static final Color COL_ACCENT = new Color(59, 130, 246); // Bright Blue
    public static final Color COL_TEXT = new Color(241, 245, 249);  // White-ish

    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);
    private Database db = new Database();

    // Screens
    private DashboardPanel dashboard;
    private StudentListPanel studentList;
    private StudentProfilePanel studentProfile;

    public MainFrame() {
        setTitle("SchoolHub ERP 2.0");
        setSize(1280, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Initialize Screens
        dashboard = new DashboardPanel(this, db);
        studentList = new StudentListPanel(this, db);
        studentProfile = new StudentProfilePanel(this, db);

        mainPanel.add(dashboard, "dashboard");
        mainPanel.add(studentList, "list");
        mainPanel.add(studentProfile, "profile");

        add(mainPanel, BorderLayout.CENTER);

        // --- ADD DEVELOPER FOOTER ---
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(COL_BG);
        footer.setBorder(new EmptyBorder(5, 20, 5, 20));

        JLabel lblDev = new JLabel("Developed by " + DEVELOPER_NAME);
        lblDev.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblDev.setForeground(new Color(100, 116, 139)); // Slate Gray (Subtle)

        footer.add(lblDev);
        add(footer, BorderLayout.SOUTH);
    }

    public void showCard(String name) {
        cardLayout.show(mainPanel, name);
        // Refresh logic
        if(name.equals("dashboard")) dashboard.refresh();
        if(name.equals("list")) studentList.refresh();
    }

    public void openStudentProfile(String studentId) {
        studentProfile.loadStudent(studentId);
        cardLayout.show(mainPanel, "profile");
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
            // Global Styling
            UIManager.put("Panel.background", COL_BG);
            UIManager.put("Label.foreground", COL_TEXT);
            UIManager.put("Button.arc", 15);
        } catch (Exception e) {}

        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}