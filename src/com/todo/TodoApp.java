package com.todo;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TodoApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SplashScreen().setVisible(true));
    }
}

// ===================== SPLASH SCREEN =====================
class SplashScreen extends JWindow {
    private JProgressBar progressBar;

    public SplashScreen() {
        setSize(600, 400);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                Color c1 = new Color(25, 60, 150);
                Color c2 = new Color(100, 149, 237);
                GradientPaint gp = new GradientPaint(0, 0, c1, 0, getHeight(), c2);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        JLabel title = new JLabel("🌟 My Todo List App 🌟", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(Color.WHITE);

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setForeground(new Color(0, 153, 76));
        progressBar.setBackground(Color.WHITE);

        panel.add(title, BorderLayout.CENTER);
        panel.add(progressBar, BorderLayout.SOUTH);
        add(panel);

        startLoading();
    }

    private void startLoading() {
        new Thread(() -> {
            try {
                for (int i = 0; i <= 100; i++) {
                    progressBar.setValue(i);
                    Thread.sleep(50); // faster
                }
                SwingUtilities.invokeLater(() -> {
                    new MainFrame().setVisible(true);
                    dispose();
                });
            } catch (InterruptedException ignored) {}
        }).start();
    }
}

// ===================== MAIN FRAME =====================
class MainFrame extends JFrame {

    private DefaultTableModel tableModel;
    private JTable taskTable;
    private JTextField titleField, categoryField;
    private JTextArea descField;
    private JComboBox<String> priorityCombo, yearCombo, monthCombo, dayCombo;
    private JButton addBtn, editBtn, deleteBtn, saveBtn, printBtn, modeBtn;
    private boolean darkMode = false;
    private final File saveFile = new File("tasks.dat");

    public MainFrame() {
        setTitle("Enterprise Todo List");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        initUI();
        loadTasks();
    }

    private void initUI() {
        // Title
        JLabel title = new JLabel("🌟 Enterprise Todo List", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(new Color(25, 60, 150));
        add(title, BorderLayout.NORTH);

        // Input panel
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        inputPanel.setBackground(new Color(245, 248, 255));
        add(inputPanel, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Input fields
        gbc.gridx = 0; gbc.gridy = 0; inputPanel.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1; titleField = new JTextField(); inputPanel.add(titleField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; inputPanel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1; categoryField = new JTextField(); inputPanel.add(categoryField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; inputPanel.add(new JLabel("Priority:"), gbc);
        gbc.gridx = 1; priorityCombo = new JComboBox<>(new String[]{"LOW", "MEDIUM", "HIGH"});
        inputPanel.add(priorityCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 3; inputPanel.add(new JLabel("Due Date:"), gbc);
        gbc.gridx = 1;
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        datePanel.setBackground(inputPanel.getBackground());
        yearCombo = new JComboBox<>();
        for (int y = LocalDate.now().getYear(); y <= LocalDate.now().getYear() + 3; y++) yearCombo.addItem(String.valueOf(y));
        monthCombo = new JComboBox<>();
        for (int m = 1; m <= 12; m++) monthCombo.addItem(String.format("%02d", m));
        dayCombo = new JComboBox<>();
        for (int d = 1; d <= 31; d++) dayCombo.addItem(String.format("%02d", d));
        datePanel.add(yearCombo); datePanel.add(monthCombo); datePanel.add(dayCombo);
        inputPanel.add(datePanel, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        inputPanel.add(new JLabel("Description:"), gbc);
        gbc.gridy = 5;
        descField = new JTextArea(5, 35);
        descField.setLineWrap(true);
        descField.setWrapStyleWord(true);
        descField.setBorder(new LineBorder(new Color(180, 180, 180), 1));
        inputPanel.add(new JScrollPane(descField), gbc);

        // Buttons
        gbc.gridy = 6; gbc.gridwidth = 2;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setBackground(inputPanel.getBackground());
        addBtn = createButton("Add Task", new Color(0, 153, 76));
        editBtn = createButton("Edit Task", new Color(0, 102, 204));
        deleteBtn = createButton("Delete Task", new Color(204, 0, 0));
        saveBtn = createButton("Save All", new Color(255, 140, 0));
        printBtn = createButton("Print Tasks", new Color(120, 120, 120));
        modeBtn = createButton("Toggle Dark/Light Mode", new Color(100, 100, 255));
        btnPanel.add(addBtn); btnPanel.add(editBtn); btnPanel.add(deleteBtn); btnPanel.add(saveBtn); btnPanel.add(printBtn); btnPanel.add(modeBtn);
        inputPanel.add(btnPanel, gbc);

        // Task table
        String[] columns = {"Title", "Description", "Category", "Priority", "Due Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        taskTable = new JTable(tableModel);
        taskTable.setRowHeight(30);
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        taskTable.setFillsViewportHeight(true);

        JTableHeader header = taskTable.getTableHeader();
        header.setBackground(new Color(25, 60, 150));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 16));

        taskTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (isSelected) c.setBackground(new Color(100, 149, 237));
                else {
                    c.setBackground(row % 2 == 0 ? new Color(245, 248, 255) : Color.WHITE);
                }
                if (column == 3) {
                    String pr = (String) table.getValueAt(row, 3);
                    if ("HIGH".equals(pr)) c.setForeground(Color.RED.brighter());
                    else if ("MEDIUM".equals(pr)) c.setForeground(new Color(255, 140, 0));
                    else c.setForeground(new Color(0, 153, 76));
                } else {
                    c.setForeground(Color.DARK_GRAY);
                }
                return c;
            }
        });

        JScrollPane tableScroll = new JScrollPane(taskTable);
        tableScroll.setPreferredSize(new Dimension(0, 300));
        add(tableScroll, BorderLayout.SOUTH);

        // Button actions
        addBtn.addActionListener(e -> addTask());
        editBtn.addActionListener(e -> editSelectedTask());
        deleteBtn.addActionListener(e -> deleteSelectedTask());
        saveBtn.addActionListener(e -> saveTasks());
        printBtn.addActionListener(e -> printTasks());
        modeBtn.addActionListener(e -> toggleMode());

        taskTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) openTaskWindow(taskTable.getSelectedRow());
            }
        });
    }

    private JButton createButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBorder(new RoundedBorder(10));
        return btn;
    }

    // Rounded border class
    class RoundedBorder extends LineBorder {
        private int radius;
        RoundedBorder(int radius) {
            super(Color.WHITE, 1, true);
            this.radius = radius;
        }
        public Insets getBorderInsets(Component c) {
            return new Insets(radius, radius, radius, radius);
        }
    }

    // Add/Edit/Delete/Save methods are same as before
    private void addTask() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter title!"); return; }
        tableModel.addRow(new Object[]{
                title,
                descField.getText(),
                categoryField.getText(),
                priorityCombo.getSelectedItem(),
                yearCombo.getSelectedItem() + "-" + monthCombo.getSelectedItem() + "-" + dayCombo.getSelectedItem()
        });
        clearFields();
    }

    private void editSelectedTask() {
        int row = taskTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select task!"); return; }
        tableModel.setValueAt(titleField.getText(), row, 0);
        tableModel.setValueAt(descField.getText(), row, 1);
        tableModel.setValueAt(categoryField.getText(), row, 2);
        tableModel.setValueAt(priorityCombo.getSelectedItem(), row, 3);
        tableModel.setValueAt(yearCombo.getSelectedItem() + "-" + monthCombo.getSelectedItem() + "-" + dayCombo.getSelectedItem(), row, 4);
    }

    private void deleteSelectedTask() {
        int row = taskTable.getSelectedRow();
        if (row != -1) tableModel.removeRow(row);
    }

    private void clearFields() {
        titleField.setText(""); descField.setText(""); categoryField.setText("");
        priorityCombo.setSelectedIndex(0); yearCombo.setSelectedIndex(0); monthCombo.setSelectedIndex(0); dayCombo.setSelectedIndex(0);
    }

    private void saveTasks() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(saveFile))) {
            List<Object[]> tasks = new ArrayList<>();
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                Object[] row = new Object[tableModel.getColumnCount()];
                for (int j = 0; j < tableModel.getColumnCount(); j++) row[j] = tableModel.getValueAt(i, j);
                tasks.add(row);
            }
            out.writeObject(tasks);
            JOptionPane.showMessageDialog(this, "Tasks saved!");
        } catch (IOException ex) { JOptionPane.showMessageDialog(this, "Save error: " + ex.getMessage()); }
    }

    private void loadTasks() {
        if (!saveFile.exists()) return;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(saveFile))) {
            List<Object[]> tasks = (List<Object[]>) in.readObject();
            for (Object[] row : tasks) tableModel.addRow(row);
        } catch (Exception ignored) {}
    }

    private void openTaskWindow(int row) {
        if (row == -1) return;
        JFrame taskWindow = new JFrame("Task Details");
        taskWindow.setSize(500, 500);
        taskWindow.setLocationRelativeTo(this);
        taskWindow.setLayout(new GridBagLayout());
        taskWindow.getContentPane().setBackground(new Color(245, 248, 255));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField titleF = new JTextField((String) tableModel.getValueAt(row, 0));
        JTextField categoryF = new JTextField((String) tableModel.getValueAt(row, 2));
        JComboBox<String> priorityF = new JComboBox<>(new String[]{"LOW", "MEDIUM", "HIGH"});
        priorityF.setSelectedItem(tableModel.getValueAt(row, 3));
        JTextField dueF = new JTextField((String) tableModel.getValueAt(row, 4));
        JTextArea descF = new JTextArea((String) tableModel.getValueAt(row, 1), 5, 20);
        descF.setLineWrap(true); descF.setWrapStyleWord(true);

        gbc.gridx = 0; gbc.gridy = 0; taskWindow.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1; taskWindow.add(titleF, gbc);
        gbc.gridx = 0; gbc.gridy = 1; taskWindow.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1; taskWindow.add(categoryF, gbc);
        gbc.gridx = 0; gbc.gridy = 2; taskWindow.add(new JLabel("Priority:"), gbc);
        gbc.gridx = 1; taskWindow.add(priorityF, gbc);
        gbc.gridx = 0; gbc.gridy = 3; taskWindow.add(new JLabel("Due Date:"), gbc);
        gbc.gridx = 1; taskWindow.add(dueF, gbc);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; taskWindow.add(new JLabel("Description:"), gbc);
        gbc.gridy = 5; taskWindow.add(new JScrollPane(descF), gbc);

        JButton updateBtn = new JButton("Update Task");
        updateBtn.setBackground(new Color(0, 102, 204)); updateBtn.setForeground(Color.WHITE);
        gbc.gridy = 6; taskWindow.add(updateBtn, gbc);
        updateBtn.addActionListener(e -> {
            tableModel.setValueAt(titleF.getText(), row, 0);
            tableModel.setValueAt(descF.getText(), row, 1);
            tableModel.setValueAt(categoryF.getText(), row, 2);
            tableModel.setValueAt(priorityF.getSelectedItem(), row, 3);
            tableModel.setValueAt(dueF.getText(), row, 4);
            taskWindow.dispose();
        });

        taskWindow.setVisible(true);
    }

    private void printTasks() {
        try { taskTable.print(); } catch (Exception e) { JOptionPane.showMessageDialog(this, "Print error: " + e.getMessage()); }
    }

    private void toggleMode() {
        darkMode = !darkMode;
        getContentPane().setBackground(darkMode ? new Color(45, 45, 45) : new Color(245, 248, 255));
        titleField.setBackground(darkMode ? new Color(70, 70, 70) : Color.WHITE);
        titleField.setForeground(darkMode ? Color.WHITE : Color.BLACK);
        categoryField.setBackground(darkMode ? new Color(70, 70, 70) : Color.WHITE);
        categoryField.setForeground(darkMode ? Color.WHITE : Color.BLACK);
        descField.setBackground(darkMode ? new Color(70, 70, 70) : Color.WHITE);
        descField.setForeground(darkMode ? Color.WHITE : Color.BLACK);
        taskTable.repaint();
    }
}
