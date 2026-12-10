package symptomchecker;

import javax.swing.*;
import java.awt.*;

public class PatientFrame extends JFrame {
    private final Patient patient;
    private final ClinicSystem system;
    private final AIHelper aiHelper;

    private JTextArea txtSymptoms;
    private JSpinner spnSeverity;
    private JTextField txtTemperature;
    private JTextArea txtAiOutput;
    private JTextArea txtHistory;

    public PatientFrame(Patient patient, ClinicSystem system, AIHelper aiHelper) {
        this.patient = patient;
        this.system = system;
        this.aiHelper = aiHelper;
        initComponents();
        refreshHistory();
    }

    private void initComponents() {
        setTitle("Patient Dashboard — " + patient.getName() + " (" + patient.getUserId() + ")");
        setSize(860, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 14, 4, 14));
        JLabel lblWelcome = new JLabel("Welcome, " + patient.getName() + "  |  " + patient.getRoleSummary());
        lblWelcome.setFont(new Font("SansSerif", Font.BOLD, 13));
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            new LoginFrame(system, aiHelper).setVisible(true);
            dispose();
        });
        headerPanel.add(lblWelcome, BorderLayout.WEST);
        headerPanel.add(btnLogout, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        JPanel inputPanel = new JPanel(new BorderLayout(6, 6));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Log Symptoms & Vitals"));
        inputPanel.setPreferredSize(new Dimension(340, 0));

        txtSymptoms = new JTextArea(4, 24);
        txtSymptoms.setLineWrap(true);
        txtSymptoms.setWrapStyleWord(true);
        inputPanel.add(new JScrollPane(txtSymptoms), BorderLayout.CENTER);

        JPanel vitalsPanel = new JPanel(new GridLayout(2, 2, 6, 6));
        vitalsPanel.add(new JLabel("Severity (1-10):"));
        spnSeverity = new JSpinner(new SpinnerNumberModel(5, 1, 10, 1));
        vitalsPanel.add(spnSeverity);

        vitalsPanel.add(new JLabel("Temperature (°C):"));
        txtTemperature = new JTextField("37.0");
        vitalsPanel.add(txtTemperature);

        JButton btnAnalyzeSave = new JButton("Analyze Symptoms with AI & Save");
        btnAnalyzeSave.addActionListener(e -> handleAnalyzeAndSave());

        JPanel bottomInput = new JPanel(new BorderLayout(6, 6));
        bottomInput.add(vitalsPanel, BorderLayout.CENTER);
        bottomInput.add(btnAnalyzeSave, BorderLayout.SOUTH);
        inputPanel.add(bottomInput, BorderLayout.SOUTH);

        JPanel rightPanel = new JPanel(new GridLayout(2, 1, 8, 8));

        txtAiOutput = new JTextArea();
        txtAiOutput.setEditable(false);
        txtAiOutput.setLineWrap(true);
        txtAiOutput.setWrapStyleWord(true);
        JScrollPane aiScroll = new JScrollPane(txtAiOutput);
        aiScroll.setBorder(BorderFactory.createTitledBorder("AI Preliminary Guidance (Informational Only)"));

        txtHistory = new JTextArea();
        txtHistory.setEditable(false);
        txtHistory.setLineWrap(true);
        txtHistory.setWrapStyleWord(true);
        JScrollPane historyScroll = new JScrollPane(txtHistory);
        historyScroll.setBorder(BorderFactory.createTitledBorder("Personal Symptom History (records.txt)"));

        rightPanel.add(aiScroll);
        rightPanel.add(historyScroll);

        JPanel centerSplit = new JPanel(new BorderLayout(10, 10));
        centerSplit.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        centerSplit.add(inputPanel, BorderLayout.WEST);
        centerSplit.add(rightPanel, BorderLayout.CENTER);

        add(centerSplit, BorderLayout.CENTER);
    }

    private void handleAnalyzeAndSave() {
        String symptoms = txtSymptoms.getText();
        int severity = (Integer) spnSeverity.getValue();

        double temp;
        try {
            temp = Double.parseDouble(txtTemperature.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid temperature value. Please enter a numeric value (e.g., 37.2).",
                    "Input Validation Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        try {
            system.validateHealthInputs(symptoms, severity, temp);

            String historyContext = system.buildPatientHistorySummary(patient.getUserId());
            String aiAdvice;
            try {
                aiAdvice = aiHelper.analyzeSymptoms(symptoms, severity, temp, historyContext);
            } catch (AIServiceException aiEx) {
                JOptionPane.showMessageDialog(
                        this,
                        aiEx.getMessage() + "\nUsing built-in offline guidance and saving your log.",
                        "AI Service Notice",
                        JOptionPane.WARNING_MESSAGE
                );
                aiAdvice = aiHelper.buildOfflineFallbackAdvice(symptoms, severity, temp);
            }

            system.addRecord(patient.getUserId(), symptoms, severity, temp, aiAdvice);
            txtAiOutput.setText(aiAdvice);
            txtSymptoms.setText("");
            refreshHistory();

            JOptionPane.showMessageDialog(
                    this,
                    "Symptom log saved to records.txt.",
                    "Saved",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (InvalidHealthInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshHistory() {
        SymptomRecord[] list = system.getRecordsForPatient(patient.getUserId());
        if (list.length == 0) {
            txtHistory.setText("No symptom logs recorded yet.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = list.length - 1; i >= 0; i--) {
            sb.append(list[i].toString()).append("\n========================================\n");
        }
        txtHistory.setText(sb.toString());
    }
}