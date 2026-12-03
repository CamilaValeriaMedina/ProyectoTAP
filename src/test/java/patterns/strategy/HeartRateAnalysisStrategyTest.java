package patterns.strategy;

import model.HeartRateMetric;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de {@link HeartRateAnalysisStrategy}.
 */
@DisplayName("Estrategia de análisis de frecuencia cardiaca")
class HeartRateAnalysisStrategyTest {

    private HeartRateAnalysisStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new HeartRateAnalysisStrategy();
    }

    @Test
    @DisplayName("Clasifica cada lectura según el rango 50-120 BPM")
    void clasificaLecturas() {
        // valor, número esperado de lecturas peligrosas
        assertDangerous(49, 1);
        assertDangerous(50, 0);
        assertDangerous(80, 0);
        assertDangerous(120, 0);
        assertDangerous(121, 1);
    }

    /**
     * Analiza una sola lectura y comprueba cuántas lecturas peligrosas se detectan.
     */
    private void assertDangerous(int valor, int esperadas) {
        strategy.analyze(List.of(new HeartRateMetric("p1", valor)));
        assertEquals(esperadas, strategy.getDangerousCount(),
                "Lectura de " + valor + " BPM");
    }

    @Test
    @DisplayName("Un promedio menor a 60 BPM advierte frecuencia baja")
    void promedioBajo() {
        strategy.analyze(List.of(new HeartRateMetric("p1", 55), new HeartRateMetric("p1", 58)));
        assertEquals(56.5, strategy.getPrimaryAverage(), 0.001);
        assertTrue(strategy.getRecommendation().contains("baja"));
    }

    @Test
    @DisplayName("Valores normales dan recomendación estable")
    void valoresNormales() {
        strategy.analyze(List.of(new HeartRateMetric("p1", 72)));
        assertTrue(strategy.getRecommendation().contains("estable"));
    }
}
