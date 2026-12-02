package patterns.strategy;

import model.GlucoseMetric;
import model.Metric;
import java.util.ArrayList;
import java.util.List;

public class GlucoseAnalysisStrategy implements HealthAnalysisStrategy {

    private final List<GlucoseMetric> glucoseList = new ArrayList<>();
    private int dangerousCounter = 0;
    private double glucoseAvg = 0;

    @Override
    public void analyze(List<Metric> metrics) {
        glucoseList.clear();
        dangerousCounter = 0;
        glucoseAvg = 0;

        for (Metric m : metrics) {
            if (m instanceof GlucoseMetric gm) {
                glucoseList.add(gm);
                glucoseAvg += gm.getGlucose();

                if (isDangerous(gm.getGlucose())) {
                    dangerousCounter++;
                }
            }
        }

        if (!glucoseList.isEmpty()) {
            glucoseAvg /= glucoseList.size();
        }
    }

    private boolean isDangerous(double glucose) {
        return (glucose > 200 || glucose < 70);
    }

    @Override
    public int getDangerousCount() {
        return dangerousCounter;
    }

    @Override
    public double getPrimaryAverage() {
        return glucoseAvg;
    }

    @Override
    public String getRecommendation() {
        if (glucoseList.isEmpty()) {
            return "No hay suficientes datos de glucosa.";
        }

        if (dangerousCounter >= 3) {
            return """
                Se detectaron varias lecturas irregulares de glucosa.
                Se recomienda monitoreo continuo y mantener control alimenticio.
                """;
        }

        if (glucoseAvg > 160) {
            return """
                El promedio de glucosa es elevado.
                Reduce azúcares simples y mantén horarios de alimentación consistentes.
                """;
        }

        if (glucoseAvg < 80) {
            return """
                El promedio de glucosa es bajo.
                Evita ayunos prolongados y mantén comidas regulares.
                """;
        }

        return """
            Los niveles de glucosa se mantienen estables.
            Continúa con hábitos saludables.
            """;
    }
}