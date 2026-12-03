package patterns.strategy;

import model.Metric;
import model.OxygenMetric;
import java.util.ArrayList;
import java.util.List;

/**
 * Estrategia que analiza las mediciones de saturación de oxígeno (SpO2).
 * <p>
 * Una lectura es peligrosa si es menor a 90 %.
 *
 * @author Camila Medina
 * @version 1.1
 */
public class OxygenAnalysisStrategy implements HealthAnalysisStrategy {

    private final List<OxygenMetric> oxygenList = new ArrayList<>();
    private int dangerousCounter = 0;
    private double oxygenAvg = 0;

    /**
     * {@inheritDoc}
     */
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

    /**
     * Indica si una lectura está fuera del rango seguro.
     *
     * @param oxygen saturación de oxígeno en porcentaje
     * @return {@code true} si la lectura es peligrosa
     */
    private boolean isDangerous(double oxygen) {
        return oxygen < 90;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getDangerousCount() {
        return dangerousCounter;
    }

    /**
     * @return el promedio de saturación de oxígeno
     */
    @Override
    public double getPrimaryAverage() {
        return oxygenAvg;
    }

    /**
     * {@inheritDoc}
     */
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