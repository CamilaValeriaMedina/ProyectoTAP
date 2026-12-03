package model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de {@link WeightMetric}: cálculo del IMC.
 */
@DisplayName("WeightMetric - cálculo del IMC")
class WeightMetricTest {

    private static final double DELTA = 0.01;

    @Test
    @DisplayName("Calcula el IMC con peso y altura válidos")
    void calculaImcCorrectamente() {
        WeightMetric w = new WeightMetric("p1", 175, 70);
        // 70 / (1.75 * 1.75) = 22.857...
        assertEquals(22.86, w.getBmi(), DELTA);
    }

    @Test
    @DisplayName("Con altura 0 el IMC es 0 (no divide entre cero)")
    void alturaCeroDaImcCero() {
        WeightMetric w = new WeightMetric("p1", 0, 70);
        assertEquals(0, w.getBmi(), DELTA);
    }

    @Test
    @DisplayName("Al cambiar el peso se recalcula el IMC")
    void setWeightRecalculaImc() {
        WeightMetric w = new WeightMetric("p1", 180, 81);
        assertEquals(25.0, w.getBmi(), DELTA);

        w.setWeight(97);
        assertEquals(97, w.getWeight());
        assertEquals(29.94, w.getBmi(), DELTA);
    }

    @Test
    @DisplayName("Al cambiar la altura se recalcula el IMC")
    void setHeightRecalculaImc() {
        WeightMetric w = new WeightMetric();
        w.setWeight(64);
        w.setHeight(160);
        assertEquals(160, w.getHeight());
        assertEquals(25.0, w.getBmi(), DELTA);
    }
}
