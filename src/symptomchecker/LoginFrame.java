package symptomchecker;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final ClinicSystem system;
    private final AIHelper aiHelper;

    private JTextField txtUserId;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbRole;

    public LoginFrame(ClinicSystem system, AIHelper aiHelper) {
        this.system = system;
        this.aiHelper = aiHelper;
        initComponents();
    }

    private void initComponents() {
        setTitle("Smart Symptom Checker & Health Companion — Login");
        setSize(440, 270);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("Smart Symptom Checker & Health Companion", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(lblTitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        panel.add(new JLabel("User ID:"), gbc);

        txtUserId = new JTextField(16);
        gbc.gridx = 1;
        panel.add(txtUserId, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(new JLabel("Password:"), gbc);

        txtPassword = new JPasswordField(16);
        gbc.gridx = 1;
        panel.add(txtPassword, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        panel.add(new JLabel("Role Hint:"), gbc);

        cmbRole = new JComboBox<>(new String[]{"Patient / Doctor (Auto-detect)", "Patient", "Doctor"});
        gbc.gridx = 1;
        panel.add(cmbRole, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        JButton btnLogin = new JButton("Login");
        JButton btnRegister = new JButton("Register New Patient");
        btnPanel.add(btnLogin);
        btnPanel.add(btnRegister);

        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        add(panel);

        btnLogin.addActionListener(e -> handleLogin());
        btnRegister.addActionListener(e -> handleRegisterPatient());
    }

    private void handleLogin() {
        String id = txtUserId.getText();
        String pass = new String(txtPassword.getPassword());

        try {
            User loggedIn = system.login(id, pass);
            String selectedRole = (String) cmbRole.getSelectedItem();
            if ("Patient".equals(selectedRole) && !"PATIENT".equalsIgnoreCase(loggedIn.getRole())) {
                throw new AuthenticationException("This account is not registered as a Patient.");
            }
            if ("Doctor".equals(selectedRole) && !"DOCTOR".equalsIgnoreCase(loggedIn.getRole())) {
                throw new AuthenticationException("This account is not registered as a Doctor.");
            }

            loggedIn.openDashboard(system, aiHelper);
            dispose();
        } catch (AuthenticationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Login Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRegisterPatient() {
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JTextField ageField = new JTextField("20");
        JTextField allergyField = new JTextField("None");

        Object[] fields = {
                "User ID:", idField,
                "Full Name:", nameField,
                "Password (min 4 chars):", passField,
                "Age:", ageField,
                "Allergies:", allergyField
        };

        int option = JOptionPane.showConfirmDialog(
                this, fields, "Register New Patient", JOptionPane.OK_CANCEL_OPTION
        );
        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            int age = Integer.parseInt(ageField.getText().trim());
            system.registerPatient(
                    idField.getText(),
                    nameField.getText(),
                    new String(passField.getPassword()),
                    age,
                    allergyField.getText()
            );
            JOptionPane.showMessageDialog(
                    this,
                    "Patient account created! You can now log in with ID: " + idField.getText().trim(),
                    "Registration Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );
            txtUserId.setText(idField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Age must be a valid whole number.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (AuthenticationException | InvalidHealthInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Registration Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FileHandler fileHandler = new FileHandler();
            ClinicSystem clinicSystem = new ClinicSystem(fileHandler);
            AIHelper aiHelper = new AIHelper();
            new LoginFrame(clinicSystem, aiHelper).setVisible(true);
        });
    }
}