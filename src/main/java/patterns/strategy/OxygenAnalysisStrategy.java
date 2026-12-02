package patterns.strategy;

import model.Metric;
import model.OxygenMetric;
import java.util.ArrayList;
import java.util.List;

public class OxygenAnalysisStrategy implements HealthAnalysisStrategy {

    private final List<OxygenMetric> oxygenList = new ArrayList<>();
    private int dangerousCounter = 0;
    private double oxygenAvg = 0;

    @Override
    public void analyze(List<Metric> metrics) {
        oxygenList.clear();
        dangerousCounter = 0;
        oxygenAvg = 0;

        for (Metric m : metrics) {
            if (m instanceof OxygenMetric om) {
                oxygenList.add(om);
                double val = om.getOxygen(); // Ajusta a om.getSpO2() si tu modelo lo llama así
                oxygenAvg += val;

                if (isDangerous(val)) {
                    dangerousCounter++;
                }
            }
        }

        if (!oxygenList.isEmpty()) {
            oxygenAvg /= oxygenList.size();
        }
    }

    private boolean isDangerous(double oxygen) {
        return oxygen < 90;
    }

    @Override
    public int getDangerousCount() {
        return dangerousCounter;
    }

    @Override
    public double getPrimaryAverage() {
        return oxygenAvg;
    }

    @Override
    public String getRecommendation() {
        if (oxygenList.isEmpty()) {
            return "No hay suficientes datos de saturación de oxígeno.";
        }

        if (dangerousCounter >= 2) {
            return """
                Se detectaron múltiples lecturas bajas de oxigenación (SpO2 < 90%).
                Se recomienda evaluación médica inmediata.
                """;
        }

        if (oxygenAvg < 94) {
            return """
                La saturación de oxígeno promedio es ligeramente baja.
                Realiza ejercicios de respiración profunda y monitorea con frecuencia.
                """;
        }

        return """
            Los niveles de oxigenación en sangre se mantienen en rangos óptimos.
            """;
    }
}