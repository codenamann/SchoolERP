package ui;

import backend.Database;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class StudentProfilePanel extends JPanel {
    private MainFrame parent;
    private Database db;
    private String currentStudentId;

    private JLabel lblName, lblId, lblClass;
    private DefaultTableModel feeModel, resultModel;
    private JLabel lblFeeStatus;

    public StudentProfilePanel(MainFrame parent, Database db) {
        this.parent = parent;
        this.db = db;
        setLayout(new BorderLayout());
        setBackground(MainFrame.COL_BG);

        // --- HEADER ---
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(MainFrame.COL_CARD);
        header.setBorder(new EmptyBorder(20, 40, 20, 40));

        // FIX: Back Button is now highly visible
        JButton btnBack = new JButton("Back to Directory");
        btnBack.setIcon(new SimpleIcon(SimpleIcon.Type.BACK, 14, Color.WHITE));
        btnBack.setBackground(new Color(71, 85, 105)); // Slate Blue
        btnBack.setForeground(Color.WHITE);
        btnBack.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnBack.setBorder(new EmptyBorder(10, 20, 10, 20));
        btnBack.setFocusPainted(false);
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBack.addActionListener(e -> parent.showCard("list"));

        // Use a wrapper for the button to prevent it stretching
        JPanel btnWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnWrapper.setOpaque(false);
        btnWrapper.add(btnBack);

        JPanel infoPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        infoPanel.setOpaque(false);
        infoPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        lblName = new JLabel("Student Name");
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblName.setForeground(Color.WHITE);

        JPanel subInfo = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        subInfo.setOpaque(false);
        lblId = new JLabel("ID: ---");
        lblId.setForeground(MainFrame.COL_ACCENT);
        lblId.setFont(new Font("Consolas", Font.BOLD, 16));

        lblClass = new JLabel("  |  Class: ---");
        lblClass.setForeground(Color.GRAY);
        lblClass.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        subInfo.add(lblId);
        subInfo.add(lblClass);
        infoPanel.add(lblName);
        infoPanel.add(subInfo);

        header.add(btnWrapper, BorderLayout.NORTH);
        header.add(infoPanel, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // --- TABS ---
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(MainFrame.COL_BG);
        tabs.setBorder(new EmptyBorder(20, 40, 0, 40));

        tabs.addTab("  Financials & Fees  ", createFeeTab());
        tabs.addTab("  Academic Records  ", createResultTab());

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createFeeTab() {
        JPanel p = new JPanel(new BorderLayout(0, 20));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(20, 0, 0, 0));

        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setOpaque(false);

        lblFeeStatus = new JLabel("Due: $0.00");
        lblFeeStatus.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblFeeStatus.setForeground(new Color(239, 68, 68));

        JButton btnPay = new JButton("Record Payment");
        btnPay.setIcon(new SimpleIcon(SimpleIcon.Type.PAY, 18, Color.WHITE));
        btnPay.setBackground(MainFrame.COL_ACCENT);
        btnPay.setForeground(Color.WHITE);
        btnPay.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnPay.setBorder(new EmptyBorder(10, 20, 10, 20));
        btnPay.setFocusPainted(false);
        btnPay.addActionListener(e -> makePayment());

        statusBar.add(lblFeeStatus, BorderLayout.WEST);
        statusBar.add(btnPay, BorderLayout.EAST);
        p.add(statusBar, BorderLayout.NORTH);

        String[] cols = {"Date", "Amount Paid", "Description / Note"};
        feeModel = new DefaultTableModel(cols, 0);
        JTable tbl = new JTable(feeModel);
        tbl.setRowHeight(30);
        tbl.setShowVerticalLines(false);

        p.add(new JScrollPane(tbl), BorderLayout.CENTER);
        return p;
    }

    private JPanel createResultTab() {
        JPanel p = new JPanel(new BorderLayout(0, 20));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(20, 0, 0, 0));

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actionBar.setOpaque(false);

        JButton btnAdd = new JButton("Add Exam Result");
        btnAdd.setIcon(new SimpleIcon(SimpleIcon.Type.EDIT, 16, Color.WHITE));
        btnAdd.setBackground(new Color(16, 185, 129));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnAdd.setBorder(new EmptyBorder(10, 20, 10, 20));
        btnAdd.setFocusPainted(false);
        btnAdd.addActionListener(e -> addMarks());

        actionBar.add(btnAdd);
        p.add(actionBar, BorderLayout.NORTH);

        String[] cols = {"Exam Name", "Math", "Science", "English", "Total", "Grade"};
        resultModel = new DefaultTableModel(cols, 0);
        JTable tbl = new JTable(resultModel);
        tbl.setRowHeight(30);

        p.add(new JScrollPane(tbl), BorderLayout.CENTER);
        return p;
    }

    public void loadStudent(String id) {
        this.currentStudentId = id;
        String[] s = db.getStudent(id);
        if(s == null) return;
        lblId.setText("ID: " + s[0]);
        lblName.setText(s[1]);
        lblClass.setText("  |  Class: " + s[2]);
        refreshFees(Double.parseDouble(s[3]));
        refreshResults();
    }

    private void refreshFees(double totalFee) {
        feeModel.setRowCount(0);
        double paid = 0;
        for(String[] row : db.readCSV("fees.csv")) {
            if(row[0].equals(currentStudentId)) {
                feeModel.addRow(new Object[]{row[1], row[2], row[3]});
                paid += Double.parseDouble(row[2]);
            }
        }
        double due = totalFee - paid;
        if(due > 0) {
            lblFeeStatus.setText("Balance Due: $" + due);
            lblFeeStatus.setForeground(new Color(239, 68, 68));
        } else {
            lblFeeStatus.setText("No Dues (Fully Paid)");
            lblFeeStatus.setForeground(new Color(16, 185, 129));
        }
    }

    private void refreshResults() {
        resultModel.setRowCount(0);
        for(String[] row : db.readCSV("marks.csv")) {
            if(row[0].equals(currentStudentId)) resultModel.addRow(new Object[]{row[1], row[2], row[3], row[4], row[5], row[6]});
        }
    }

    private void makePayment() {
        String amtStr = JOptionPane.showInputDialog(this, "Enter Payment Amount ($):");
        if(amtStr == null) return;
        try {
            double amt = Double.parseDouble(amtStr);
            db.addTransaction(currentStudentId, amt, "Tuition Fee Payment");
            JOptionPane.showMessageDialog(this, "Payment Recorded Successfully.");
            loadStudent(currentStudentId);
        } catch(Exception e) { JOptionPane.showMessageDialog(this, "Invalid Amount."); }
    }

    private void addMarks() {
        JTextField tExam = new JTextField();
        JTextField tM = new JTextField();
        JTextField tS = new JTextField();
        JTextField tE = new JTextField();
        Object[] msg = {"Exam Name:", tExam, "Math:", tM, "Science:", tS, "English:", tE};
        if(JOptionPane.showConfirmDialog(this, msg, "Enter Marks", JOptionPane.OK_CANCEL_OPTION) == 0) {
            try {
                db.addResult(currentStudentId, tExam.getText(), Integer.parseInt(tM.getText()), Integer.parseInt(tS.getText()), Integer.parseInt(tE.getText()));
                loadStudent(currentStudentId);
            } catch(Exception e) { JOptionPane.showMessageDialog(this, "Invalid Inputs."); }
        }
    }
}