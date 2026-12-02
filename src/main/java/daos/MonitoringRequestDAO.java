package daos;

import model.Doctor;
import model.MonitoringRequest;
import model.Patient;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import config.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.UUID;

public class MonitoringRequestDAO implements DAO<MonitoringRequest> {

    static final int DOCTOR_TYPE = 0, PATIENT_TYPE = 1;

    private final Connection conn;
    private final int type;
    private Patient p;
    private Doctor d;
    private final ObservableList<MonitoringRequest> requests;

    public MonitoringRequestDAO(Patient p) {
        this.conn = DatabaseConnection.getInstance().getConnection();
        this.requests = FXCollections.observableArrayList();
        this.type = PATIENT_TYPE;
        this.p = p;
        loadAll();
    }

    public MonitoringRequestDAO(Doctor d) {
        this.conn = DatabaseConnection.getInstance().getConnection();
        this.requests = FXCollections.observableArrayList();
        this.type = DOCTOR_TYPE;
        this.d = d;
        loadAll();
    }

    private void loadAll() {
        requests.clear();
        String sql = (type == DOCTOR_TYPE)
                ? "SELECT * FROM monitoring_requests WHERE doctor_id = ?"
                : "SELECT * FROM monitoring_requests WHERE patient_id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, (type == DOCTOR_TYPE) ? d.getId() : p.getId());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    MonitoringRequest m = new MonitoringRequest();
                    m.setId(rs.getString("id"));
                    m.setPatientId(rs.getString("patient_id"));
                    m.setDoctorId(rs.getString("doctor_id"));
                    requests.add(m);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public ObservableList<MonitoringRequest> getAll() {
        return requests;
    }

    @Override
    public MonitoringRequest get(String id) {
        for (MonitoringRequest i : requests) {
            if (i.getId().equals(id)) return i;
        }
        return null;
    }

    @Override
    public void create(MonitoringRequest m) {
        create(m, () -> {}, () -> {});
    }

    public void create(MonitoringRequest m, Runnable success, Runnable fail) {
        if (type == DOCTOR_TYPE) return;

        if (!requests.isEmpty()) {
            for (MonitoringRequest i : new ArrayList<>(requests)) {
                delete(i);
            }
        }

        m.setId(UUID.randomUUID().toString());
        String sql = "INSERT INTO monitoring_requests (id, patient_id, doctor_id) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, m.getId());
            pstmt.setString(2, m.getPatientId());
            pstmt.setString(3, m.getDoctorId());
            pstmt.executeUpdate();

            requests.add(m);
            success.run();
        } catch (SQLException e) {
            e.printStackTrace();
            fail.run();
        }
    }

    @Override
    public void update(MonitoringRequest m) {}

    @Override
    public void delete(MonitoringRequest m) {
        if (!requests.contains(m)) return;
        String sql = "DELETE FROM monitoring_requests WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, m.getId());
            pstmt.executeUpdate();
            requests.remove(m);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}