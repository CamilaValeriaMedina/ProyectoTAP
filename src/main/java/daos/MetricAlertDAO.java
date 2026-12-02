package daos;

import config.DatabaseConnection;
import model.Doctor;
import model.MetricAlert;
import model.Patient;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.*;
import java.util.UUID;

public class MetricAlertDAO implements DAO<MetricAlert> {

    private final Connection conn;
    private final ObservableList<MetricAlert> alerts;
    private final Doctor doctor;
    private final Patient patient;

    public MetricAlertDAO() {
        this.conn = DatabaseConnection.getInstance().getConnection();
        this.alerts = FXCollections.observableArrayList();
        this.doctor = null;
        this.patient = null;
        loadAll();
    }

    public MetricAlertDAO(Doctor doctor) {
        this.conn = DatabaseConnection.getInstance().getConnection();
        this.alerts = FXCollections.observableArrayList();
        this.doctor = doctor;
        this.patient = null;
        loadAll();
    }

    public MetricAlertDAO(Patient patient) {
        this.conn = DatabaseConnection.getInstance().getConnection();
        this.alerts = FXCollections.observableArrayList();
        this.patient = patient;
        this.doctor = null;
        loadAll();
    }

    private void loadAll() {
        alerts.clear();
        String sql;
        if (doctor != null) sql = "SELECT * FROM metric_alerts WHERE doctor_id = ?";
        else if (patient != null) sql = "SELECT * FROM metric_alerts WHERE patient_id = ?";
        else sql = "SELECT * FROM metric_alerts";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (doctor != null) pstmt.setString(1, doctor.getId());
            else if (patient != null) pstmt.setString(1, patient.getId());

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    MetricAlert a = new MetricAlert.Builder()
                            .id(rs.getString("id"))
                            .patientId(rs.getString("patient_id"))
                            .doctorId(rs.getString("doctor_id"))
                            .dangerousPressureCounter(rs.getInt("dangerous_pressure_counter"))
                            .dangerousGlucoseCounter(rs.getInt("dangerous_glucose_counter"))
                            .dangerousHeartRateCounter(rs.getInt("dangerous_heart_rate_counter"))
                            .dangerousWeightCounter(rs.getInt("dangerous_weight_counter"))
                            .date(rs.getString("date"))
                            .time(rs.getString("time"))
                            .build();
                    alerts.add(a);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public ObservableList<MetricAlert> getAll() {
        return alerts;
    }

    @Override
    public MetricAlert get(String id) {
        for (MetricAlert a : alerts) {
            if (a.getId().equals(id)) return a;
        }
        return null;
    }

    @Override
    public void create(MetricAlert a) {
        create(a, () -> {}, () -> {});
    }

    public void create(MetricAlert a, Runnable success, Runnable fail) {
        if (dateUsed(a)) {
            fail.run();
            return;
        }

        a.setId(UUID.randomUUID().toString());
        String sql = "INSERT INTO metric_alerts (id, patient_id, doctor_id, dangerous_pressure_counter, dangerous_glucose_counter, dangerous_heart_rate_counter, dangerous_weight_counter, date, time) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, a.getId());
            pstmt.setString(2, a.getPatientId());
            pstmt.setString(3, a.getDoctorId());
            pstmt.setInt(4, a.getDangerousPressureCounter());
            pstmt.setInt(5, a.getDangerousGlucoseCounter());
            pstmt.setInt(6, a.getDangerousHeartRateCounter());
            pstmt.setInt(7, a.getDangerousWeightCounter());
            pstmt.setString(8, a.getDate());
            pstmt.setString(9, a.getTime());
            pstmt.executeUpdate();

            alerts.add(a);
            success.run();
        } catch (SQLException e) {
            e.printStackTrace();
            fail.run();
        }
    }

    @Override
    public void update(MetricAlert a) {
        String sql = "UPDATE metric_alerts SET dangerous_pressure_counter = ?, dangerous_glucose_counter = ?, dangerous_heart_rate_counter = ?, dangerous_weight_counter = ?, date = ?, time = ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, a.getDangerousPressureCounter());
            pstmt.setInt(2, a.getDangerousGlucoseCounter());
            pstmt.setInt(3, a.getDangerousHeartRateCounter());
            pstmt.setInt(4, a.getDangerousWeightCounter());
            pstmt.setString(5, a.getDate());
            pstmt.setString(6, a.getTime());
            pstmt.setString(7, a.getId());
            pstmt.executeUpdate();

            alerts.remove(a);
            alerts.add(a);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(MetricAlert a) {
        String sql = "DELETE FROM metric_alerts WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, a.getId());
            pstmt.executeUpdate();
            alerts.remove(a);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private boolean dateUsed(MetricAlert a) {
        for (MetricAlert i : alerts) {
            if (i.getDate() != null && i.getDate().equals(a.getDate())) return true;
        }
        return false;
    }
}