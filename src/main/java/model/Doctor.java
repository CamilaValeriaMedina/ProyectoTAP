package model;

public class Doctor {
    public String getSpecialty;
    private String adminId;
    private String id;
    private String email;
    private String password;
    private String name;
    private String specialty;
    private String licenseNumber;

    public Doctor(String adminId, String email, String password, String name, String specialty, String licenseNumber) {
        this.adminId = adminId;
        this.id = "";
        this.email = email;
        this.password = password;
        this.name = name;
        this.specialty = specialty;
        this.licenseNumber = licenseNumber;
    }

    public Doctor() {}

    public String getAdminId() { return adminId; }
    public void setAdminId(String adminId) { this.adminId = adminId; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof Doctor d)) return false;
        if (d.getId() == null || d.getId().isEmpty()) return false;
        return d.getId().equals(id);
    }

    @Override
    public String toString() {
        return name + " (" + specialty + ")";
    }
}
