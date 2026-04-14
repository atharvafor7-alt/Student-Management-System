import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.*;

// Student Class Definition
class Student {
    private int rollNo;
    private String name;
    private double marks;
    private int attendance;

    public Student(int rollNo, String name, double marks, int attendance) {
        this.rollNo = rollNo;
        this.name = name;
        this.marks = marks;
        this.attendance = attendance;
    }

    public int getRollNo() { return rollNo; }
    public String getName() { return name; }
    public double getMarks() { return marks; }
    public int getAttendance() { return attendance; }
    
    public String getGrade() {
        if (marks >= 90) return "A";
        else if (marks >= 75) return "B";
        else if (marks >= 50) return "C";
        else return "F";
    }

    // Improved: Using "|" as delimiter (safer than "," to handle names with commas)
    public String toFileString() {
        return rollNo + "|" + name + "|" + marks + "|" + attendance;
    }
}

public class StudentGUI {
    static ArrayList<Student> students = new ArrayList<>();
    static final String FILE_NAME = "students.txt";
    
    private JFrame frame;
    private JTable table;
    private DefaultTableModel model;
    private JLabel statusLabel;

    public StudentGUI() {
        frame = new JFrame("Student Management System");
        frame.setSize(800, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        model = new DefaultTableModel(new String[]{"Roll No", "Name", "Marks", "Attendance", "Grade"}, 0);
        table = new JTable(model);

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        
        JButton addBtn = new JButton("Add");
        JButton editBtn = new JButton("Edit");
        JButton deleteBtn = new JButton("Delete");
        JButton saveBtn = new JButton("Save");
        
        statusLabel = new JLabel("Total Students: 0");
        
        panel.add(addBtn);
        panel.add(editBtn);
        panel.add(deleteBtn);
        panel.add(saveBtn);
        panel.add(statusLabel);

        frame.add(new JScrollPane(table), BorderLayout.CENTER);
        frame.add(panel, BorderLayout.SOUTH);

        loadFromFile();
        refreshTable();

        addBtn.addActionListener(e -> addStudent());
        editBtn.addActionListener(e -> editStudent());
        deleteBtn.addActionListener(e -> deleteStudent());
        saveBtn.addActionListener(e -> saveToFile());

        frame.setVisible(true);
    }

    // Helper: Check if roll number already exists (excluding a specific index for editing)
    private boolean rollExists(int roll, int excludeIndex) {
        for (int i = 0; i < students.size(); i++) {
            if (i != excludeIndex && students.get(i).getRollNo() == roll) {
                return true;
            }
        }
        return false;
    }

    // Helper: Sort students by roll number (keeps data organized)
    private void sortStudents() {
        students.sort(Comparator.comparingInt(Student::getRollNo));
    }

    // Improved reusable input dialog with full validation
    private Student showInputDialog(String title, Student existingStudent) {
        JTextField rollField = new JTextField(existingStudent != null ? String.valueOf(existingStudent.getRollNo()) : "");
        JTextField nameField = new JTextField(existingStudent != null ? existingStudent.getName() : "");
        JTextField marksField = new JTextField(existingStudent != null ? String.valueOf(existingStudent.getMarks()) : "0");
        JTextField attendanceField = new JTextField(existingStudent != null ? String.valueOf(existingStudent.getAttendance()) : "0");

        Object[] fields = {
            "Roll No:", rollField,
            "Name:", nameField,
            "Marks:", marksField,
            "Attendance:", attendanceField
        };

        int option = JOptionPane.showConfirmDialog(frame, fields, title, JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String nameStr = nameField.getText().trim();
                if (nameStr.isEmpty()) {
                    throw new IllegalArgumentException("Name cannot be empty.");
                }
                int roll = Integer.parseInt(rollField.getText().trim());
                if (roll <= 0) {
                    throw new IllegalArgumentException("Roll No must be a positive integer.");
                }
                double marksVal = Double.parseDouble(marksField.getText().trim());
                if (marksVal < 0 || marksVal > 100) {
                    throw new IllegalArgumentException("Marks must be between 0 and 100.");
                }
                int att = Integer.parseInt(attendanceField.getText().trim());
                if (att < 0 || att > 100) {
                    throw new IllegalArgumentException("Attendance must be between 0 and 100.");
                }
                return new Student(roll, nameStr, marksVal, att);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Invalid Input. Please enter valid numbers for Roll No, Marks, and Attendance.");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(frame, ex.getMessage());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Unexpected error: " + ex.getMessage());
            }
        }
        return null;
    }

    void addStudent() {
        Student newStudent = showInputDialog("Add Student", null);
        if (newStudent != null) {
            if (rollExists(newStudent.getRollNo(), -1)) {
                JOptionPane.showMessageDialog(frame, "Roll number already exists!");
                return;
            }
            students.add(newStudent);
            sortStudents();
            refreshTable();
        }
    }

    void editStudent() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            Student current = students.get(row);
            Student updated = showInputDialog("Edit Student", current);
            if (updated != null) {
                if (rollExists(updated.getRollNo(), row)) {
                    JOptionPane.showMessageDialog(frame, "Roll number already exists!");
                    return;
                }
                students.set(row, updated);
                sortStudents();
                refreshTable();
            }
        } else {
            JOptionPane.showMessageDialog(frame, "Please select a row to edit.");
        }
    }

    void deleteStudent() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            students.remove(row);
            sortStudents();
            refreshTable();
        } else {
            JOptionPane.showMessageDialog(frame, "Please select a row to delete.");
        }
    }

    void refreshTable() {
        model.setRowCount(0);
        for (Student s : students) {
            model.addRow(new Object[]{
                s.getRollNo(), s.getName(), s.getMarks(), s.getAttendance(), s.getGrade()
            });
        }
        statusLabel.setText("Total Students: " + students.size());
    }

    void saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Student s : students) {
                pw.println(s.toFileString());
            }
            JOptionPane.showMessageDialog(frame, "Saved Successfully!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "Error Saving File: " + e.getMessage());
        }
    }

    void loadFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            students.clear();
            while ((line = br.readLine()) != null) {
                // Improved: Split by "|" (safer delimiter)
                String[] data = line.split("\\|");
                if (data.length == 4) {
                    try {
                        students.add(new Student(
                            Integer.parseInt(data[0].trim()),
                            data[1].trim(),
                            Double.parseDouble(data[2].trim()),
                            Integer.parseInt(data[3].trim())
                        ));
                    } catch (Exception ignored) {
                        // Skip corrupt lines silently (robustness improvement)
                    }
                }
            }
            sortStudents();
        } catch (Exception e) {
            System.out.println("Error loading data: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentGUI());
    }
}
