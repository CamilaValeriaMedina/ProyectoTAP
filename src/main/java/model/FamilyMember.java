package model;

import java.util.ArrayList;
import java.util.List;

public class FamilyMember {
    private String id;
    private String email;
    private String password;
    private String name;
    private List<String> patientsId;

    public FamilyMember(String email, String password, String name) {
        this.email = email;
        this.password = password;
        this.name = name;
        this.patientsId = new ArrayList<>();
    }

    public FamilyMember() {
        this.patientsId = new ArrayList<>();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<String> getPatientsId() { return patientsId; }
    public void setPatientsId(List<String> patientsId) {
        this.patientsId = (patientsId != null) ? patientsId : new ArrayList<>();
    }

    public void addPatientId(String patientId) {
        if (patientId != null && !patientsId.contains(patientId)) {
            patientsId.add(patientId);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof FamilyMember d)) return false;
        if (d.getId() == null || d.getId().isEmpty()) return false;
        return d.getId().equals(id);
    }
}