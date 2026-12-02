package daos;


import config.DatabaseConnection;
import model.Doctor;
import model.Patient;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.regex.Pattern;
import java.sql.*;
import java.util.UUID;

public class PatientDAO implements DAO<Patient> {

    private final Connection conn;
    private final ObservableList<Patient> patients;
    private final Doctor d;

    public PatientDAO() {
        this.conn = DatabaseConnection.getInstance().getConnection();
        this.patients = FXCollections.observableArrayList();
        this.d = null;
        loadAll();
    }

    public PatientDAO(Doctor d) {
        this.conn = DatabaseConnection.getInstance().getConnection();
        this.patients = FXCollections.observableArrayList();
        this.d = d;
        loadAll();
    }

    private void loadAll() {
        patients.clear();
        String sql = (d != null)
                ? "SELECT * FROM patients WHERE doctor_id = ?"
                : "SELECT * FROM patients";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (d != null) {
                pstmt.setString(1, d.getId());
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Patient p = new Patient();
                    p.setId(rs.getString("id"));
                    p.setDoctorId(rs.getString("doctor_id"));
                    p.setFamilyMemberId(rs.getString("family_member_id"));
                    p.setName(rs.getString("name"));
                    p.setEmail(rs.getString("email"));
                    p.setPassword(rs.getString("password"));
                    p.setAge(rs.getInt("age"));
                    p.setGender(rs.getString("gender"));
                    patients.add(p);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public ObservableList<Patient> getAll() {
        return patients;
    }

    @Override
    public Patient get(String id) {
        for (Patient i : patients) {
            if (i.getId().equals(id)) return i;
        }
        return null;
    }

    @Override
    public void create(Patient p) {
        create(p, () -> {}, () -> {}, () -> {});
    }

    public void create(Patient p, Runnable success, Runnable fail, Runnable emailUsed) {
        if (!(validateEmail(p.getEmail()) && validatePassword(p.getPassword()))) {
            System.out.println("Email o contraseña incorrectos. No se creó la cuenta de paciente: " + p.getEmail());
            fail.run();
            return;
        }

        if (emailRegistered(p)) {
            System.out.println("Paciente existente, no se pudo crear la cuenta.");
            emailUsed.run();
            return;
        }

        p.setId(UUID.randomUUID().toString());
        String sql = "INSERT INTO patients (id, doctor_id, family_member_id, name, email, password, age, gender) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, p.getId());
            pstmt.setString(2, p.getDoctorId());
            pstmt.setString(3, p.getFamilyMemberId());
            pstmt.setString(4, p.getName());
            pstmt.setString(5, p.getEmail());
            pstmt.setString(6, p.getPassword());
            pstmt.setInt(7, p.getAge());
            pstmt.setString(8, p.getGender());
            pstmt.executeUpdate();

            patients.add(p);
            System.out.println("Cuenta de paciente creada: " + p.getEmail());
            success.run();
        } catch (SQLException e) {
            e.printStackTrace();
            fail.run();
        }
    }

    @Override
    public void update(Patient p) {
        String sql = "UPDATE patients SET doctor_id = ?, family_member_id = ?, name = ?, email = ?, password = ?, age = ?, gender = ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, p.getDoctorId());
            pstmt.setString(2, p.getFamilyMemberId());
            pstmt.setString(3, p.getName());
            pstmt.setString(4, p.getEmail());
            pstmt.setString(5, p.getPassword());
            pstmt.setInt(6, p.getAge());
            pstmt.setString(7, p.getGender());
            pstmt.setString(8, p.getId());
            pstmt.executeUpdate();

            if (patients.contains(p)) {
                patients.remove(p);
                patients.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(Patient p) {
        String sql = "DELETE FROM patients WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, p.getId());
            pstmt.executeUpdate();
            patients.remove(p);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private boolean emailRegistered(Patient p) {
        for (Patient i : patients) {
            if (i.getEmail().equalsIgnoreCase(p.getEmail())) return true;
        }
        return false;
    }

    private boolean validateEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return email != null && Pattern.compile(emailRegex).matcher(email).matches();
    }

    private boolean validatePassword(String password) {
        return password != null &&
                Pattern.compile("[a-zA-Z]+").matcher(password).find() &&
                Pattern.compile("[0-9]+").matcher(password).find() &&
                password.length() >= 6 && password.length() <= 24;
    }
}