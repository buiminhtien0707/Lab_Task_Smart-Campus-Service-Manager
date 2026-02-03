import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.io.*;
import java.util.List;

public class StudentManager extends JFrame {
    // Data Collections
gi    private ArrayList<Student> studentList = new ArrayList<>();
    private Set<String> courseSet = new HashSet<>();
    private Map<String, Student> studentMap = new HashMap<>();

    // GUI Components
    private JTextField txtId, txtName, txtProgram, txtCourse, txtService;
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JTextArea courseArea;
    private JTabbedPane tabbedPane;

    public StudentManager() {
        // Set System Look and Feel for better UI
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        setTitle("Smart Campus Service Manager");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen

        // Main Container with padding
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        setContentPane(mainPanel);

        // --- Input Panel (North) ---
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Student Registration Form"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10); // Padding around components
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 1
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        inputPanel.add(new JLabel("Student ID:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtId = new JTextField();
        inputPanel.add(txtId, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        inputPanel.add(new JLabel("Student Name:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0;
        txtName = new JTextField();
        inputPanel.add(txtName, gbc);

        // Row 2
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        inputPanel.add(new JLabel("Program:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtProgram = new JTextField();
        inputPanel.add(txtProgram, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        inputPanel.add(new JLabel("Course Name:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0;
        txtCourse = new JTextField();
        inputPanel.add(txtCourse, gbc);

        // Row 3
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        inputPanel.add(new JLabel("Service Type:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        gbc.gridwidth = 3; // Span across
        txtService = new JTextField();
        inputPanel.add(txtService, gbc);

        add(inputPanel, BorderLayout.NORTH);

        // --- Center Panel (Tabs for Table and Course List) ---
        tabbedPane = new JTabbedPane();

        // Tab 1: Student Table
        String[] columnNames = {"Student ID", "Name", "Program", "Course", "Service Type"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };
        studentTable = new JTable(tableModel);
        studentTable.setFillsViewportHeight(true);
        studentTable.setRowHeight(25);
        studentTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        JScrollPane tableScroll = new JScrollPane(studentTable);
        tabbedPane.addTab("Student Records", tableScroll);

        // Tab 2: Course List
        courseArea = new JTextArea();
        courseArea.setEditable(false);
        courseArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        courseArea.setMargin(new Insets(10, 10, 10, 10));
        JScrollPane courseScroll = new JScrollPane(courseArea);
        tabbedPane.addTab("Unique Courses", courseScroll);

        add(tabbedPane, BorderLayout.CENTER);

        // --- Button Panel (South) ---
        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 5, 5)); 

        JPanel crudPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        JButton btnAdd = createStyledButton("Add Record");
        JButton btnSearch = createStyledButton("Search");
        JButton btnClear = createStyledButton("Clear Form");
        crudPanel.add(btnAdd);
        crudPanel.add(btnSearch);
        crudPanel.add(btnClear);

        JPanel filePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        JButton btnView = createStyledButton("View Records");
        JButton btnSave = createStyledButton("Save to CSV");
        JButton btnLoad = createStyledButton("Load from CSV");
        filePanel.add(btnView);
        filePanel.add(btnSave);
        filePanel.add(btnLoad);

        buttonPanel.add(crudPanel);
        buttonPanel.add(filePanel);

        add(buttonPanel, BorderLayout.SOUTH);

        // Action Listeners
        btnAdd.addActionListener(e -> addRecord());
        btnView.addActionListener(e -> updateViews());
        btnSearch.addActionListener(e -> searchRecord());
        btnSave.addActionListener(e -> saveToCSV());
        btnLoad.addActionListener(e -> loadFromCSV());
        btnClear.addActionListener(e -> clearForm());
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setPreferredSize(new Dimension(140, 35));
        btn.setFocusPainted(false);
        return btn;
    }

    private void addRecord() {
        String id = txtId.getText().trim();
        String name = txtName.getText().trim();
        String program = txtProgram.getText().trim();
        String course = txtCourse.getText().trim();
        String service = txtService.getText().trim();

        if (id.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID and Name are required!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (studentMap.containsKey(id)) {
            JOptionPane.showMessageDialog(this, "Student ID already exists!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Student student = new Student(id, name, program, course, service);
        
        // Add to collections
        studentList.add(student);
        courseSet.add(course);
        studentMap.put(id, student);

        // Update UI
        updateViews();
        JOptionPane.showMessageDialog(this, "Record Added Successfully!");
        clearForm();
    }

    private void updateViews() {
        // Update Table
        tableModel.setRowCount(0); // Clear table
        for (Student s : studentList) {
            tableModel.addRow(new Object[]{s.getId(), s.getName(), s.getProgram(), s.getCourse(), s.getServiceType()});
        }

        // Update Course List
        StringBuilder sb = new StringBuilder();
        sb.append("Unique Courses Offered:\n");
        sb.append("-----------------------\n");
        for (String c : courseSet) {
            sb.append("• ").append(c).append("\n");
        }
        courseArea.setText(sb.toString());
        
        // Switch to records tab
        tabbedPane.setSelectedIndex(0);
    }

    private void searchRecord() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Student ID to search.", "Search", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (studentMap.containsKey(id)) {
            Student s = studentMap.get(id);
            txtName.setText(s.getName());
            txtProgram.setText(s.getProgram());
            txtCourse.setText(s.getCourse());
            txtService.setText(s.getServiceType());
            
            // Highlight in table
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                if (tableModel.getValueAt(i, 0).equals(id)) {
                    studentTable.setRowSelectionInterval(i, i);
                    studentTable.scrollRectToVisible(studentTable.getCellRect(i, 0, true));
                    break;
                }
            }
            JOptionPane.showMessageDialog(this, "Record Found for ID: " + id);
        } else {
            JOptionPane.showMessageDialog(this, "Student not found!", "Search Result", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void saveToCSV() {
        try (PrintWriter writer = new PrintWriter(new File("students.csv"))) {
            writer.println("StudentID,Name,Program,Course,ServiceType");
            for (Student s : studentList) {
                writer.printf("%s,%s,%s,%s,%s%n", s.getId(), s.getName(), s.getProgram(), s.getCourse(), s.getServiceType());
            }
            JOptionPane.showMessageDialog(this, "Data saved to students.csv");
        } catch (FileNotFoundException e) {
            JOptionPane.showMessageDialog(this, "Error saving file: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadFromCSV() {
        File file = new File("students.csv");
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "No CSV file found!", "Load Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Scanner scanner = new Scanner(file)) {
            // Clear current data
            studentList.clear();
            courseSet.clear();
            studentMap.clear();
            
            if (scanner.hasNextLine()) scanner.nextLine(); // Skip header

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(",");
                if (parts.length == 5) {
                    Student s = new Student(parts[0], parts[1], parts[2], parts[3], parts[4]);
                    studentList.add(s);
                    courseSet.add(s.getCourse());
                    studentMap.put(s.getId(), s);
                }
            }
            updateViews();
            JOptionPane.showMessageDialog(this, "Data loaded successfully!");
        } catch (FileNotFoundException e) {
            JOptionPane.showMessageDialog(this, "Error loading file: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtName.setText("");
        txtProgram.setText("");
        txtCourse.setText("");
        txtService.setText("");
        studentTable.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new StudentManager().setVisible(true);
        });
    }
}