package santhosh;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

public class CarMaintenanceScheduler extends JFrame {
    private JTextField txtModel, txtOwner, txtDate, txtTask;
    private DefaultTableModel tableModel;
    private JTable table;
    private java.util.List<Record> recordList = new ArrayList<>();
    private static final String FILE_NAME = "maintenance_records.txt";

    public CarMaintenanceScheduler() {
        setTitle("🚗 Car Maintenance Scheduler");
        setSize(850, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel lblHeader = new JLabel("CAR MAINTENANCE SCHEDULER", JLabel.CENTER);
        lblHeader.setFont(new Font("Arial", Font.BOLD, 20));
        lblHeader.setForeground(new Color(0, 102, 204));

        JPanel inputPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Add / Update Maintenance"));
        txtModel = new JTextField();
        txtOwner = new JTextField();
        txtDate = new JTextField();
        txtTask = new JTextField();
        inputPanel.add(new JLabel("Car Model:"));
        inputPanel.add(txtModel);
        inputPanel.add(new JLabel("Owner Name:"));
        inputPanel.add(txtOwner);
        inputPanel.add(new JLabel("Maintenance Date (dd-mm-yyyy):"));
        inputPanel.add(txtDate);
        inputPanel.add(new JLabel("Task Description:"));
        inputPanel.add(txtTask);

        JButton btnAdd = new JButton("Add Task");
        JButton btnComplete = new JButton("Mark Completed");
        JButton btnView = new JButton("View All");
        JButton btnSave = new JButton("Save Data");
        JButton btnLoad = new JButton("Load Data");
        JButton btnClear = new JButton("Clear Fields");
        JPanel btnPanel = new JPanel(new FlowLayout());
        btnPanel.add(btnAdd); btnPanel.add(btnComplete);
        btnPanel.add(btnView); btnPanel.add(btnSave);
        btnPanel.add(btnLoad); btnPanel.add(btnClear);

        String[] cols = {"Car Model", "Owner", "Date", "Task", "Status"};
        tableModel = new DefaultTableModel(cols, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        setLayout(new BorderLayout());
        add(lblHeader, BorderLayout.NORTH);
        add(inputPanel, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
        add(scrollPane, BorderLayout.EAST);

        btnAdd.addActionListener(e -> addRecord());
        btnComplete.addActionListener(e -> markCompleted());
        btnView.addActionListener(e -> refreshTable());
        btnSave.addActionListener(e -> saveToFile());
        btnLoad.addActionListener(e -> loadFromFile());
        btnClear.addActionListener(e -> clearFields());

        loadFromFile();
    }

    private void addRecord() {
        String model = txtModel.getText().trim();
        String owner = txtOwner.getText().trim();
        String date = txtDate.getText().trim();
        String task = txtTask.getText().trim();
        if (model.isEmpty() || owner.isEmpty() || date.isEmpty() || task.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!");
            return;
        }
        recordList.add(new Record(model, owner, date, task, "Pending"));
        refreshTable(); clearFields();
    }

    private void markCompleted() {
        int selected = table.getSelectedRow();
        if (selected == -1) {
            JOptionPane.showMessageDialog(this, "Select a record to mark as completed.");
            return;
        }
        recordList.get(selected).setStatus("Completed");
        refreshTable();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Record r : recordList) {
            tableModel.addRow(new Object[]{r.model, r.owner, r.date, r.task, r.status});
        }
    }

    private void saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Record r : recordList) {
                pw.println(r.model + "," + r.owner + "," + r.date + "," + r.task + "," + r.status);
            }
            JOptionPane.showMessageDialog(this, "Data saved successfully!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving file!");
        }
    }

    private void loadFromFile() {
        recordList.clear();
        File file = new File(FILE_NAME);
        if (!file.exists()) return;
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String[] parts = sc.nextLine().split(",");
                if (parts.length == 5)
                    recordList.add(new Record(parts[0], parts[1], parts[2], parts[3], parts[4]));
            }
            refreshTable();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading data!");
        }
    }

    private void clearFields() {
        txtModel.setText("");
        txtOwner.setText("");
        txtDate.setText("");
        txtTask.setText("");
    }

    static class Record {
        String model, owner, date, task, status;
        Record(String m, String o, String d, String t, String s) {
            model = m; owner = o; date = d; task = t; status = s;
        }
        void setStatus(String s) { status = s; }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CarMaintenanceScheduler().setVisible(true));
    }
}
