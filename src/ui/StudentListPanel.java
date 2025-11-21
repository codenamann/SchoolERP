package ui;

import backend.Database;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class StudentListPanel extends JPanel {
    private MainFrame parent;
    private Database db;
    private DefaultTableModel model;
    private JTable table;
    private JTextField txtSearch;

    public StudentListPanel(MainFrame parent, Database db) {
        this.parent = parent;
        this.db = db;
        setLayout(new BorderLayout(0, 0));
        setBackground(MainFrame.COL_BG);

        // --- TOOLBAR ---
        JPanel toolbar = new JPanel(new BorderLayout(20, 0));
        toolbar.setBackground(MainFrame.COL_BG);
        toolbar.setBorder(new EmptyBorder(25, 40, 25, 40));

        // Left: Back Button
        JPanel leftBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        leftBox.setOpaque(false);

        JButton btnBack = createIconButton(SimpleIcon.Type.BACK, "Back");
        btnBack.addActionListener(e -> parent.showCard("dashboard"));

        JLabel lblTitle = new JLabel("Student Directory");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);

        leftBox.add(btnBack);
        leftBox.add(lblTitle);
        toolbar.add(leftBox, BorderLayout.WEST);

        // Right: Actions
        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightBox.setOpaque(false);

        txtSearch = new JTextField(15);
        txtSearch.putClientProperty("JTextField.placeholderText", "Search by Name or ID...");
        txtSearch.putClientProperty("JComponent.roundRect", true);

        JButton btnSearch = createIconButton(SimpleIcon.Type.SEARCH, "");
        btnSearch.setToolTipText("Filter List");
        btnSearch.addActionListener(e -> filterList());

        // Delete Button (Red)
        JButton btnDelete = createPrimaryButton("Delete", new Color(220, 38, 38), SimpleIcon.Type.DELETE);
        btnDelete.addActionListener(e -> deleteSelected());

        JButton btnOpen = createPrimaryButton("View Profile", new Color(59, 130, 246), SimpleIcon.Type.PROFILE);
        btnOpen.addActionListener(e -> openSelected());

        JButton btnAdd = createPrimaryButton("New Admission", new Color(16, 185, 129), SimpleIcon.Type.ADD);
        btnAdd.addActionListener(e -> showAddDialog());

        rightBox.add(txtSearch);
        rightBox.add(btnSearch);
        rightBox.add(Box.createHorizontalStrut(10));
        rightBox.add(btnDelete); // Added Delete
        rightBox.add(btnOpen);
        rightBox.add(btnAdd);
        toolbar.add(rightBox, BorderLayout.EAST);

        add(toolbar, BorderLayout.NORTH);

        // --- TABLE ---
        String[] cols = {"ID", "Full Name", "Class / Course", "Annual Fee"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(40);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setShowVerticalLines(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new EmptyBorder(0, 40, 40, 40));
        scroll.getViewport().setBackground(MainFrame.COL_CARD);

        add(scroll, BorderLayout.CENTER);
    }

    private JButton createIconButton(SimpleIcon.Type iconType, String text) {
        JButton b = new JButton(text);
        b.setIcon(new SimpleIcon(iconType, 16, Color.WHITE));
        b.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        b.setForeground(Color.WHITE);
        b.setBackground(new Color(255,255,255,20));
        b.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        b.setFocusPainted(false);
        return b;
    }

    private JButton createPrimaryButton(String text, Color bg, SimpleIcon.Type iconType) {
        JButton b = new JButton(text);
        b.setIcon(new SimpleIcon(iconType, 16, Color.WHITE));
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setForeground(Color.WHITE);
        b.setBackground(bg);
        b.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void showAddDialog() {
        JTextField tName = new JTextField();
        JTextField tClass = new JTextField();
        JTextField tFee = new JTextField();
        Object[] message = { "Full Name:", tName, "Class/Grade:", tClass, "Total Annual Fee ($):", tFee };

        int option = JOptionPane.showConfirmDialog(this, message, "New Student Admission", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                double fee = Double.parseDouble(tFee.getText());
                if(tName.getText().isEmpty()) throw new Exception("Name required");
                db.addStudent(tName.getText(), tClass.getText(), fee);
                refresh();
                JOptionPane.showMessageDialog(this, "Success! Student Added.");
            } catch(Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void openSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student first.");
            return;
        }
        String id = (String) model.getValueAt(row, 0);
        parent.openStudentProfile(id);
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student to delete.");
            return;
        }
        String id = (String) model.getValueAt(row, 0);
        String name = (String) model.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete " + name + "?\nThis will wipe Fees and Exam history permanently.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            db.deleteStudent(id);
            refresh();
            JOptionPane.showMessageDialog(this, "Student Record Deleted.");
        }
    }

    private void filterList() {
        String q = txtSearch.getText().toLowerCase();
        model.setRowCount(0);
        for(String[] row : db.readCSV("students.csv")) {
            if(row[0].toLowerCase().contains(q) || row[1].toLowerCase().contains(q)) model.addRow(row);
        }
    }

    public void refresh() {
        model.setRowCount(0);
        for(String[] row : db.readCSV("students.csv")) model.addRow(row);
    }
}