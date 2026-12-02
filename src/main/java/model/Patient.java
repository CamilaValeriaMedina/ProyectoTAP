package model;

public class Patient {
    private String id;
    private String email;
    private String password;
    private String name;
    private String doctorId;
    private String familyMemberId;
    private int age;
    private String gender;

    public Patient(String email, String password, String name,  String doctorId, String familyMemberId, int age, String gender) {
        this.id = "";
        this.email = email;
        this.password = password;
        this.name = name;
        this.doctorId = "";
        this.familyMemberId = "";
        this.age = age;
        this.gender = gender;
    }

    public Patient() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDoctorId() { return doctorId; }
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }

    public String getFamilyMemberId() { return familyMemberId; }
    public void setFamilyMemberId(String familyMemberId) { this.familyMemberId = familyMemberId; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }




    @Override
    public String toString() {
        return name + " (" + email + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof Patient p)) return false;
        if (p.getId() == null || p.getId().isEmpty()) return false;
        return p.getId().equals(id);
    }
}
