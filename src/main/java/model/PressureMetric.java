package model;

/**
 * Medición de presión arterial, con valor sistólico y diastólico en mmHg.
 *
 * @author Camila Vedina
 * @version 1.1
 */
public class PressureMetric extends Metric {
    private int systolic;
    private int diastolic;

    /**
     * Crea una medición de presión arterial con la fecha y hora actuales.
     *
     * @param userId    identificador del paciente
     * @param systolic  presión sistólica en mmHg
     * @param diastolic presión diastólica en mmHg
     */
    public PressureMetric(String userId, int systolic, int diastolic) {
        super();
        this.userId = userId;
        this.systolic = systolic;
        this.diastolic = diastolic;
    }

    /** Crea una medición vacía (se usa al leer de la base de datos). */
    public PressureMetric() {}

    /** @return presión sistólica en mmHg */
    public int getSystolic() { return systolic; }

    /** @param systolic presión sistólica en mmHg */
    public void setSystolic(int systolic) { this.systolic = systolic; }

    /** @return presión diastólica en mmHg */
    public int getDiastolic() { return diastolic; }

    /** @param diastolic presión diastólica en mmHg */
    public void setDiastolic(int diastolic) { this.diastolic = diastolic; }

    @Override public String toString() { return super.toString() + " (presion arterial)"; }
}
