package symptomchecker;

public class Doctor extends User {
    private String department;
    private String staffLicenseId;

    public Doctor(String userId, String name, String password, String department, String staffLicenseId) {
        super(userId, name, password, "DOCTOR");
        this.department = department;
        this.staffLicenseId = staffLicenseId;
    }

    public String getDepartment() {
        return department;
    }

    public String getStaffLicenseId() {
        return staffLicenseId;
    }

    @Override
    public void openDashboard(ClinicSystem system, AIHelper aiHelper) {
        new DoctorFrame(this, system, aiHelper).setVisible(true);
    }

    @Override
    public String getRoleSummary() {
        return "Doctor | Dept: " + department + " | License: " + staffLicenseId;
    }

    @Override
    public String toFileString() {
        return "DOCTOR|" + sanitize(getUserId()) + "|" + sanitize(getName()) + "|"
                + sanitize(getPassword()) + "|" + sanitize(department) + "|" + sanitize(staffLicenseId);
    }

    private String sanitize(String s) {
        return s == null ? "" : s.replace("|", "/").trim();
    }
}