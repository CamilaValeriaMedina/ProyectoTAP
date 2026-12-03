package model;

/**
 * Medición de saturación de oxígeno en sangre (SpO2), en porcentaje.
 *
 * @author Equipo ConsultasMedicas
 * @version 1.1
 */
public class OxygenMetric extends Metric {
    private int oxygen;

    /**
     * Crea una medición de oxígeno con la fecha y hora actuales.
     *
     * @param userId identificador del paciente
     * @param oxygen saturación de oxígeno en porcentaje (0 a 100)
     */
    public OxygenMetric(String userId, int oxygen) {
        super();
        this.userId = userId;
        this.oxygen = oxygen;
    }

    /** Crea una medición vacía (se usa al leer de la base de datos). */
    public OxygenMetric() {}

    /** @return saturación de oxígeno en porcentaje */
    public int getOxygen() { return oxygen; }

    /** @param oxygen saturación de oxígeno en porcentaje */
    public void setOxygen(int oxygen) { this.oxygen = oxygen; }

    @Override
    public String toString() {
        return super.toString() + " (oxígeno)";
    }
}
