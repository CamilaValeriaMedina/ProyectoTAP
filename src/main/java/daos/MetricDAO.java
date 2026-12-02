package daos;

import model.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import config.DatabaseConnection;
import java.sql.*;
import java.util.UUID;

public class MetricDAO implements DAO<Metric> {

    public static final int HEART_RATE = 0;
    public static final int PRESSURE = 1;
    public static final int GLUCOSE = 2;
    public static final int WEIGHT = 3;
    public static final int OXYGEN = 4;

    private final Connection conn;
    private final int type;
    private final ObservableList<Metric> metrics;
    private Class<? extends Metric> childClass;
    private String metricTypeName;
    private final Patient logged;

    public MetricDAO(Patient logged, int type) {
        this.conn = DatabaseConnection.getInstance().getConnection();
        this.type = type;
        this.metrics = FXCollections.observableArrayList();
        this.logged = logged;

        switch (type) {
            case HEART_RATE -> { metricTypeName = "HEART_RATE"; childClass = HeartRateMetric.class; }
            case PRESSURE   -> { metricTypeName = "PRESSURE";   childClass = PressureMetric.class; }
            case GLUCOSE    -> { metricTypeName = "GLUCOSE";    childClass = GlucoseMetric.class; }
            case WEIGHT     -> { metricTypeName = "WEIGHT";     childClass = WeightMetric.class; }
            case OXYGEN     -> { metricTypeName = "OXYGEN";     childClass = OxygenMetric.class; }
        }

        loadAll();
    }

    private void loadAll() {
        metrics.clear();
        String sql = "SELECT * FROM metrics WHERE user_id = ? AND metric_type = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, logged.getId());
            pstmt.setString(2, metricTypeName);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Metric m = instantiateMetric(rs);
                    if (m != null) metrics.add(m);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Metric instantiateMetric(ResultSet rs) throws SQLException {
        Metric m = switch (type) {
            case HEART_RATE -> new HeartRateMetric();
            case PRESSURE   -> new PressureMetric();
            case GLUCOSE    -> new GlucoseMetric();
            case WEIGHT     -> new WeightMetric();
            case OXYGEN     -> new OxygenMetric();
            default         -> null;
        };
        if (m == null) return null;

        m.setId(rs.getString("id"));
        m.setUserId(rs.getString("user_id"));
        m.setDate(rs.getString("date"));

        if (m instanceof PressureMetric pm) {
            pm.setSystolic(rs.getDouble("value1"));
            pm.setDiastolic(rs.getDouble("value2"));
        } else {
            m.setValue(rs.getDouble("value1"));
        }
        return m;
    }

    @Override
    public ObservableList<Metric> getAll() {
        return metrics;
    }

    public ObservableList<Metric> getByPatient(Patient patient) {
        ObservableList<Metric> patientMetrics = FXCollections.observableArrayList();
        for (Metric m : metrics) {
            if (m.getUserId().equals(patient.getId())) {
                patientMetrics.add(m);
            }
        }
        return patientMetrics;
    }

    @Override
    public Metric get(String id) {
        for (Metric i : metrics) {
            if (i.getId().equals(id)) return i;
        }
        return null;
    }

    @Override
    public void create(Metric m) {
        if (!childClass.isInstance(m)) {
            System.out.println("La medición no se pudo registrar ya que no es del tipo correcto.");
            return;
        }

        m.setId(UUID.randomUUID().toString());
        String sql = "INSERT INTO metrics (id, user_id, metric_type, value1, value2, date) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, m.getId());
            pstmt.setString(2, m.getUserId());
            pstmt.setString(3, metricTypeName);

            if (m instanceof PressureMetric pm) {
                pstmt.setDouble(4, pm.getSystolic());
                pstmt.setDouble(5, pm.getDiastolic());
            } else {
                pstmt.setDouble(4, m.getValue());
                pstmt.setDouble(5, 0);
            }
            pstmt.setString(6, m.getDate());
            pstmt.executeUpdate();

            metrics.add(m);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void update(Metric m) {
        if (!metrics.contains(m)) return;
        String sql = "UPDATE metrics SET value1 = ?, value2 = ?, date = ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (m instanceof PressureMetric pm) {
                pstmt.setDouble(1, pm.getSystolic());
                pstmt.setDouble(2, pm.getDiastolic());
            } else {
                pstmt.setDouble(1, m.getValue());
                pstmt.setDouble(2, 0);
            }
            pstmt.setString(3, m.getDate());
            pstmt.setString(4, m.getId());
            pstmt.executeUpdate();

            metrics.remove(m);
            metrics.add(m);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(Metric m) {
        if (!metrics.contains(m)) return;
        String sql = "DELETE FROM metrics WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, m.getId());
            pstmt.executeUpdate();
            metrics.remove(m);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}