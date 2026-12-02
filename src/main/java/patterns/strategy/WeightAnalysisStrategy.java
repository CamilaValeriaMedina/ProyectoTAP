package patterns.strategy;

import model.Metric;
import model.WeightMetric;
import java.util.ArrayList;
import java.util.List;

public class WeightAnalysisStrategy implements HealthAnalysisStrategy {

    private final List<WeightMetric> weightList = new ArrayList<>();
    private int dangerousCounter = 0;
    private double bmiAvg = 0;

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

    private boolean isDangerous(double bmi) {
        return (bmi >= 35 || bmi < 16);
    }

    @Override
    public int getDangerousCount() {
        return dangerousCounter;
    }

    @Override
    public double getPrimaryAverage() {
        return bmiAvg;
    }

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