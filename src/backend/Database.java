package backend;

import java.io.*;
import java.util.*;

public class Database {
    private final String DIR = "data/";
    public LicenseManager license = new LicenseManager();

    public Database() {
        new File(DIR).mkdirs();
    }

    // --- GENERIC IO ---
    public List<String[]> readCSV(String filename) {
        List<String[]> list = new ArrayList<>();
        File f = new File(DIR + filename);
        if(!f.exists()) return list;

        try(BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while((line = br.readLine()) != null) list.add(line.split(","));
        } catch(Exception e) { e.printStackTrace(); }
        return list;
    }

    public void appendCSV(String filename, String data) {
        if(!license.canWriteData()) {
            throw new RuntimeException("TRIAL EXPIRED. CANNOT SAVE DATA.");
        }
        try(BufferedWriter bw = new BufferedWriter(new FileWriter(DIR + filename, true))) {
            bw.write(data);
            bw.newLine();
        } catch(Exception e) { e.printStackTrace(); }
    }

    // Helper to rewrite file (used for deletion)
    private void rewriteFile(String filename, List<String> lines) {
        if(!license.canWriteData()) return;
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(DIR + filename))) {
            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // --- STUDENT LOGIC ---
    public void addStudent(String name, String grade, double totalFee) {
        String id = "STU-" + (System.currentTimeMillis() / 1000);
        appendCSV("students.csv", id + "," + name + "," + grade + "," + totalFee);
    }

    public String[] getStudent(String id) {
        for(String[] row : readCSV("students.csv")) {
            if(row[0].equals(id)) return row;
        }
        return null;
    }

    public void deleteStudent(String id) {
        // 1. Remove from Students
        List<String[]> students = readCSV("students.csv");
        List<String> newStudents = new ArrayList<>();
        for(String[] row : students) {
            if(!row[0].equals(id)) newStudents.add(String.join(",", row));
        }
        rewriteFile("students.csv", newStudents);

        // 2. Remove from Fees
        List<String[]> fees = readCSV("fees.csv");
        List<String> newFees = new ArrayList<>();
        for(String[] row : fees) {
            if(!row[0].equals(id)) newFees.add(String.join(",", row));
        }
        rewriteFile("fees.csv", newFees);

        // 3. Remove from Marks
        List<String[]> marks = readCSV("marks.csv");
        List<String> newMarks = new ArrayList<>();
        for(String[] row : marks) {
            if(!row[0].equals(id)) newMarks.add(String.join(",", row));
        }
        rewriteFile("marks.csv", newMarks);
    }

    // --- FEE LOGIC ---
    public void addTransaction(String studentId, double amount, String desc) {
        String date = java.time.LocalDate.now().toString();
        appendCSV("fees.csv", studentId + "," + date + "," + amount + "," + desc);
    }

    public double getPaidAmount(String studentId) {
        double total = 0;
        for(String[] row : readCSV("fees.csv")) {
            if(row[0].equals(studentId)) total += Double.parseDouble(row[2]);
        }
        return total;
    }

    // --- ACADEMIC LOGIC ---
    public void addResult(String id, String exam, int m, int s, int e) {
        int total = m + s + e;
        double per = total / 3.0;
        String grade = per >= 90 ? "A+" : per >= 75 ? "A" : per >= 60 ? "B" : "C";
        appendCSV("marks.csv", id + "," + exam + "," + m + "," + s + "," + e + "," + total + "," + grade);
    }
}