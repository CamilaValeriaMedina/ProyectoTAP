package patterns.strategy;

import model.Metric;
import model.WeightMetric;
import java.util.ArrayList;
import java.util.List;

/**
 * Estrategia que analiza las mediciones de peso corporal (IMC).
 * <p>
 * Una lectura es peligrosa si el IMC es 35 o mayor, o menor a 16.
 *
 * @author Camila Medina
 * @version 1.1
 */
public class WeightAnalysisStrategy implements HealthAnalysisStrategy {

    private final List<WeightMetric> weightList = new ArrayList<>();
    private int dangerousCounter = 0;
    private double bmiAvg = 0;

    /**
     * {@inheritDoc}
     */
    @Override
    public void analyze(List<Metric> metrics) {
        weightList.clear();
        dangerousCounter = 0;
        bmiAvg = 0;

        for (Metric m : metrics) {
            if (m instanceof WeightMetric wm) {
                weightList.add(wm);
                bmiAvg += wm.getBmi();

                if (isDangerous(wm.getBmi())) {
                    dangerousCounter++;
                }
            }
        }

        if (!weightList.isEmpty()) {
            bmiAvg /= weightList.size();
        }
    }

    /**
     * Indica si una lectura está fuera del rango seguro.
     *
     * @param bmi índice de masa corporal
     * @return {@code true} si la lectura es peligrosa
     */
    private boolean isDangerous(double bmi) {
        return (bmi >= 35 || bmi < 16);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getDangerousCount() {
        return dangerousCounter;
    }

    /**
     * @return el promedio del IMC
     */
    @Override
    public double getPrimaryAverage() {
        return bmiAvg;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getRecommendation() {
        if (weightList.isEmpty()) {
            return "No hay suficientes datos de peso.";
        }

        if (dangerousCounter >= 3) {
            return """
                Se detectaron múltiples mediciones de IMC fuera de rango saludable.
                Considera ajustes alimenticios y actividad física.
                """;
        }

        if (bmiAvg >= 30) {
            return """
                El IMC promedio es elevado.
                Se recomienda actividad física moderada y alimentación balanceada.
                """;
        }

        if (bmiAvg < 18.5) {
            return """
                El IMC promedio se encuentra bajo.
                Considera mejorar la ingesta nutricional y seguimiento médico si es necesario.
                """;
        }

        return """
            El peso corporal se mantiene dentro de un rango estable.
            """;
    }
}