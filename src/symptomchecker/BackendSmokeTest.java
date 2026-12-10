package symptomchecker;

public class BackendSmokeTest {
    public static void main(String[] args) {
        System.out.println("=== 1. Initializing ClinicSystem & Loading Files ===");
        FileHandler fileHandler = new FileHandler();
        ClinicSystem system = new ClinicSystem(fileHandler);
        AIHelper aiHelper = new AIHelper();
        System.out.println("Loaded users: " + system.getUserCount() + ", Loaded records: " + system.getRecordCount());

        System.out.println("\n=== 2. Testing Login & AuthenticationException ===");
        try {
            User loggedIn = system.login("PAT101", "pat123");
            System.out.println("Login success: " + loggedIn.getName() + " -> " + loggedIn.getRoleSummary());
            system.login("PAT101", "wrongpass");
        } catch (AuthenticationException e) {
            System.out.println("Caught expected AuthenticationException: " + e.getMessage());
        }

        System.out.println("\n=== 3. Testing Add Record & InvalidHealthInputException ===");
        try {
            SymptomRecord rec = system.addRecord(
                    "PAT101",
                    "Dry cough and mild headache for 2 days",
                    6,
                    37.8,
                    "Rest and hydrate; monitor temperature."
            );
            System.out.println("Saved record: " + rec.getRecordId());
            system.updateDoctorNotes(rec.getRecordId(), "Monitor for 48 hours; visit clinic if fever rises.");
            System.out.println("Updated doctor notes for " + rec.getRecordId());

            system.addRecord("PAT101", "Bad temp test", 5, 999.0, "N/A");
        } catch (InvalidHealthInputException e) {
            System.out.println("Caught expected InvalidHealthInputException: " + e.getMessage());
        }

        System.out.println("\n=== 4. Exporting Clinic Report ===");
        system.exportClinicReport("Dr. Maya Lin");
        System.out.println("Exported clinic_report.txt");

        System.out.println("\n=== 5. Testing AIHelper & AIServiceException ===");
        try {
            String reply = aiHelper.analyzeSymptoms("Mild sore throat", 4, 37.1, system.buildPatientHistorySummary("PAT101"));
            System.out.println("AI Reply:\n" + reply);
        } catch (AIServiceException e) {
            System.out.println("Caught AIServiceException: " + e.getMessage());
            System.out.println(aiHelper.buildOfflineFallbackAdvice("Mild sore throat", 4, 37.1));
        }
    }
}