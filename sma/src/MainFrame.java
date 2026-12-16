import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.regex.Pattern;

public class MainFrame extends JFrame {

    private static final Color NAVY = new Color(27, 54, 93);
    private static final Color NAVY_SOFT = new Color(41, 76, 128);
    private static final Color BG_LIGHT = new Color(245, 247, 250);
    private static final Color SURFACE = Color.WHITE;
    private static final Color BORDER_GRAY = new Color(215, 222, 230);
    private static final Color BTN_SECONDARY = new Color(226, 232, 240);
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(71, 85, 105);

    private static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 24);
    private static final Font FONT_SUBTITLE = new Font("SansSerif", Font.PLAIN, 14);
    private static final Font FONT_LABEL = new Font("SansSerif", Font.BOLD, 13);
    private static final Font FONT_INPUT = new Font("SansSerif", Font.PLAIN, 14);
    private static final Font FONT_BTN = new Font("SansSerif", Font.BOLD, 13);

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{10,15}$");

    private final StudentDAO studentDAO = new StudentDAO();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private JLabel dashboardTotalLabel;
    private JTextField idField, nameField, rollNumberField, emailField, phoneField, searchField;
    private JComboBox<String> courseCombo, genderCombo;
    private JComboBox<Integer> semesterCombo;
    private JTable studentTable;
    private DefaultTableModel tableModel;

    public MainFrame() {
        setTitle("Student Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1040, 660);
        setMinimumSize(new Dimension(880, 560));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);

        contentPanel.setBackground(BG_LIGHT);
        contentPanel.add(createDashboardPage(), "DASHBOARD");
        contentPanel.add(createFormPage(), "FORM");
        contentPanel.add(createTablePage(), "TABLE");
        add(contentPanel, BorderLayout.CENTER);

        loadAllStudents();
        cardLayout.show(contentPanel, "DASHBOARD"); //cardLayout manager to show content panel
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(26, 16, 26, 16));

        JLabel title = new JLabel("SMS Portal");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(title);
        sidebar.add(Box.createVerticalStrut(30)); // adds 30 verical spacing

        JButton dashBtn = createSidebarButton("Dashboard");
        dashBtn.addActionListener(e -> {
            updateTotalCount();
            cardLayout.show(contentPanel, "DASHBOARD");
        });

        JButton addBtn = createSidebarButton("Add / Edit Student");
        addBtn.addActionListener(e -> cardLayout.show(contentPanel, "FORM"));

        JButton viewBtn = createSidebarButton("View Students");
        viewBtn.addActionListener(e -> {
            loadAllStudents();
            cardLayout.show(contentPanel, "TABLE");
        });

        sidebar.add(dashBtn);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(addBtn);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(viewBtn);
        sidebar.add(Box.createVerticalGlue());

        return sidebar;
    }

    private JPanel createDashboardPage() {
        JPanel page = new JPanel(new BorderLayout(0, 24));
        page.setBackground(BG_LIGHT);
        page.setBorder(new EmptyBorder(36, 40, 36, 40));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel heading = new JLabel("Student Management System");
        heading.setFont(FONT_TITLE);
        heading.setForeground(TEXT_DARK);

        JLabel sub = new JLabel("Manage student records stored in SQLite");
        sub.setFont(FONT_SUBTITLE);
        sub.setForeground(TEXT_MUTED);

        header.add(heading);
        header.add(Box.createVerticalStrut(6));
        header.add(sub);
        page.add(header, BorderLayout.NORTH);

        JPanel card = createCard(32);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(420, 220));

        JLabel statTitle = new JLabel("Total Registered Students");
        statTitle.setFont(FONT_SUBTITLE);
        statTitle.setForeground(TEXT_MUTED);
        statTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        dashboardTotalLabel = new JLabel("0");
        dashboardTotalLabel.setFont(new Font("SansSerif", Font.BOLD, 54));
        dashboardTotalLabel.setForeground(NAVY);
        dashboardTotalLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton addNewBtn = createButton("Add Student", true);
        addNewBtn.addActionListener(e -> {
            clearForm();
            cardLayout.show(contentPanel, "FORM");
        });

        JButton viewAllBtn = createButton("View Students", false);
        viewAllBtn.addActionListener(e -> {
            loadAllStudents();
            cardLayout.show(contentPanel, "TABLE");
        });

        actions.add(addNewBtn);
        actions.add(viewAllBtn);

        card.add(statTitle);
        card.add(Box.createVerticalStrut(8));
        card.add(dashboardTotalLabel);
        card.add(Box.createVerticalStrut(20));
        card.add(actions);

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wrapper.setOpaque(false);
        wrapper.add(card);
        page.add(wrapper, BorderLayout.CENTER);
        return page;
    }

    private JPanel createFormPage() {
        JPanel page = new JPanel(new BorderLayout(0, 20));
        page.setBackground(BG_LIGHT);
        page.setBorder(new EmptyBorder(30, 40, 30, 40));

        JLabel heading = new JLabel("Add / Edit Student");
        heading.setFont(FONT_TITLE);
        heading.setForeground(TEXT_DARK);
        page.add(heading, BorderLayout.NORTH);

        JPanel card = createCard(28);
        card.setLayout(new BorderLayout(0, 20));
        card.setPreferredSize(new Dimension(540, 460));

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(true);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 8, 7, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        idField = createTextField("Auto", false);
        nameField = createTextField("", true);
        rollNumberField = createTextField("", true);
        emailField = createTextField("", true);
        phoneField = createTextField("", true);

        courseCombo = new JComboBox<>(new String[]{"B.Tech CS", "B.Tech IT", "BCA", "MCA", "B.Sc CS", "BBA", "MBA"});
        courseCombo.setEditable(false);
        styleInput(courseCombo);

        semesterCombo = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5, 6, 7, 8});
        styleInput(semesterCombo);

        genderCombo = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        styleInput(genderCombo);

        addFormRow(fields, gbc, 0, "Student ID", idField);
        addFormRow(fields, gbc, 1, "Full Name *", nameField);
        addFormRow(fields, gbc, 2, "Roll Number *", rollNumberField);
        addFormRow(fields, gbc, 3, "Email *", emailField);
        addFormRow(fields, gbc, 4, "Phone Number *", phoneField);
        addFormRow(fields, gbc, 5, "Course", courseCombo);
        addFormRow(fields, gbc, 6, "Semester", semesterCombo);
        addFormRow(fields, gbc, 7, "Gender", genderCombo);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);

        JButton clearBtn = createButton("Clear", false);
        clearBtn.addActionListener(e -> clearForm());

        JButton updateBtn = createButton("Update", false);
        updateBtn.addActionListener(e -> handleUpdateStudent());

        JButton saveBtn = createButton("Save Student", true);
        saveBtn.addActionListener(e -> handleAddStudent());

        btnRow.add(clearBtn);
        btnRow.add(updateBtn);
        btnRow.add(saveBtn);

        card.add(fields, BorderLayout.CENTER);
        card.add(btnRow, BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wrapper.setOpaque(false);
        wrapper.add(card);
        page.add(wrapper, BorderLayout.CENTER);
        return page;
    }

    private JPanel createTablePage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(BG_LIGHT);
        page.setBorder(new EmptyBorder(30, 32, 30, 32));

        JLabel heading = new JLabel("View Students");
        heading.setFont(FONT_TITLE);
        heading.setForeground(TEXT_DARK);
        page.add(heading, BorderLayout.NORTH);

        JPanel card = createCard(20);
        card.setLayout(new BorderLayout(0, 14));

        // Search bar + action buttons (two clean rows so controls never overlap on smaller windows)
        JPanel topBar = new JPanel();
        topBar.setLayout(new BoxLayout(topBar, BoxLayout.Y_AXIS));
        topBar.setOpaque(false);

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);

        JLabel searchLbl = new JLabel("Search:");
        searchLbl.setFont(FONT_LABEL);
        searchLbl.setForeground(TEXT_DARK);

        searchField = createTextField("", true);
        searchField.addActionListener(e -> handleSearch());

        JPanel searchBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchBtns.setOpaque(false);

        JButton searchBtn = createButton("Search", true);
        searchBtn.addActionListener(e -> handleSearch());

        JButton clearSearchBtn = createButton("Clear", false);
        clearSearchBtn.addActionListener(e -> {
            searchField.setText("");
            loadAllStudents();
        });

        searchBtns.add(searchBtn);
        searchBtns.add(clearSearchBtn);

        searchRow.add(searchLbl, BorderLayout.WEST);
        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(searchBtns, BorderLayout.EAST);

        JPanel rowActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rowActions.setOpaque(false);

        JButton editBtn = createButton("Edit Selected", false);
        editBtn.addActionListener(e -> handleEditSelected());

        JButton deleteBtn = createButton("Delete Selected", false);
        deleteBtn.addActionListener(e -> handleDeleteSelected());

        rowActions.add(editBtn);
        rowActions.add(deleteBtn);

        topBar.add(searchRow);
        topBar.add(Box.createVerticalStrut(10));
        topBar.add(rowActions);

        String[] cols = {"ID", "Full Name", "Roll No", "Email", "Phone", "Course", "Sem", "Gender"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentTable = new JTable(tableModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.setRowHeight(30);
        studentTable.setFont(FONT_INPUT);
        studentTable.setForeground(TEXT_DARK);
        studentTable.getTableHeader().setFont(FONT_LABEL);
        studentTable.getTableHeader().setForeground(TEXT_DARK);

        card.add(topBar, BorderLayout.NORTH);
        card.add(new JScrollPane(studentTable), BorderLayout.CENTER);
        page.add(card, BorderLayout.CENTER);
        return page;
    }

    private void handleAddStudent() {
        if (!validateInput(-1)) {
            return;
        }
        if (studentDAO.addStudent(buildStudentFromForm(0))) {
            JOptionPane.showMessageDialog(this, "Student saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadAllStudents();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to save student.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUpdateStudent() {
        int id = parseSelectedId();
        if (id == -1) {
            JOptionPane.showMessageDialog(this, "Select a student from 'View Students' and click 'Edit Selected' first.",
                    "No Student Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validateInput(id)) {
            return;
        }
        if (studentDAO.updateStudent(buildStudentFromForm(id))) {
            JOptionPane.showMessageDialog(this, "Student updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadAllStudents();
            cardLayout.show(contentPanel, "TABLE");
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update student.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleEditSelected() {
        int row = studentTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a student row from the table first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        idField.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        nameField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        rollNumberField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        emailField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        phoneField.setText(String.valueOf(tableModel.getValueAt(row, 4)));
        courseCombo.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 5)));
        semesterCombo.setSelectedItem(Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 6))));
        genderCombo.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 7)));

        cardLayout.show(contentPanel, "FORM");
    }

    private void handleDeleteSelected() {
        int row = studentTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a student row from the table first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 0)));
        String name = String.valueOf(tableModel.getValueAt(row, 1));

        int confirm = JOptionPane.showConfirmDialog(
                this, "Are you sure you want to delete '" + name + "' (ID: " + id + ")?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION && studentDAO.deleteStudent(id)) {
            JOptionPane.showMessageDialog(this, "Student deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
            loadAllStudents();
        }
    }

    private void handleSearch() {
        String keyword = searchField.getText().trim();
        populateTable(keyword.isEmpty() ? studentDAO.getAllStudents() : studentDAO.searchStudents(keyword));
    }

    private void loadAllStudents() {
        populateTable(studentDAO.getAllStudents());
        updateTotalCount();
    }

    private void populateTable(List<Student> students) {
        tableModel.setRowCount(0);
        for (Student s : students) {
            tableModel.addRow(new Object[]{
                    s.getId(), s.getName(), s.getRollNumber(), s.getEmail(),
                    s.getPhone(), s.getCourse(), s.getSemester(), s.getGender()
            });
        }
    }

    private boolean validateInput(int excludeId) {
        String name = nameField.getText().trim();
        String roll = rollNumberField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        if (name.isEmpty()) {
            return showError("Full Name cannot be empty.", nameField);
        }
        if (roll.isEmpty()) {
            return showError("Roll Number cannot be empty.", rollNumberField);
        }
        if (studentDAO.isRollNumberExists(roll, excludeId)) {
            return showError("Roll Number '" + roll + "' already exists.", rollNumberField);
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            return showError("Please enter a valid Email address.", emailField);
        }
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            return showError("Phone Number must contain 10 to 15 digits.", phoneField);
        }
        return true;
    }

    private boolean showError(String msg, Component target) {
        JOptionPane.showMessageDialog(this, msg, "Validation Error", JOptionPane.ERROR_MESSAGE);
        target.requestFocusInWindow();
        return false;
    }

    private Student buildStudentFromForm(int id) {
        String course = courseCombo.getSelectedItem() != null
                ? courseCombo.getSelectedItem().toString().trim() : "";
        return new Student(
                id, nameField.getText().trim(), rollNumberField.getText().trim(),
                emailField.getText().trim(), phoneField.getText().trim(),
                course, (Integer) semesterCombo.getSelectedItem(),
                String.valueOf(genderCombo.getSelectedItem())
        );
    }

    private int parseSelectedId() {
        String text = idField.getText().trim();
        if (text.isEmpty() || text.equalsIgnoreCase("Auto")) {
            return -1;
        }
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void clearForm() {
        idField.setText("Auto");
        nameField.setText("");
        rollNumberField.setText("");
        emailField.setText("");
        phoneField.setText("");
        courseCombo.setSelectedIndex(0);
        semesterCombo.setSelectedIndex(0);
        genderCombo.setSelectedIndex(0);
    }

    private void updateTotalCount() {
        dashboardTotalLabel.setText(String.valueOf(studentDAO.getTotalStudentCount()));
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component input) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_DARK);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(input, gbc);
    }

    private JTextField createTextField(String text, boolean editable) {
        JTextField field = new JTextField(text);
        field.setEditable(editable);
        field.setBackground(editable ? SURFACE : BG_LIGHT);
        styleInput(field);
        return field;
    }

    private void styleInput(Component comp) {
        comp.setFont(FONT_INPUT);
        comp.setForeground(TEXT_DARK);
        comp.setPreferredSize(new Dimension(260, 34));
    }

    private JPanel createCard(int padding) {
        JPanel card = new JPanel();
        card.setBackground(SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY),
                new EmptyBorder(padding, padding, padding, padding)
        ));
        return card;
    }

    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setBackground(NAVY_SOFT);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BTN);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    private JButton createButton(String text, boolean primary) {
        JButton btn = new JButton(text);
        btn.setBackground(primary ? NAVY : BTN_SECONDARY);
        btn.setForeground(primary ? Color.WHITE : TEXT_DARK);
        btn.setFont(FONT_BTN);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setBorder(new EmptyBorder(9, 16, 9, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
