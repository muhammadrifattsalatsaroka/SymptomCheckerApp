package symptomchecker;

import javax.swing.*;
import java.awt.*;

public class DoctorFrame extends JFrame {
    private final Doctor doctor;
    private final ClinicSystem system;
    private final AIHelper aiHelper;

    private JTextField txtSearchPatientId;
    private JTextArea txtRecordsView;
    private JTextField txtTargetRecordId;
    private JTextArea txtDoctorNotes;

    public DoctorFrame(Doctor doctor, ClinicSystem system, AIHelper aiHelper) {
        this.doctor = doctor;
        this.system = system;
        this.aiHelper = aiHelper;
        initComponents();
        displayRecords(system.getRecords(), system.getRecordCount());
    }

    private void initComponents() {
        setTitle("Doctor / Clinic Staff Dashboard — " + doctor.getName());
        setSize(920, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        topPanel.add(new JLabel("Doctor: " + doctor.getName() + " (" + doctor.getDepartment() + ")  |  Patient ID:"));
        txtSearchPatientId = new JTextField(10);
        JButton btnSearch = new JButton("Search Patient");
        JButton btnHighSeverity = new JButton("High Severity (>=7)");
        JButton btnShowAll = new JButton("Show All");
        JButton btnAiSummary = new JButton("AI Case Summary");
        JButton btnExportReport = new JButton("Export Clinic Report");
        JButton btnLogout = new JButton("Logout");

        topPanel.add(txtSearchPatientId);
        topPanel.add(btnSearch);
        topPanel.add(btnHighSeverity);
        topPanel.add(btnShowAll);
        topPanel.add(btnAiSummary);
        topPanel.add(btnExportReport);
        topPanel.add(btnLogout);
        add(topPanel, BorderLayout.NORTH);

        txtRecordsView = new JTextArea();
        txtRecordsView.setEditable(false);
        txtRecordsView.setLineWrap(true);
        txtRecordsView.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(txtRecordsView);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Patient Symptom Records"));
        add(scrollPane, BorderLayout.CENTER);

        JPanel notesPanel = new JPanel(new BorderLayout(8, 8));
        notesPanel.setBorder(BorderFactory.createTitledBorder("Add / Update Clinical Notes"));

        JPanel topNoteRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topNoteRow.add(new JLabel("Record ID (e.g., REC-1001):"));
        txtTargetRecordId = new JTextField(12);
        topNoteRow.add(txtTargetRecordId);

        txtDoctorNotes = new JTextArea(3, 40);
        txtDoctorNotes.setLineWrap(true);
        txtDoctorNotes.setWrapStyleWord(true);

        JButton btnSaveNotes = new JButton("Save Clinical Notes");
        btnSaveNotes.addActionListener(e -> handleSaveNotes());

        notesPanel.add(topNoteRow, BorderLayout.NORTH);
        notesPanel.add(new JScrollPane(txtDoctorNotes), BorderLayout.CENTER);
        notesPanel.add(btnSaveNotes, BorderLayout.EAST);

        add(notesPanel, BorderLayout.SOUTH);

        btnSearch.addActionListener(e -> {
            String pid = txtSearchPatientId.getText().trim();
            if (pid.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter a Patient ID to search.", "Search Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            SymptomRecord[] found = system.getRecordsForPatient(pid);
            displayRecords(found, found.length);
        });

        btnHighSeverity.addActionListener(e -> {
            SymptomRecord[] high = system.getHighSeverityRecords(7);
            displayRecords(high, high.length);
        });

        btnShowAll.addActionListener(e -> displayRecords(system.getRecords(), system.getRecordCount()));

        btnAiSummary.addActionListener(e -> handleAiCaseSummary());

        btnExportReport.addActionListener(e -> {
            system.exportClinicReport(doctor.getName());
            JOptionPane.showMessageDialog(
                    this,
                    "Clinic report exported to clinic_report.txt",
                    "Report Exported",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });

        btnLogout.addActionListener(e -> {
            new LoginFrame(system, aiHelper).setVisible(true);
            dispose();
        });
    }

    private void displayRecords(SymptomRecord[] list, int count) {
        if (count == 0) {
            txtRecordsView.setText("No matching symptom records found.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (list[i] != null) {
                sb.append(list[i].toString()).append("\n--------------------------------------------------------\n");
            }
        }
        txtRecordsView.setText(sb.toString());
    }

    private void handleSaveNotes() {
        try {
            boolean updated = system.updateDoctorNotes(txtTargetRecordId.getText(), txtDoctorNotes.getText());
            if (updated) {
                JOptionPane.showMessageDialog(this, "Clinical notes updated and saved to records.txt.", "Updated", JOptionPane.INFORMATION_MESSAGE);
                txtDoctorNotes.setText("");
                displayRecords(system.getRecords(), system.getRecordCount());
            } else {
                JOptionPane.showMessageDialog(this, "Record ID not found.", "Not Found", JOptionPane.WARNING_MESSAGE);
            }
        } catch (InvalidHealthInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleAiCaseSummary() {
        String pid = txtSearchPatientId.getText().trim();
        if (pid.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a Patient ID first to summarize their case.", "Patient ID Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String history = system.buildPatientHistorySummary(pid);
        try {
            String summary = aiHelper.summarizePatientCase(pid, history);
            JTextArea area = new JTextArea(summary, 12, 48);
            area.setEditable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "AI Case Summary — " + pid, JOptionPane.INFORMATION_MESSAGE);
        } catch (AIServiceException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "AI Service Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}