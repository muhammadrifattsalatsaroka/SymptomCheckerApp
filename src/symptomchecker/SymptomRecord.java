package symptomchecker;

public class SymptomRecord {
    private String recordId;
    private String patientId;
    private String timestamp;
    private String symptoms;
    private int severity;
    private double temperature;
    private String aiAdvice;
    private String doctorNotes;

    public SymptomRecord(String recordId, String patientId, String timestamp, String symptoms,
                         int severity, double temperature, String aiAdvice, String doctorNotes) {
        this.recordId = recordId;
        this.patientId = patientId;
        this.timestamp = timestamp;
        this.symptoms = symptoms;
        this.severity = severity;
        this.temperature = temperature;
        this.aiAdvice = (aiAdvice == null || aiAdvice.trim().isEmpty()) ? "Pending AI analysis" : aiAdvice;
        this.doctorNotes = (doctorNotes == null || doctorNotes.trim().isEmpty()) ? "No doctor notes yet" : doctorNotes;
    }

    public String getRecordId() {
        return recordId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public int getSeverity() {
        return severity;
    }

    public double getTemperature() {
        return temperature;
    }

    public String getAiAdvice() {
        return aiAdvice;
    }

    public String getDoctorNotes() {
        return doctorNotes;
    }

    public void setAiAdvice(String aiAdvice) {
        this.aiAdvice = aiAdvice;
    }

    public void setDoctorNotes(String doctorNotes) {
        this.doctorNotes = doctorNotes;
    }

    public String toFileString() {
        return sanitize(recordId) + "|"
                + sanitize(patientId) + "|"
                + sanitize(timestamp) + "|"
                + sanitize(symptoms) + "|"
                + severity + "|"
                + temperature + "|"
                + sanitize(aiAdvice) + "|"
                + sanitize(doctorNotes);
    }

    private String sanitize(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("|", "/").replace("\r\n", "  ").replace("\n", "  ").trim();
    }

    @Override
    public String toString() {
        return "[" + recordId + "] (" + timestamp + ") Patient: " + patientId
                + " | Severity: " + severity + "/10 | Temp: " + temperature + "°C\n"
                + "Symptoms: " + symptoms + "\n"
                + "AI Guidance: " + aiAdvice + "\n"
                + "Doctor Notes: " + doctorNotes;
    }
}