package symptomchecker;

public class Patient extends User {
    private int age;
    private String allergies;

    public Patient(String userId, String name, String password, int age, String allergies) {
        super(userId, name, password, "PATIENT");
        this.age = age;
        this.allergies = (allergies == null || allergies.trim().isEmpty()) ? "None" : allergies.trim();
    }

    public int getAge() {
        return age;
    }

    public String getAllergies() {
        return allergies;
    }

    @Override
    public void openDashboard(ClinicSystem system, AIHelper aiHelper) {
        new PatientFrame(this, system, aiHelper).setVisible(true);
    }

    @Override
    public String getRoleSummary() {
        return "Patient | Age: " + age + " | Allergies: " + allergies;
    }

    @Override
    public String toFileString() {
        return "PATIENT|" + sanitize(getUserId()) + "|" + sanitize(getName()) + "|"
                + sanitize(getPassword()) + "|" + age + "|" + sanitize(allergies);
    }

    private String sanitize(String s) {
        return s == null ? "" : s.replace("|", "/").trim();
    }
}