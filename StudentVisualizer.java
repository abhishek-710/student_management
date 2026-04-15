import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.sql.*;

public class StudentVisualizer extends JFrame {

    CardLayout layout = new CardLayout();
    JPanel container = new JPanel(layout);

    JTextField loginUserField, signupUserField;
    JPasswordField loginPassField, signupPassField;

    JTextField studentNameField, studentMarksField;

    JTable studentTable;
    DefaultTableModel tableModel;

    JTabbedPane dashboardTabs;
    JLabel welcomeLabel;

    final String DB_URL = "my connection string";
    final String DB_USER = "username";
    final String DB_PASS = "password";

    public StudentVisualizer() {
        setTitle("Student Dashboard");
        setSize(900, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        container.add(createLoginPanel(), "login");
        container.add(createSignupPanel(), "signup");
        container.add(createDashboardPanel(), "dashboard");

        add(container);
        layout.show(container, "login");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Driver error");
        }
    }

    JPanel createFormPanel(
            String title,
            String label1, JTextField field1,
            String label2, JTextField field2,
            String btn1Text, ActionListener btn1Action,
            String btn2Text, ActionListener btn2Action
    ) {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(new Color(240, 242, 245));

        JPanel card = new JPanel(new GridBagLayout());
        card.setPreferredSize(new Dimension(380, 320));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(30, 30, 30, 30));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 10, 10, 10);
        g.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        card.add(titleLabel, g);

        g.gridwidth = 1;

        g.gridx = 0; g.gridy = 1;
        card.add(new JLabel(label1), g);

        styleTextField(field1);
        g.gridx = 1;
        card.add(field1, g);

        g.gridx = 0; g.gridy = 2;
        card.add(new JLabel(label2), g);

        styleTextField(field2);
        g.gridx = 1;
        card.add(field2, g);

        JButton btn1 = new JButton(btn1Text);
        styleButton(btn1);
        btn1.addActionListener(btn1Action);

        JButton btn2 = new JButton(btn2Text);
        styleButton(btn2);
        btn2.addActionListener(btn2Action);

        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(Color.WHITE);
        btnPanel.add(btn1);
        btnPanel.add(btn2);

        g.gridx = 0; g.gridy = 3; g.gridwidth = 2;
        card.add(btnPanel, g);

        outer.add(card);
        return outer;
    }

    JPanel createLoginPanel() {
        loginUserField = new JTextField();
        loginPassField = new JPasswordField();

        return createFormPanel(
                "Login",
                "Username", loginUserField,
                "Password", loginPassField,
                "Login", e -> login(),
                "Signup", e -> layout.show(container, "signup")
        );
    }

    JPanel createSignupPanel() {
        signupUserField = new JTextField();
        signupPassField = new JPasswordField();

        return createFormPanel(
                "Signup",
                "Username", signupUserField,
                "Password", signupPassField,
                "Signup", e -> signup(),
                "Login", e -> layout.show(container, "login")
        );
    }

    JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        welcomeLabel = new JLabel("", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        panel.add(welcomeLabel, BorderLayout.NORTH);

        dashboardTabs = new JTabbedPane();

        initAddStudentTab();
        initTableTab();

        panel.add(dashboardTabs);
        return panel;
    }

    void initAddStudentTab() {
        studentNameField = new JTextField();
        studentMarksField = new JTextField();

        JPanel panel = createFormPanel(
                "Add Student",
                "Name", studentNameField,
                "Marks", studentMarksField,
                "Add", e -> addStudent(),
                "Show Students", e -> dashboardTabs.setSelectedIndex(1)
        );

        dashboardTabs.add("Add Student", panel);
    }

    void initTableTab() {
        tableModel = new DefaultTableModel(new Object[]{"ID", "Name", "Marks"}, 0) {
            public boolean isCellEditable(int row, int col) {
                return col == 1 || col == 2;
            }

            public void setValueAt(Object value, int row, int col) {
                super.setValueAt(value, row, col);
                updateStudentInDB(row);
            }
        };

        studentTable = new JTable(tableModel);

        JScrollPane scroll = new JScrollPane(studentTable);

        JButton deleteBtn = new JButton("Delete");
        styleButton(deleteBtn);
        deleteBtn.addActionListener(e -> deleteStudent());

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(deleteBtn, BorderLayout.SOUTH);

        dashboardTabs.add("Students", panel);
    }

    void login() {
        try(Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)){
            PreparedStatement ps = con.prepareStatement("SELECT * FROM users WHERE username=? AND password=?");
            ps.setString(1, loginUserField.getText());
            ps.setString(2, new String(loginPassField.getPassword()));

            ResultSet rs = ps.executeQuery();

            if(rs.next()){
                welcomeLabel.setText("Welcome " + loginUserField.getText());
                layout.show(container, "dashboard");
                loadTableData();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials");
            }
        } catch(Exception e){
            e.printStackTrace();
        }
    }

    void signup() {
        try(Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)){
            PreparedStatement ps = con.prepareStatement("INSERT INTO users VALUES (?,?)");
            ps.setString(1, signupUserField.getText());
            ps.setString(2, new String(signupPassField.getPassword()));
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Signup success");
            layout.show(container, "login");
        } catch(Exception e){
            e.printStackTrace();
        }
    }

    void addStudent() {
        try(Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)){
            PreparedStatement ps = con.prepareStatement("INSERT INTO students(name,marks) VALUES (?,?)");
            ps.setString(1, studentNameField.getText());
            ps.setInt(2, Integer.parseInt(studentMarksField.getText()));
            ps.executeUpdate();

            studentNameField.setText("");
            studentMarksField.setText("");

            loadTableData();
        } catch(Exception e){
            e.printStackTrace();
        }
    }

    void loadTableData() {
        tableModel.setRowCount(0);
        try(Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)){
            ResultSet rs = con.createStatement().executeQuery("SELECT * FROM students");

            while(rs.next()){
                tableModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("marks")
                });
            }
        } catch(Exception e){
            e.printStackTrace();
        }
    }

    void updateStudentInDB(int row) {
        try(Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)){
            PreparedStatement ps = con.prepareStatement("UPDATE students SET name=?,marks=? WHERE id=?");
            ps.setString(1, tableModel.getValueAt(row,1).toString());
            ps.setInt(2, Integer.parseInt(tableModel.getValueAt(row,2).toString()));
            ps.setInt(3, (int)tableModel.getValueAt(row,0));
            ps.executeUpdate();
        } catch(Exception e){
            e.printStackTrace();
        }
    }

    void deleteStudent() {
        int row = studentTable.getSelectedRow();
        if(row == -1) return;

        try(Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)){
            PreparedStatement ps = con.prepareStatement("DELETE FROM students WHERE id=?");
            ps.setInt(1, (int)tableModel.getValueAt(row,0));
            ps.executeUpdate();

            loadTableData();
        } catch(Exception e){
            e.printStackTrace();
        }
    }

    void styleTextField(JTextField tf){
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setPreferredSize(new Dimension(200, 30));
    }

    void styleButton(JButton b){
        b.setBackground(new Color(0,120,215));
        b.setForeground(Color.WHITE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentVisualizer().setVisible(true));
    }
}