package patterns.strategy;

import model.HeartRateMetric;
import model.Metric;
import java.util.ArrayList;
import java.util.List;

/**
 * Estrategia que analiza las mediciones de frecuencia cardiaca.
 * <p>
 * Una lectura es peligrosa si es mayor a 120 BPM o menor a 50 BPM.
 *
 * @author Camila Medina
 * @version 1.1
 */
public class HeartRateAnalysisStrategy implements HealthAnalysisStrategy {

    private final List<HeartRateMetric> heartRateList = new ArrayList<>();
    private int dangerousCounter = 0;
    private double heartRateAvg = 0;

    /**
     * {@inheritDoc}
     */
    @Override
    public void analyze(List<Metric> metrics) {
        heartRateList.clear();
        dangerousCounter = 0;
        heartRateAvg = 0;

        for (Metric m : metrics) {
            if (m instanceof HeartRateMetric hrm) {
                heartRateList.add(hrm);
                heartRateAvg += hrm.getHeartRate();

                if (isDangerous(hrm.getHeartRate())) {
                    dangerousCounter++;
                }
            }
        }

        if (!heartRateList.isEmpty()) {
            heartRateAvg /= heartRateList.size();
        }
    }

    /**
     * Indica si una lectura está fuera del rango seguro.
     *
     * @param heartRate frecuencia cardiaca en BPM
     * @return {@code true} si la lectura es peligrosa
     */
    private boolean isDangerous(double heartRate) {
        return (heartRate > 120 || heartRate < 50);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getDangerousCount() {
        return dangerousCounter;
    }

    /**
     * @return el promedio de frecuencia cardiaca en BPM
     */
    @Override
    public double getPrimaryAverage() {
        return heartRateAvg;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getRecommendation() {
        if (heartRateList.isEmpty()) {
            return "No hay suficientes datos de ritmo cardiaco.";
        }

        if (dangerousCounter >= 3) {
            return """
                Se detectaron múltiples variaciones importantes en la frecuencia cardiaca.
                Se recomienda descanso y monitoreo frecuente.
                """;
        }

        if (heartRateAvg > 100) {
            return """
                La frecuencia cardiaca promedio es elevada.
                Evita esfuerzos intensos y considera periodos de descanso.
                """;
        }

        if (heartRateAvg < 60) {
            return """
                La frecuencia cardiaca promedio es baja.
                Mantente alerta a síntomas como mareos o fatiga.
                """;
        }

        return """
            La frecuencia cardiaca se mantiene estable dentro de valores normales.
            """;
    }
}
