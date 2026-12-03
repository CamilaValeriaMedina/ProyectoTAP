package patterns.strategy;

import model.Metric;
import model.PressureMetric;
import java.util.ArrayList;
import java.util.List;

/**
 * Estrategia que analiza las mediciones de presión arterial.
 * <p>
 * Una lectura es peligrosa si la sistólica es mayor a 140 o menor a 80 mmHg, o si la diastólica es mayor a 100 o menor a 70 mmHg.
 *
 * @author Camila Medina
 * @version 1.1
 */
public class PressureAnalysisStrategy implements HealthAnalysisStrategy {

    private final List<PressureMetric> pressureList = new ArrayList<>();
    private int dangerousCounter = 0;
    private double systolicAvg = 0;
    private double diastolicAvg = 0;

    /**
     * {@inheritDoc}
     */
    @Override
    public void analyze(List<Metric> metrics) {
        pressureList.clear();
        dangerousCounter = 0;
        systolicAvg = 0;
        diastolicAvg = 0;

        for (Metric m : metrics) {
            if (m instanceof PressureMetric pm) {
                pressureList.add(pm);
                systolicAvg += pm.getSystolic();
                diastolicAvg += pm.getDiastolic();

                if (isDangerous(pm.getSystolic(), pm.getDiastolic())) {
                    dangerousCounter++;
                }
            }
        }

        if (!pressureList.isEmpty()) {
            systolicAvg /= pressureList.size();
            diastolicAvg /= pressureList.size();
        }
    }

    /**
     * Indica si una lectura de presión está fuera del rango seguro.
     *
     * @param systolic  presión sistólica en mmHg
     * @param diastolic presión diastólica en mmHg
     * @return {@code true} si la lectura es peligrosa
     */
    private boolean isDangerous(double systolic, double diastolic) {
        return (systolic > 140 || diastolic > 100 || systolic < 80 || diastolic < 70);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getDangerousCount() {
        return dangerousCounter;
    }

    /**
     * @return el promedio de presión sistólica en mmHg
     */
    @Override
    public double getPrimaryAverage() {
        return systolicAvg;
    }

    /**
     * @return el promedio de presión diastólica en mmHg
     */
    public double getDiastolicAverage() {
        return diastolicAvg;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getRecommendation() {
        if (pressureList.isEmpty()) {
            return "No hay suficientes datos de presión arterial.";
        }

        if (dangerousCounter >= 3) {
            return """
                Se detectaron múltiples lecturas de presión fuera de rango.
                Se recomienda monitoreo frecuente, reducir consumo de sodio
                y consultar con su médico.
                """;
        }

        if (systolicAvg >= 140 || diastolicAvg >= 90) {
            return """
                La presión promedio se encuentra elevada.
                Procura disminuir el estrés, moderar el sodio
                y mantener hidratación adecuada.
                """;
        }

        if (systolicAvg < 90 || diastolicAvg < 60) {
            return """
                La presión promedio se encuentra baja.
                Evita cambios bruscos de posición y mantén buena hidratación.
                """;
        }

        return """
            La presión arterial se mantiene dentro de rangos saludables.
            """;
    }
}
