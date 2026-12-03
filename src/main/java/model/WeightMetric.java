package model;

/**
 * Medición de peso corporal. Además del peso y la altura, calcula
 * automáticamente el índice de masa corporal (IMC).
 * <p>
 * Fórmula: IMC = peso (kg) / altura (m)<sup>2</sup>
 *
 * @author Camila Medina
 * @version 1.1
 */
public class WeightMetric extends Metric {
    private int weight;
    private int height;
    private double bmi;

    /**
     * Crea una medición de peso con la fecha y hora actuales y calcula el IMC.
     *
     * @param userId identificador del paciente
     * @param height altura en centímetros
     * @param weight peso en kilogramos
     */
    public WeightMetric(String userId, int height, int weight) {
        super();
        this.userId = userId;
        this.weight = weight;
        this.height = height;
        calculateBmi();
    }

    /** Crea una medición vacía (se usa al leer de la base de datos). */
    public WeightMetric() {}

    /**
     * Calcula el IMC con el peso y la altura actuales.
     * Si la altura es 0 o negativa, el IMC queda en 0.
     */
    private void calculateBmi() {
        double mHeight = ((double) height) * 0.01;
        bmi = mHeight > 0 ? ((double) weight) / Math.pow(mHeight, 2) : 0;
    }

    /** @return peso en kilogramos */
    public int getWeight() { return weight; }

    /**
     * Cambia el peso y recalcula el IMC.
     *
     * @param weight peso en kilogramos
     */
    public void setWeight(int weight) { this.weight = weight; calculateBmi(); }

    /** @return altura en centímetros */
    public int getHeight() { return height; }

    /**
     * Cambia la altura y recalcula el IMC.
     *
     * @param height altura en centímetros
     */
    public void setHeight(int height) { this.height = height; calculateBmi(); }

    /** @return índice de masa corporal */
    public double getBmi() { return bmi; }

    /** @param bmi índice de masa corporal (normalmente se calcula solo) */
    public void setBmi(double bmi) { this.bmi = bmi; }

    @Override
    public String toString() {
        return super.toString() + " (peso/imc)";
    }
}
