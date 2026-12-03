package model;

/**
 * Medición de frecuencia cardiaca, en latidos por minuto (BPM).
 *
 * @author Camila Medina
 * @version 1.1
 */
public class HeartRateMetric extends Metric {
    private int heartRate;

    /**
     * Crea una medición de frecuencia cardiaca con la fecha y hora actuales.
     *
     * @param userId    identificador del paciente
     * @param heartRate frecuencia cardiaca en BPM
     */
    public HeartRateMetric(String userId, int heartRate) {
        super();
        this.userId = userId;
        this.heartRate = heartRate;
    }

    /** Crea una medición vacía (se usa al leer de la base de datos). */
    public HeartRateMetric() {}

    /** @return frecuencia cardiaca en BPM */
    public int getHeartRate() { return heartRate; }

    /** @param heartRate frecuencia cardiaca en BPM */
    public void setHeartRate(int heartRate) { this.heartRate = heartRate; }

    @Override public String toString() { return super.toString() + " (Frecuencia cardiaca)"; }
}
