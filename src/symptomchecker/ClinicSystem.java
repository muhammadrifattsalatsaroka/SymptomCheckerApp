package symptomchecker;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ClinicSystem {
    private User[] users = new User[100];
    private int userCount = 0;

    private SymptomRecord[] records = new SymptomRecord[500];
    private int recordCount = 0;

    private FileHandler fileHandler;

    public ClinicSystem(FileHandler fileHandler) {
        this.fileHandler = fileHandler;
        this.userCount = fileHandler.loadUsers(this.users);
        this.recordCount = fileHandler.loadRecords(this.records);

        if (this.userCount == 0) {
            try {
                registerDoctor("DOC101", "Dr. Maya Lin", "doc123", "General Campus Clinic", "LIC-8841");
                registerPatient("PAT101", "Alex Rivera", "pat123", 21, "Penicillin");
            } catch (AuthenticationException | InvalidHealthInputException ignored) {
                // Default seed data is valid
            }
        }
    }

    public User[] getUsers() {
        return users;
    }

    public int getUserCount() {
        return userCount;
    }

    public SymptomRecord[] getRecords() {
        return records;
    }

    public int getRecordCount() {
        return recordCount;
    }

    public void registerPatient(String userId, String name, String password, int age, String allergies)
            throws AuthenticationException, InvalidHealthInputException {
        validateUserFields(userId, name, password);
        if (age < 1 || age > 120) {
            throw new InvalidHealthInputException("Age must be between 1 and 120 years.");
        }
        if (userCount >= users.length) {
            throw new AuthenticationException("Maximum user capacity (" + users.length + ") reached.");
        }
        if (findUserIndexById(userId.trim()) != -1) {
            throw new AuthenticationException("User ID '" + userId.trim() + "' already exists.");
        }

        users[userCount++] = new Patient(userId.trim(), name.trim(), password, age, allergies);
        fileHandler.saveUsers(users, userCount);
    }

    public void registerDoctor(String userId, String name, String password, String department, String licenseId)
            throws AuthenticationException, InvalidHealthInputException {
        validateUserFields(userId, name, password);
        if (department == null || department.trim().isEmpty() || licenseId == null || licenseId.trim().isEmpty()) {
            throw new InvalidHealthInputException("Department and Staff License ID are required for doctors.");
        }
        if (userCount >= users.length) {
            throw new AuthenticationException("Maximum user capacity (" + users.length + ") reached.");
        }
        if (findUserIndexById(userId.trim()) != -1) {
            throw new AuthenticationException("User ID '" + userId.trim() + "' already exists.");
        }

        users[userCount++] = new Doctor(userId.trim(), name.trim(), password, department.trim(), licenseId.trim());
        fileHandler.saveUsers(users, userCount);
    }

    private void validateUserFields(String userId, String name, String password) throws InvalidHealthInputException {
        if (userId == null || userId.trim().isEmpty()) {
            throw new InvalidHealthInputException("User ID cannot be blank.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidHealthInputException("Full name cannot be blank.");
        }
        if (password == null || password.trim().length() < 4) {
            throw new InvalidHealthInputException("Password must be at least 4 characters long.");
        }
    }

    public User login(String userId, String password) throws AuthenticationException {
        if (userId == null || userId.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new AuthenticationException("Please enter both User ID and Password.");
        }

        int idx = findUserIndexById(userId.trim());
        if (idx == -1 || !users[idx].checkPassword(password)) {
            throw new AuthenticationException("Invalid User ID or Password.");
        }

        return users[idx];
    }

    private int findUserIndexById(String userId) {
        for (int i = 0; i < userCount; i++) {
            if (users[i] != null && users[i].getUserId().equalsIgnoreCase(userId)) {
                return i;
            }
        }
        return -1;
    }

    public void validateHealthInputs(String symptoms, int severity, double temperature)
            throws InvalidHealthInputException {
        if (symptoms == null || symptoms.trim().isEmpty()) {
            throw new InvalidHealthInputException("Please describe your symptoms before submitting.");
        }
        if (severity < 1 || severity > 10) {
            throw new InvalidHealthInputException("Severity rating must be between 1 and 10.");
        }
        if (temperature < 30.0 || temperature > 45.0) {
            throw new InvalidHealthInputException(
                    "Body temperature (" + temperature + "°C) is outside a realistic human range (30.0°C – 45.0°C).");
        }
    }

    public SymptomRecord addRecord(String patientId, String symptoms, int severity,
                                   double temperature, String aiAdvice) throws InvalidHealthInputException {
        validateHealthInputs(symptoms, severity, temperature);

        if (recordCount >= records.length) {
            throw new InvalidHealthInputException("Record storage capacity (" + records.length + ") is full.");
        }

        String recordId = "REC-" + (1000 + recordCount + 1);
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

        SymptomRecord newRecord = new SymptomRecord(
                recordId, patientId, timestamp, symptoms.trim(), severity, temperature, aiAdvice, "No doctor notes yet"
        );

        records[recordCount++] = newRecord;
        fileHandler.saveRecords(records, recordCount);
        return newRecord;
    }

    public SymptomRecord[] getRecordsForPatient(String patientId) {
        int matches = 0;
        for (int i = 0; i < recordCount; i++) {
            if (records[i] != null && records[i].getPatientId().equalsIgnoreCase(patientId)) {
                matches++;
            }
        }

        SymptomRecord[] result = new SymptomRecord[matches];
        int idx = 0;
        for (int i = 0; i < recordCount; i++) {
            if (records[i] != null && records[i].getPatientId().equalsIgnoreCase(patientId)) {
                result[idx++] = records[i];
            }
        }
        return result;
    }

    public SymptomRecord[] getHighSeverityRecords(int minSeverity) {
        int matches = 0;
        for (int i = 0; i < recordCount; i++) {
            if (records[i] != null && records[i].getSeverity() >= minSeverity) {
                matches++;
            }
        }

        SymptomRecord[] result = new SymptomRecord[matches];
        int idx = 0;
        for (int i = 0; i < recordCount; i++) {
            if (records[i] != null && records[i].getSeverity() >= minSeverity) {
                result[idx++] = records[i];
            }
        }
        return result;
    }

    public boolean updateDoctorNotes(String recordId, String notes) throws InvalidHealthInputException {
        if (recordId == null || recordId.trim().isEmpty()) {
            throw new InvalidHealthInputException("Please select or enter a valid Record ID.");
        }
        if (notes == null || notes.trim().isEmpty()) {
            throw new InvalidHealthInputException("Doctor notes cannot be empty.");
        }

        for (int i = 0; i < recordCount; i++) {
            if (records[i] != null && records[i].getRecordId().equalsIgnoreCase(recordId.trim())) {
                records[i].setDoctorNotes(notes.trim());
                fileHandler.saveRecords(records, recordCount);
                return true;
            }
        }
        return false;
    }

    public void exportClinicReport(String doctorName) {
        fileHandler.exportClinicReport(users, userCount, records, recordCount, doctorName);
    }

    public String buildPatientHistorySummary(String patientId) {
        SymptomRecord[] patientRecs = getRecordsForPatient(patientId);
        if (patientRecs.length == 0) {
            return "No prior symptom logs found for Patient ID: " + patientId;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < patientRecs.length; i++) {
            SymptomRecord r = patientRecs[i];
            sb.append("- [").append(r.getTimestamp()).append("] Severity ").append(r.getSeverity())
              .append("/10, Temp ").append(r.getTemperature()).append("°C: ").append(r.getSymptoms()).append("\n");
        }
        return sb.toString();
    }
}