package patterns.factory;

import model.*;
import views.*;

public class MetricDisplayFactory {

    /**
     * Crea e inicializa el componente visual adecuado según el tipo concreto de Metric.
     */
    public static MetricDisplay createDisplay(Metric metric) {
        if (metric == null) {
            throw new IllegalArgumentException("La métrica no puede ser nula.");
        }

        if (metric instanceof PressureMetric pm) {
            return new PressureDisplay(pm);
        } else if (metric instanceof GlucoseMetric gm) {
            return new GlucoseDisplay(gm);
        } else if (metric instanceof HeartRateMetric hrm) {
            return new HeartRateDisplay(hrm);
        } else if (metric instanceof WeightMetric wm) {
            return new WeightDisplay(wm);
        } else if (metric instanceof OxygenMetric om) {
            return new OxygenDisplay(om);
        }

        throw new IllegalArgumentException("Tipo de métrica no soportado: " + metric.getClass().getSimpleName());
    }
}
