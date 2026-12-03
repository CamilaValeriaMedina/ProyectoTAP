package daos;

import model.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import config.DatabaseConnection;
import java.sql.*;
import java.util.UUID;

/**
 * DAO de las mediciones de signos vitales (tabla {@code metrics}).
 * <p>
 * Cada instancia maneja un solo tipo de medición de un paciente, indicado
 * con las constantes {@link #HEART_RATE}, {@link #PRESSURE}, {@link #GLUCOSE},
 * {@link #WEIGHT} y {@link #OXYGEN}. Los valores se guardan en las columnas
 * genéricas {@code value1} y {@code value2}:
 * <ul>
 *     <li>Presión: value1 = sistólica, value2 = diastólica.</li>
 *     <li>Peso: value1 = peso (kg), value2 = altura (cm).</li>
 *     <li>Glucosa, frecuencia cardiaca y oxígeno: value1 = valor, value2 = 0.</li>
 * </ul>
 *
 * @author Camila Medina
 * @version 1.1
 */
public class MetricDAO implements DAO<Metric> {

    /** Tipo de medición: frecuencia cardiaca. */
    public static final int HEART_RATE = 0;
    /** Tipo de medición: presión arterial. */
    public static final int PRESSURE = 1;
    /** Tipo de medición: glucosa. */
    public static final int GLUCOSE = 2;
    /** Tipo de medición: peso e IMC. */
    public static final int WEIGHT = 3;
    /** Tipo de medición: saturación de oxígeno. */
    public static final int OXYGEN = 4;

    private final Connection conn;
    private final int type;
    private final ObservableList<Metric> metrics;
    private Class<? extends Metric> childClass;
    private String metricTypeName;
    private final Patient logged;

    /**
     * Crea el DAO y carga desde la base de datos las mediciones
     * del paciente y del tipo indicados.
     *
     * @param logged paciente dueño de las mediciones
     * @param type   tipo de medición (usar las constantes de esta clase)
     */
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

    /** Carga desde la base de datos todas las mediciones del paciente y del tipo del DAO. */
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

    /**
     * Convierte un valor DOUBLE de la base de datos al int que usan los modelos.
     * Se redondea en lugar de truncar (ej. 119.6 se convierte en 120).
     *
     * @param value valor leído de la base de datos
     * @return el valor redondeado al entero más cercano
     */
    private static int toInt(double value) {
        return (int) Math.round(value);
    }

    /**
     * Crea el objeto de medición correcto a partir de un registro de la tabla.
     *
     * @param rs registro actual del resultado de la consulta
     * @return la medición creada, o {@code null} si el tipo no es válido
     * @throws SQLException si hay un error al leer las columnas
     */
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

        double value1 = rs.getDouble("value1");
        double value2 = rs.getDouble("value2");

        // Cada subclase tiene su propio setter; Metric no tiene setValue().
        if (m instanceof PressureMetric pm) {
            pm.setSystolic(toInt(value1));
            pm.setDiastolic(toInt(value2));
        } else if (m instanceof GlucoseMetric gm) {
            gm.setGlucose(toInt(value1));
        } else if (m instanceof HeartRateMetric hrm) {
            hrm.setHeartRate(toInt(value1));
        } else if (m instanceof OxygenMetric om) {
            om.setOxygen(toInt(value1));
        } else if (m instanceof WeightMetric wm) {
            // value1 = peso (kg), value2 = altura (cm). El IMC se recalcula solo.
            wm.setHeight(toInt(value2));
            wm.setWeight(toInt(value1));
        }
        return m;
    }

    /**
     * Valor que se guarda en la columna value1.
     *
     * @param m medición
     * @return el valor principal de la medición
     */
    private static double getValue1(Metric m) {
        if (m instanceof PressureMetric pm)    return pm.getSystolic();
        if (m instanceof GlucoseMetric gm)     return gm.getGlucose();
        if (m instanceof HeartRateMetric hrm)  return hrm.getHeartRate();
        if (m instanceof OxygenMetric om)      return om.getOxygen();
        if (m instanceof WeightMetric wm)      return wm.getWeight();
        return 0;
    }

    /**
     * Valor que se guarda en la columna value2.
     *
     * @param m medición
     * @return el valor secundario (diastólica o altura), o 0 si no aplica
     */
    private static double getValue2(Metric m) {
        if (m instanceof PressureMetric pm) return pm.getDiastolic();
        if (m instanceof WeightMetric wm)   return wm.getHeight();
        return 0;
    }

    @Override
    public ObservableList<Metric> getAll() {
        return metrics;
    }

    /**
     * Filtra las mediciones cargadas que pertenecen a un paciente.
     *
     * @param patient paciente a buscar
     * @return nueva lista con las mediciones de ese paciente
     */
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

    /**
     * Guarda una medición nueva. Si la medición no es del tipo del DAO,
     * no se guarda.
     *
     * @param m medición a guardar
     */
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
            pstmt.setDouble(4, getValue1(m));
            pstmt.setDouble(5, getValue2(m));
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
            pstmt.setDouble(1, getValue1(m));
            pstmt.setDouble(2, getValue2(m));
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
