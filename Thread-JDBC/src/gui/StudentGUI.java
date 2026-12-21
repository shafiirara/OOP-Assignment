package gui;

import dao.StudentDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import model.Student;

public class StudentGUI extends JFrame {
    private final JTextField tfName = new JTextField(15);
    private final JTextField tfAge = new JTextField(5);
    private final JButton btnAdd = new JButton("Add");
    private final JButton btnDelete = new JButton("Delete");
    private final JButton btnRefresh = new JButton("Refresh");
    private final JButton btnUpdate = new JButton("Update");
    private final JLabel lblStatus = new JLabel("Ready");
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Name", "Age"}, 0);
    private final JTable table = new JTable(model);
    private final StudentDAO dao = new StudentDAO();

    public StudentGUI() {
        super("Student Management - DAO + Thread");

        JPanel inputPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        inputPanel.add(new JLabel("Name:"));
        inputPanel.add(tfName);
        inputPanel.add(new JLabel("Age:"));
        inputPanel.add(tfAge);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(lblStatus);

        add(inputPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addStudentAsync());
        btnUpdate.addActionListener(e -> updateStudentAsync());
        btnDelete.addActionListener(e -> deleteStudentAsync());
        btnRefresh.addActionListener(e -> loadStudentsAsync());

        setSize(540, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);

        loadStudentsAsync();
    }

    private void setBusy(boolean busy, String statusText) {
        btnAdd.setEnabled(!busy);
        btnUpdate.setEnabled(!busy);
        btnDelete.setEnabled(!busy);
        btnRefresh.setEnabled(!busy);
        lblStatus.setText(statusText);
    }

    private void loadStudentsAsync() {
        setBusy(true, "Loading...");
        new Thread(() -> {
            try {
                List<Student> students = dao.getAll();
                SwingUtilities.invokeLater(() -> {
                    model.setRowCount(0);
                    for (Student s : students) {
                        model.addRow(new Object[]{s.getId(), s.getName(), s.getAge()});
                    }
                    setBusy(false, "Ready");
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Error");
                    JOptionPane.showMessageDialog(this, "Error loading: " + e.getMessage());
                });
            }
        }).start();
    }

    private void addStudentAsync() {
        String name = tfName.getText().trim();
        String ageText = tfAge.getText().trim();

        if (name.isEmpty() || ageText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields");
            return;
        }

        final int age;
        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Age must be a valid number");
            return;
        }

        setBusy(true, "Saving...");
        new Thread(() -> {
            try {
                dao.insertWithTransaction(new Student(0, name, age));
                List<Student> updated = dao.getAll();
                SwingUtilities.invokeLater(() -> {
                    model.setRowCount(0);
                    for (Student s : updated) {
                        model.addRow(new Object[]{s.getId(), s.getName(), s.getAge()});
                    }
                    tfName.setText("");
                    tfAge.setText("");
                    setBusy(false, "Saved");
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Failed");
                    JOptionPane.showMessageDialog(this, "Error saving: " + e.getMessage());
                });
            }
        }).start();
    }

    private void deleteStudentAsync() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a row to delete");
            return;
        }

        int id = (int) model.getValueAt(row, 0);
        setBusy(true, "Deleting...");
        new Thread(() -> {
            try {
                dao.deleteWithTransaction(id);
                List<Student> updated = dao.getAll();
                SwingUtilities.invokeLater(() -> {
                    model.setRowCount(0);
                    for (Student s : updated) {
                        model.addRow(new Object[]{s.getId(), s.getName(), s.getAge()});
                    }
                    setBusy(false, "Deleted");
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Failed");
                    JOptionPane.showMessageDialog(this, "Error deleting: " + e.getMessage());
                });
            }
        }).start();
    }
    
    private void updateStudentAsync() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a row to update");
            return;
        }

        String name = tfName.getText().trim();
        String ageText = tfAge.getText().trim();
        if (name.isEmpty() || ageText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill Name and Age to update");
            return;
        }

        final int id = (int) model.getValueAt(row, 0);
        final int age;
        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Age must be a valid number");
            return;
        }

        setBusy(true, "Updating...");
        new Thread(() -> {
            try {
                dao.updateWithTransaction(new Student(id, name, age));
                List<Student> updated = dao.getAll();
                SwingUtilities.invokeLater(() -> {
                    model.setRowCount(0);
                    for (Student s : updated) {
                        model.addRow(new Object[]{s.getId(), s.getName(), s.getAge()});
                    }
                    tfName.setText("");
                    tfAge.setText("");
                    setBusy(false, "Updated");
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Failed");
                    JOptionPane.showMessageDialog(this, "Error updating: " + e.getMessage());
                });
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StudentGUI::new);
    }
}