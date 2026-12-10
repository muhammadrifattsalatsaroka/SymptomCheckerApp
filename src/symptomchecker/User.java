package symptomchecker;

public abstract class User {
    private String userId;
    private String name;
    private String password;
    private String role;

    public User(String userId, String name, String password, String role) {
        this.userId = userId;
        this.name = name;
        this.password = password;
        this.role = role;
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean checkPassword(String inputPassword) {
        return this.password != null && this.password.equals(inputPassword);
    }

    public abstract void openDashboard(ClinicSystem system, AIHelper aiHelper);

    public abstract String getRoleSummary();

    public abstract String toFileString();
}