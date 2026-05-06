import model.Student;
import model.SubjectGrade;
import repository.StudentRepository;
import util.StudentNotFoundException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class Main extends JFrame {
    private static final Color BACKGROUND = new Color(245, 247, 250);
    private static final Color SURFACE = Color.WHITE;
    private static final Color BORDER = new Color(220, 226, 235);
    private static final Color TEXT = new Color(31, 41, 55);
    private static final Color MUTED_TEXT = new Color(107, 114, 128);
    private static final Color PRIMARY = new Color(37, 99, 235);
    private static final Color PRIMARY_DARK = new Color(29, 78, 216);
    private static final Color DANGER = new Color(190, 18, 60);
    private static final Color PASS_BG = new Color(220, 252, 231);
    private static final Color PASS_TEXT = new Color(22, 101, 52);
    private static final Color FAIL_BG = new Color(254, 226, 226);
    private static final Color FAIL_TEXT = new Color(153, 27, 27);
    private static final Color SECONDARY = new Color(243, 246, 250);

    private final StudentRepository repo = new StudentRepository();
    private final JTextField idField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField subjectField = new JTextField();
    private final JTextField gradeField = new JTextField();
    private final JTextField coefficientField = new JTextField();
    private final JTextField searchField = new JTextField();
    private final JComboBox<String> searchModeCombo = new JComboBox<>(new String[]{
            "ID", "Name", "Average >=", "Average <=", "Passed", "Failed"
    });
    private final JTextArea resultArea = new JTextArea();

    private final DefaultTableModel subjectTableModel = new ReadOnlyTableModel(new Object[]{"Subject", "Grade", "Coefficient"}, 0);
    private final DefaultTableModel studentTableModel = new ReadOnlyTableModel(new Object[]{"ID", "Name", "Subjects", "Average", "Status"}, 0);
    private final JTable subjectTable = new JTable(subjectTableModel);
    private final JTable studentTable = new JTable(studentTableModel);
    private final JButton addOrUpdateButton = createPrimaryButton("Add Student");
    private final JLabel totalStudentsValue = createStatValueLabel();
    private final JLabel classAverageValue = createStatValueLabel();
    private final JLabel bestAverageValue = createStatValueLabel();
    private final JLabel lowestAverageValue = createStatValueLabel();
    private final JLabel passRateValue = createStatValueLabel();

    private String editingStudentId;

    public Main() {
        setTitle("Student Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 720));
        setSize(1180, 760);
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

        JLabel subtitle = new JLabel("Manage students, subjects, coefficients, weighted averages, and pass/fail status");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(MUTED_TEXT);

        JPanel titleGroup = new JPanel(new GridLayout(2, 1, 0, 2));
        titleGroup.setOpaque(false);
        titleGroup.add(title);
        titleGroup.add(subtitle);

        JPanel topSection = new JPanel(new BorderLayout(0, 12));
        topSection.setOpaque(false);
        topSection.add(titleGroup, BorderLayout.NORTH);
        topSection.add(createStatsPanel(), BorderLayout.CENTER);

        wrapper.add(topSection, BorderLayout.NORTH);
        wrapper.add(createStudentFormPanel(), BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 5, 10, 0));
        panel.setOpaque(false);
        panel.add(createStatCard("Students", totalStudentsValue));
        panel.add(createStatCard("Class Average", classAverageValue));
        panel.add(createStatCard("Best Average", bestAverageValue));
        panel.add(createStatCard("Lowest Average", lowestAverageValue));
        panel.add(createStatCard("Pass Rate", passRateValue));
        return panel;
    }

    private JPanel createStatCard(String label, JLabel valueLabel) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 4));
        card.setBackground(SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(10, 12, 10, 12)));

        JLabel title = createLabel(label);
        card.add(title);
        card.add(valueLabel);
        return card;
    }

    private JLabel createStatValueLabel() {
        JLabel label = new JLabel("-");
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label.setForeground(TEXT);
        return label;
    }

    private JPanel createStudentFormPanel() {
        JPanel panel = createCardPanel(new BorderLayout(14, 14), "Student Form");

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

        styleTable(subjectTable);
        styleTable(studentTable);
        studentTable.setDefaultRenderer(Object.class, new StudentStatusRenderer());
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedStudentDetails();
            }
        });

        JScrollPane subjectScrollPane = new JScrollPane(subjectTable);
        styleScrollPane(subjectScrollPane, "Current Student Subjects");

        JPanel rightPanel = new JPanel(new GridLayout(2, 1, 0, 14));
        rightPanel.setOpaque(false);

        JScrollPane studentScrollPane = new JScrollPane(studentTable);
        styleScrollPane(studentScrollPane, "Students");

        resultArea.setEditable(false);
        resultArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        resultArea.setForeground(TEXT);
        resultArea.setBackground(Color.WHITE);
        resultArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        JScrollPane resultScrollPane = new JScrollPane(resultArea);
        styleScrollPane(resultScrollPane, "Search Result / Details");

        rightPanel.add(studentScrollPane);
        rightPanel.add(resultScrollPane);

        panel.add(subjectScrollPane);
        panel.add(rightPanel);
        return panel;
    }

    private JPanel createActionsPanel() {
        JPanel panel = createCardPanel(new BorderLayout(14, 8), null);

        JPanel studentActions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        studentActions.setOpaque(false);

        JButton editButton = createSecondaryButton("Edit Selected");
        JButton deleteStudentButton = createDangerButton("Delete Student");
        JButton deleteSubjectButton = createSecondaryButton("Delete Subject");
        JButton clearButton = createSecondaryButton("Clear Form");
        JButton saveButton = createSecondaryButton("Save to CSV");

        addOrUpdateButton.addActionListener(e -> addOrUpdateStudent());
        editButton.addActionListener(e -> editSelectedStudent());
        deleteStudentButton.addActionListener(e -> deleteSelectedStudent());
        deleteSubjectButton.addActionListener(e -> deleteSelectedSubject());
        clearButton.addActionListener(e -> clearForm());
        saveButton.addActionListener(e -> saveStudents(true));

        studentActions.add(addOrUpdateButton);
        studentActions.add(editButton);
        studentActions.add(deleteStudentButton);
        studentActions.add(deleteSubjectButton);
        studentActions.add(clearButton);
        studentActions.add(saveButton);

        JPanel searchActions = new JPanel(new BorderLayout(8, 8));
        searchActions.setOpaque(false);
        JButton searchButton = createPrimaryButton("Search");
        JButton clearSearchButton = createSecondaryButton("Show All");
        searchButton.addActionListener(e -> searchStudents());
        clearSearchButton.addActionListener(e -> showAllStudents());

        JPanel searchControls = new JPanel(new BorderLayout(8, 8));
        searchControls.setOpaque(false);
        searchModeCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchControls.add(searchModeCombo, BorderLayout.WEST);
        searchControls.add(searchField, BorderLayout.CENTER);

        JPanel searchButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchButtons.setOpaque(false);
        searchButtons.add(searchButton);
        searchButtons.add(clearSearchButton);

        searchActions.add(createLabel("Search"), BorderLayout.WEST);
        searchActions.add(searchControls, BorderLayout.CENTER);
        searchActions.add(searchButtons, BorderLayout.EAST);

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

    private JButton createDangerButton(String text) {
        JButton button = createBaseButton(text);
        button.setBackground(DANGER);
        button.setForeground(Color.WHITE);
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

    private void deleteSelectedSubject() {
        int row = subjectTable.getSelectedRow();

        if (row < 0) {
            showError("Please select a subject to delete.");
            return;
        }

        subjectTableModel.removeRow(row);
    }

    private void addOrUpdateStudent() {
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

        boolean editing = editingStudentId != null;
        boolean sameId = editing && normalizeId(editingStudentId).equals(normalizeId(id));

        if (repo.existsById(id) && !sameId && !confirmReplace(id)) {
            return;
        }

        Student student = buildStudentFromForm(id, name);

        if (editing && !sameId) {
            repo.remove(editingStudentId);
        }

        repo.add(student);
        autoSaveStudents();
        refreshStudentTable();
        clearForm();
        resultArea.setText("Saved automatically.\n\n" + formatStudentDetails(student));
    }

    private Student buildStudentFromForm(String id, String name) {
        Student student = new Student(id, name);

        for (int i = 0; i < subjectTableModel.getRowCount(); i++) {
            String subjectName = subjectTableModel.getValueAt(i, 0).toString();
            double grade = Double.parseDouble(subjectTableModel.getValueAt(i, 1).toString());
            double coefficient = Double.parseDouble(subjectTableModel.getValueAt(i, 2).toString());
            student.addSubjectGrade(subjectName, grade, coefficient);
        }

        return student;
    }

    private boolean confirmReplace(String id) {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "A student with ID '" + id + "' already exists. Replace this student?",
                "Replace Student",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        return choice == JOptionPane.YES_OPTION;
    }

    private void editSelectedStudent() {
        Student student = getSelectedStudent();

        if (student == null) {
            showError("Please select a student to edit.");
            return;
        }

        editingStudentId = student.getId();
        idField.setText(student.getId());
        nameField.setText(student.getName());
        subjectTableModel.setRowCount(0);

        for (SubjectGrade subjectGrade : student.getSubjectGrades()) {
            subjectTableModel.addRow(new Object[]{
                    subjectGrade.getSubjectName(),
                    subjectGrade.getGrade(),
                    subjectGrade.getCoefficient()
            });
        }

        addOrUpdateButton.setText("Update Student");
        resultArea.setText(formatStudentDetails(student));
    }

    private void deleteSelectedStudent() {
        Student student = getSelectedStudent();

        if (student == null) {
            showError("Please select a student to delete.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete student '" + student.getName() + "'?",
                "Delete Student",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        repo.remove(student.getId());
        autoSaveStudents();
        refreshStudentTable();
        clearForm();
        resultArea.setText("Student deleted and saved automatically.");
    }

    private Student getSelectedStudent() {
        int row = studentTable.getSelectedRow();

        if (row < 0) {
            return null;
        }

        String id = studentTableModel.getValueAt(row, 0).toString();

        try {
            return repo.findById(id);
        } catch (StudentNotFoundException e) {
            return null;
        }
    }

    private void showSelectedStudentDetails() {
        Student student = getSelectedStudent();

        if (student != null) {
            resultArea.setText(formatStudentDetails(student));
        }
    }

    private void searchStudents() {
        String mode = searchModeCombo.getSelectedItem().toString();
        String query = searchField.getText().trim();
        List<Student> matches = new ArrayList<>();

        try {
            for (Student student : repo.findAll()) {
                if (matchesSearch(student, mode, query)) {
                    matches.add(student);
                }
            }
        } catch (NumberFormatException e) {
            showError("Please enter a valid average number.");
            return;
        }

        refreshStudentTable(matches);
        resultArea.setText(formatSearchResults(matches));
    }

    private boolean matchesSearch(Student student, String mode, String query) {
        switch (mode) {
            case "ID":
                return student.getId().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT));
            case "Name":
                return student.getName().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT));
            case "Average >=":
                return student.getAverage() >= Double.parseDouble(query);
            case "Average <=":
                return student.getAverage() <= Double.parseDouble(query);
            case "Passed":
                return isPassed(student);
            case "Failed":
                return !isPassed(student);
            default:
                return false;
        }
    }

    private void showAllStudents() {
        searchField.setText("");
        refreshStudentTable();
        resultArea.setText("Showing all students.");
    }

    private void saveStudents(boolean showSuccessMessage) {
        try {
            repo.saveAllToDisk();

            if (showSuccessMessage) {
                JOptionPane.showMessageDialog(this, "Students saved to students.csv.");
            }
        } catch (IOException e) {
            showError("Error saving file: " + e.getMessage());
        }
    }

    private void autoSaveStudents() {
        saveStudents(false);
    }

    private void refreshStudentTable() {
        updateStats();
        refreshStudentTable(repo.findAll());
    }

    private void refreshStudentTable(List<Student> students) {
        studentTableModel.setRowCount(0);
        students.sort(Comparator.comparing(Student::getId));

        for (Student student : students) {
            studentTableModel.addRow(new Object[]{
                    student.getId(),
                    student.getName(),
                    formatSubjects(student),
                    String.format("%.2f", student.getAverage()),
                    getStatus(student)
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
        builder.append("Name: ").append(student.getName()).append("\n");
        builder.append("Average: ").append(String.format("%.2f", student.getAverage())).append("\n");
        builder.append("Status: ").append(getStatus(student)).append("\n\n");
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

        return builder.toString();
    }

    private String formatSearchResults(List<Student> students) {
        if (students.isEmpty()) {
            return "No students matched your search.";
        }

        StringBuilder builder = new StringBuilder();
        builder.append(students.size()).append(" student(s) found:\n\n");

        for (Student student : students) {
            builder.append(formatStudentDetails(student)).append("\n");
        }

        return builder.toString();
    }

    private boolean isPassed(Student student) {
        return student.getAverage() >= 10.0;
    }

    private void updateStats() {
        List<Student> students = repo.findAll();

        if (students.isEmpty()) {
            totalStudentsValue.setText("0");
            classAverageValue.setText("-");
            bestAverageValue.setText("-");
            lowestAverageValue.setText("-");
            passRateValue.setText("-");
            return;
        }

        int total = students.size();
        double classAverage = students.stream()
                .mapToDouble(Student::getAverage)
                .average()
                .orElse(0.0);
        double bestAverage = students.stream()
                .mapToDouble(Student::getAverage)
                .max()
                .orElse(0.0);
        double lowestAverage = students.stream()
                .mapToDouble(Student::getAverage)
                .min()
                .orElse(0.0);
        long passedCount = students.stream()
                .filter(this::isPassed)
                .count();

        totalStudentsValue.setText(String.valueOf(total));
        classAverageValue.setText(String.format("%.2f", classAverage));
        bestAverageValue.setText(String.format("%.2f", bestAverage));
        lowestAverageValue.setText(String.format("%.2f", lowestAverage));
        passRateValue.setText(String.format("%.0f%%", passedCount * 100.0 / total));
    }

    private String getStatus(Student student) {
        return isPassed(student) ? "Passed" : "Failed";
    }

    private String normalizeId(String id) {
        return id.trim().toLowerCase(Locale.ROOT);
    }

    private void clearForm() {
        editingStudentId = null;
        idField.setText("");
        nameField.setText("");
        subjectField.setText("");
        gradeField.setText("");
        coefficientField.setText("");
        subjectTableModel.setRowCount(0);
        addOrUpdateButton.setText("Add Student");
        idField.requestFocus();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }

    private static class ReadOnlyTableModel extends DefaultTableModel {
        private ReadOnlyTableModel(Object[] columnNames, int rowCount) {
            super(columnNames, rowCount);
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    }

    private static class StudentStatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            if (isSelected) {
                return component;
            }

            String status = table.getValueAt(row, 4).toString();
            boolean passed = "Passed".equals(status);

            if (column == 3 || column == 4) {
                component.setBackground(passed ? PASS_BG : FAIL_BG);
                component.setForeground(passed ? PASS_TEXT : FAIL_TEXT);
                component.setFont(component.getFont().deriveFont(Font.BOLD));
            } else {
                component.setBackground(Color.WHITE);
                component.setForeground(TEXT);
                component.setFont(component.getFont().deriveFont(Font.PLAIN));
            }

            return component;
        }
    }
}
