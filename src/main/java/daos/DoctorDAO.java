package daos;

import model.Admin;
import model.Doctor;
import config.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.regex.Pattern;
import java.sql.*;
import java.util.UUID;

public class DoctorDAO implements DAO<Doctor> {

    private final Connection conn;
    private final ObservableList<Doctor> doctors;
    private Admin admin;

    public DoctorDAO() {
        this.conn = DatabaseConnection.getInstance().getConnection();
        this.doctors = FXCollections.observableArrayList();
        loadAll();
    }

    public DoctorDAO(Admin admin) {
        this.conn = DatabaseConnection.getInstance().getConnection();
        this.admin = admin;
        this.doctors = FXCollections.observableArrayList();
        loadAll();
    }

    private void loadAll() {
        doctors.clear();
        String sql = (admin != null)
                ? "SELECT * FROM doctors WHERE admin_id = ?"
                : "SELECT * FROM doctors";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (admin != null) {
                pstmt.setString(1, admin.getId());
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Doctor d = new Doctor();
                    d.setId(rs.getString("id"));
                    d.setAdminId(rs.getString("admin_id"));
                    d.setName(rs.getString("name"));
                    d.setEmail(rs.getString("email"));
                    d.setPassword(rs.getString("password"));
                    d.setSpecialty(rs.getString("specialty"));
                    d.setLicenseNumber(rs.getString("license_number"));
                    doctors.add(d);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public ObservableList<Doctor> getAll() {
        return doctors;
    }

    @Override
    public Doctor get(String id) {
        for (Doctor d : doctors) {
            if (d.getId().equals(id)) return d;
        }
        return null;
    }

    @Override
    public void create(Doctor d) {
        create(d, () -> {}, () -> {}, () -> {});
    }

    public void create(Doctor d, Runnable success, Runnable fail, Runnable emailUsed) {
        if (!(validateEmail(d.getEmail()) && validatePassword(d.getPassword()))) {
            System.out.println("Email o contraseña incorrectos. No se creó la cuenta de médico: " + d.getEmail());
            fail.run();
            return;
        }

        if (emailRegistered(d)) {
            System.out.println("Médico existente, no se pudo crear la cuenta.");
            emailUsed.run();
            return;
        }

        d.setId(UUID.randomUUID().toString());
        String sql = "INSERT INTO doctors (id, admin_id, name, email, password, specialty, license_number) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, d.getId());
            pstmt.setString(2, d.getAdminId());
            pstmt.setString(3, d.getName());
            pstmt.setString(4, d.getEmail());
            pstmt.setString(5, d.getPassword());
            pstmt.setString(6, d.getSpecialty());
            pstmt.setString(7, d.getLicenseNumber());
            pstmt.executeUpdate();

            doctors.add(d);
            System.out.println("Cuenta de médico creada: " + d.getEmail());
            success.run();
        } catch (SQLException e) {
            e.printStackTrace();
            fail.run();
        }
    }

    @Override
    public void update(Doctor d) {
        if (!doctors.contains(d)) return;
        String sql = "UPDATE doctors SET admin_id = ?, name = ?, email = ?, password = ?, specialty = ?, license_number = ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, d.getAdminId());
            pstmt.setString(2, d.getName());
            pstmt.setString(3, d.getEmail());
            pstmt.setString(4, d.getPassword());
            pstmt.setString(5, d.getSpecialty());
            pstmt.setString(6, d.getLicenseNumber());
            pstmt.setString(7, d.getId());
            pstmt.executeUpdate();

            doctors.remove(d);
            doctors.add(d);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(Doctor d) {
        if (!doctors.contains(d)) return;
        String sql = "DELETE FROM doctors WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, d.getId());
            pstmt.executeUpdate();
            doctors.remove(d);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private boolean emailRegistered(Doctor d) {
        for (Doctor i : doctors) {
            if (i.getEmail().equalsIgnoreCase(d.getEmail())) return true;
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