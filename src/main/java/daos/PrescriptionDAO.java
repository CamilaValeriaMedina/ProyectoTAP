package daos;

import model.Patient;
import model.Prescription;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import config.DatabaseConnection;
import java.sql.*;
import java.util.UUID;

public class PrescriptionDAO implements DAO<Prescription> {

    private final Connection conn;
    private final ObservableList<Prescription> prescriptions;
    private final Patient patient;

    public PrescriptionDAO(Patient patient) {
        this.conn = DatabaseConnection.getInstance().getConnection();
        this.patient = patient;
        this.prescriptions = FXCollections.observableArrayList();
        loadAll();
    }

    private void loadAll() {
        prescriptions.clear();
        String sql = "SELECT * FROM prescriptions WHERE patient_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, patient.getId());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Prescription p = new Prescription.Builder()
                            .id(rs.getString("id"))
                            .patientId(rs.getString("patient_id"))
                            .name(rs.getString("name"))
                            .frequency(rs.getString("frequency"))
                            .instructions(rs.getString("instructions"))
                            .build();
                    prescriptions.add(p);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public ObservableList<Prescription> getAll() {
        return prescriptions;
    }

    @Override
    public Prescription get(String id) {
        for (Prescription i : prescriptions) {
            if (i.getId().equals(id)) return i;
        }
        return null;
    }

    @Override
    public void create(Prescription p) {
        create(p, () -> {}, () -> {});
    }

    public void create(Prescription p, Runnable success, Runnable fail) {
        p.setId(UUID.randomUUID().toString());
        String sql = "INSERT INTO prescriptions (id, patient_id, name, frequency, instructions) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, p.getId());
            pstmt.setString(2, p.getPatientId());
            pstmt.setString(3, p.getName());
            pstmt.setString(4, p.getFrequency());
            pstmt.setString(5, p.getInstructions());
            pstmt.executeUpdate();

            prescriptions.add(p);
            success.run();
        } catch (SQLException e) {
            e.printStackTrace();
            fail.run();
        }
    }

    @Override
    public void update(Prescription p) {
        String sql = "UPDATE prescriptions SET name = ?, frequency = ?, instructions = ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, p.getName());
            pstmt.setString(2, p.getFrequency());
            pstmt.setString(3, p.getInstructions());
            pstmt.setString(4, p.getId());
            pstmt.executeUpdate();

            prescriptions.remove(p);
            prescriptions.add(p);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(Prescription p) {
        String sql = "DELETE FROM prescriptions WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, p.getId());
            pstmt.executeUpdate();
            prescriptions.remove(p);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}