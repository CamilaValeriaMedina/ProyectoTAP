package patterns.strategy;

import model.GlucoseMetric;
import model.Metric;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de {@link GlucoseAnalysisStrategy}.
 */
@DisplayName("Estrategia de análisis de glucosa")
class GlucoseAnalysisStrategyTest {

    private GlucoseAnalysisStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new GlucoseAnalysisStrategy();
    }

    @Test
    @DisplayName("Clasifica cada lectura según el rango 70-200 mg/dL")
    void clasificaLecturas() {
        // valor, número esperado de lecturas peligrosas
        assertDangerous(69, 1);
        assertDangerous(70, 0);
        assertDangerous(120, 0);
        assertDangerous(200, 0);
        assertDangerous(201, 1);
    }

    /**
     * Analiza una sola lectura y comprueba cuántas lecturas peligrosas se detectan.
     */
    private void assertDangerous(int valor, int esperadas) {
        strategy.analyze(List.of(new GlucoseMetric("p1", valor)));
        assertEquals(esperadas, strategy.getDangerousCount(),
                "Lectura de " + valor + " mg/dL");
    }

    @Test
    @DisplayName("Calcula el promedio de glucosa")
    void calculaPromedio() {
        List<Metric> data = List.of(
                new GlucoseMetric("p1", 90),
                new GlucoseMetric("p1", 110),
                new GlucoseMetric("p1", 130));
        strategy.analyze(data);
        assertEquals(110, strategy.getPrimaryAverage(), 0.001);
    }

    @Test
    @DisplayName("Un promedio mayor a 160 recomienda reducir azúcares")
    void promedioAlto() {
        strategy.analyze(List.of(new GlucoseMetric("p1", 170), new GlucoseMetric("p1", 180)));
        assertTrue(strategy.getRecommendation().contains("elevado"));
    }

    @Test
    @DisplayName("Cada análisis reinicia los resultados anteriores")
    void analizarDosVecesReinicia() {
        strategy.analyze(List.of(new GlucoseMetric("p1", 300)));
        assertEquals(1, strategy.getDangerousCount());

        strategy.analyze(List.of(new GlucoseMetric("p1", 100)));
        assertEquals(0, strategy.getDangerousCount());
        assertEquals(100, strategy.getPrimaryAverage(), 0.001);
    }
}
