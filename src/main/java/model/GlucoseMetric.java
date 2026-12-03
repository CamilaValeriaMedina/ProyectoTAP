package model;

/**
 * Medición de glucosa en sangre, en mg/dL.
 *
 * @author Camila Medina
 * @version 1.1
 */
public class GlucoseMetric extends Metric {
    private int glucose;

    /**
     * Crea una medición de glucosa con la fecha y hora actuales.
     *
     * @param userId  identificador del paciente
     * @param glucose nivel de glucosa en mg/dL
     */
    public GlucoseMetric(String userId, int glucose) {
        super();
        this.userId = userId;
        this.glucose = glucose;
    }

    /** Crea una medición vacía (se usa al leer de la base de datos). */
    public GlucoseMetric() {}

    /** @return nivel de glucosa en mg/dL */
    public int getGlucose() { return glucose; }

    /** @param glucose nivel de glucosa en mg/dL */
    public void setGlucose(int glucose) { this.glucose = glucose; }

    @Override public String toString() { return super.toString() + " (glucosa)"; }
}
