import model.Student;
import model.SubjectGrade;
import repository.StudentRepository;
import util.StudentNotFoundException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.IOException;

public class Main extends JFrame {
    private static final Color BACKGROUND = new Color(245, 247, 250);
    private static final Color SURFACE = Color.WHITE;
    private static final Color BORDER = new Color(220, 226, 235);
    private static final Color TEXT = new Color(31, 41, 55);
    private static final Color MUTED_TEXT = new Color(107, 114, 128);
    private static final Color PRIMARY = new Color(37, 99, 235);
    private static final Color PRIMARY_DARK = new Color(29, 78, 216);
    private static final Color SECONDARY = new Color(243, 246, 250);

    private final StudentRepository repo = new StudentRepository();
    private final JTextField idField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField subjectField = new JTextField();
    private final JTextField gradeField = new JTextField();
    private final JTextField coefficientField = new JTextField();
    private final JTextField searchField = new JTextField();

    private final DefaultTableModel subjectTableModel = new DefaultTableModel(new Object[]{"Subject", "Grade", "Coefficient"}, 0);
    private final DefaultTableModel studentTableModel = new DefaultTableModel(new Object[]{"ID", "Name", "Subjects", "Average"}, 0);

    public Main() {
        setTitle("Student Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 650));
        setSize(1080, 700);
        setLocationRelativeTo(null);

        JPanel content = new JPanel(new BorderLayout(18, 18));
        content.setBackground(BACKGROUND);
        content.setBorder(new EmptyBorder(18, 22, 18, 22));
        setContentPane(content);

        content.add(createHeaderPanel(), BorderLayout.NORTH);
        content.add(createTablesPanel(), BorderLayout.CENTER);
        content.add(createActionsPanel(), BorderLayout.SOUTH);
        refreshStudentTable();
    }

    private JPanel createHeaderPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 14));
        wrapper.setOpaque(false);

        JLabel title = new JLabel("Student Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel("Manage students, subjects, coefficients, and weighted averages");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(MUTED_TEXT);

        JPanel titleGroup = new JPanel(new GridLayout(2, 1, 0, 2));
        titleGroup.setOpaque(false);
        titleGroup.add(title);
        titleGroup.add(subtitle);

        wrapper.add(titleGroup, BorderLayout.NORTH);
        wrapper.add(createStudentFormPanel(), BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel createStudentFormPanel() {
        JPanel panel = createCardPanel(new BorderLayout(14, 14), "Add Student");

        JPanel studentInfo = new JPanel(new GridLayout(1, 4, 10, 8));
        studentInfo.setOpaque(false);
        studentInfo.add(createLabel("Student ID"));
        studentInfo.add(idField);
        studentInfo.add(createLabel("Student Name"));
        studentInfo.add(nameField);

        JPanel subjectInfo = new JPanel(new GridLayout(1, 7, 10, 8));
        subjectInfo.setOpaque(false);
        subjectInfo.add(createLabel("Subject"));
        subjectInfo.add(subjectField);
        subjectInfo.add(createLabel("Grade"));
        subjectInfo.add(gradeField);
        subjectInfo.add(createLabel("Coefficient"));
        subjectInfo.add(coefficientField);

        JButton addSubjectButton = createPrimaryButton("Add Subject");
        addSubjectButton.addActionListener(e -> addSubject());
        subjectInfo.add(addSubjectButton);

        styleTextFields(idField, nameField, subjectField, gradeField, coefficientField, searchField);

        panel.add(studentInfo, BorderLayout.NORTH);
        panel.add(subjectInfo, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createTablesPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 18, 18));
        panel.setOpaque(false);

        JTable subjectTable = new JTable(subjectTableModel);
        JTable studentTable = new JTable(studentTableModel);
        styleTable(subjectTable);
        styleTable(studentTable);

        JScrollPane subjectScrollPane = new JScrollPane(subjectTable);
        styleScrollPane(subjectScrollPane, "Current Student Subjects");

        JScrollPane studentScrollPane = new JScrollPane(studentTable);
        styleScrollPane(studentScrollPane, "Students");

        panel.add(subjectScrollPane);
        panel.add(studentScrollPane);
        return panel;
    }

    private JPanel createActionsPanel() {
        JPanel panel = createCardPanel(new BorderLayout(14, 8), null);

        JPanel studentActions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        studentActions.setOpaque(false);
        JButton addStudentButton = createPrimaryButton("Add Student");
        JButton clearButton = createSecondaryButton("Clear Form");
        JButton saveButton = createSecondaryButton("Save to CSV");

        addStudentButton.addActionListener(e -> addStudent());
        clearButton.addActionListener(e -> clearForm());
        saveButton.addActionListener(e -> saveStudents());

        studentActions.add(addStudentButton);
        studentActions.add(clearButton);
        studentActions.add(saveButton);

        JPanel searchActions = new JPanel(new BorderLayout(8, 8));
        searchActions.setOpaque(false);
        JButton searchButton = createPrimaryButton("Find Student");
        searchButton.addActionListener(e -> findStudent());
        searchActions.add(createLabel("Search by ID"), BorderLayout.WEST);
        searchActions.add(searchField, BorderLayout.CENTER);
        searchActions.add(searchButton, BorderLayout.EAST);

        panel.add(studentActions, BorderLayout.WEST);
        panel.add(searchActions, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createCardPanel(LayoutManager layout, String title) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(SURFACE);

        if (title == null) {
            panel.setBorder(BorderFactory.createCompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(14, 16, 14, 16)));
        } else {
            panel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createTitledBorder(new LineBorder(BORDER, 1, true), title),
                    new EmptyBorder(8, 12, 12, 12)
            ));
        }

        return panel;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(MUTED_TEXT);
        return label;
    }

    private void styleTextFields(JTextField... fields) {
        for (JTextField field : fields) {
            field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            field.setForeground(TEXT);
            field.setBackground(Color.WHITE);
            field.setBorder(BorderFactory.createCompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(7, 9, 7, 9)));
        }
    }

    private JButton createPrimaryButton(String text) {
        JButton button = createBaseButton(text);
        button.setBackground(PRIMARY);
        button.setForeground(Color.WHITE);
        button.setBorder(new EmptyBorder(9, 14, 9, 14));
        button.addChangeListener(e -> button.setBackground(button.getModel().isRollover() ? PRIMARY_DARK : PRIMARY));
        return button;
    }

    private JButton createSecondaryButton(String text) {
        JButton button = createBaseButton(text);
        button.setBackground(SECONDARY);
        button.setForeground(TEXT);
        button.setBorder(new EmptyBorder(9, 14, 9, 14));
        return button;
    }

    private JButton createBaseButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void styleTable(JTable table) {
        table.setFillsViewportHeight(true);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(TEXT);
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(232, 236, 243));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setForeground(TEXT);
        header.setBackground(new Color(238, 242, 247));
        header.setBorder(new LineBorder(BORDER));
        header.setReorderingAllowed(false);
    }

    private void styleScrollPane(JScrollPane scrollPane, String title) {
        scrollPane.setBorder(BorderFactory.createTitledBorder(new LineBorder(BORDER, 1, true), title));
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBackground(Color.WHITE);
    }

    private void addSubject() {
        String subjectName = subjectField.getText().trim();

        if (subjectName.isEmpty()) {
            showError("Please enter the subject name.");
            return;
        }

        try {
            double grade = Double.parseDouble(gradeField.getText().trim());
            double coefficient = Double.parseDouble(coefficientField.getText().trim());

            if (grade < 0 || grade > 20) {
                showError("Grade must be between 0 and 20.");
                return;
            }

            if (coefficient <= 0) {
                showError("Coefficient must be greater than 0.");
                return;
            }

            subjectTableModel.addRow(new Object[]{subjectName, grade, coefficient});
            subjectField.setText("");
            gradeField.setText("");
            coefficientField.setText("");
            subjectField.requestFocus();
        } catch (NumberFormatException e) {
            showError("Grade and coefficient must be valid numbers.");
        }
    }

    private void addStudent() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();

        if (id.isEmpty() || name.isEmpty()) {
            showError("Please enter both student ID and name.");
            return;
        }

        if (subjectTableModel.getRowCount() == 0) {
            showError("Please add at least one subject.");
            return;
        }

        Student student = new Student(id, name);

        for (int i = 0; i < subjectTableModel.getRowCount(); i++) {
            String subjectName = subjectTableModel.getValueAt(i, 0).toString();
            double grade = Double.parseDouble(subjectTableModel.getValueAt(i, 1).toString());
            double coefficient = Double.parseDouble(subjectTableModel.getValueAt(i, 2).toString());
            student.addSubjectGrade(subjectName, grade, coefficient);
        }

        repo.add(student);
        refreshStudentTable();
        clearForm();
        JOptionPane.showMessageDialog(this, "Student added successfully.");
    }

    private void findStudent() {
        String searchId = searchField.getText().trim();

        if (searchId.isEmpty()) {
            showError("Please enter a student ID to search.");
            return;
        }

        try {
            Student student = repo.findById(searchId);
            JOptionPane.showMessageDialog(this, formatStudentDetails(student), "Student Found", JOptionPane.INFORMATION_MESSAGE);
        } catch (StudentNotFoundException e) {
            showError(e.getMessage());
        }
    }

    private void saveStudents() {
        try {
            repo.saveAllToDisk();
            JOptionPane.showMessageDialog(this, "Students saved to students.csv.");
        } catch (IOException e) {
            showError("Error saving file: " + e.getMessage());
        }
    }

    private void refreshStudentTable() {
        studentTableModel.setRowCount(0);

        for (Student student : repo.findAll()) {
            studentTableModel.addRow(new Object[]{
                    student.getId(),
                    student.getName(),
                    formatSubjects(student),
                    String.format("%.2f", student.getAverage())
            });
        }
    }

    private String formatSubjects(Student student) {
        StringBuilder builder = new StringBuilder();

        for (SubjectGrade subjectGrade : student.getSubjectGrades()) {
            if (builder.length() > 0) {
                builder.append("; ");
            }

            builder.append(subjectGrade.getSubjectName())
                    .append(": ")
                    .append(String.format("%.2f", subjectGrade.getGrade()))
                    .append(" x ")
                    .append(String.format("%.2f", subjectGrade.getCoefficient()));
        }

        return builder.toString();
    }

    private String formatStudentDetails(Student student) {
        StringBuilder builder = new StringBuilder();
        builder.append("ID: ").append(student.getId()).append("\n");
        builder.append("Name: ").append(student.getName()).append("\n\n");
        builder.append("Subjects:\n");

        for (SubjectGrade subjectGrade : student.getSubjectGrades()) {
            builder.append("- ")
                    .append(subjectGrade.getSubjectName())
                    .append(" | Grade: ")
                    .append(String.format("%.2f", subjectGrade.getGrade()))
                    .append(" | Coefficient: ")
                    .append(String.format("%.2f", subjectGrade.getCoefficient()))
                    .append("\n");
        }

        builder.append("\nAverage: ").append(String.format("%.2f", student.getAverage()));
        return builder.toString();
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        subjectField.setText("");
        gradeField.setText("");
        coefficientField.setText("");
        subjectTableModel.setRowCount(0);
        idField.requestFocus();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
