package patterns.strategy;

import model.GlucoseMetric;
import model.Metric;
import model.PressureMetric;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de {@link PressureAnalysisStrategy}.
 */
@DisplayName("Estrategia de análisis de presión arterial")
class PressureAnalysisStrategyTest {

    private PressureAnalysisStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new PressureAnalysisStrategy();
    }

    @Test
    @DisplayName("Sin datos no hay lecturas peligrosas y lo indica en la recomendación")
    void sinDatos() {
        strategy.analyze(List.of());
        assertEquals(0, strategy.getDangerousCount());
        assertEquals(0, strategy.getPrimaryAverage());
        assertTrue(strategy.getRecommendation().contains("No hay suficientes datos"));
    }

    @Test
    @DisplayName("Calcula el promedio sistólico y diastólico")
    void calculaPromedios() {
        List<Metric> data = List.of(
                new PressureMetric("p1", 110, 70),
                new PressureMetric("p1", 130, 90));
        strategy.analyze(data);

        assertEquals(120, strategy.getPrimaryAverage(), 0.001);
        assertEquals(80, strategy.getDiastolicAverage(), 0.001);
    }

    @Test
    @DisplayName("Cuenta como peligrosas las lecturas fuera de rango")
    void cuentaLecturasPeligrosas() {
        List<Metric> data = List.of(
                new PressureMetric("p1", 120, 80),   // normal
                new PressureMetric("p1", 160, 95),   // sistólica alta
                new PressureMetric("p1", 75, 72));   // sistólica baja
        strategy.analyze(data);

        assertEquals(2, strategy.getDangerousCount());
    }

    @Test
    @DisplayName("Ignora mediciones que no son de presión")
    void ignoraOtrosTipos() {
        List<Metric> data = List.of(
                new GlucoseMetric("p1", 300),
                new PressureMetric("p1", 120, 80));
        strategy.analyze(data);

        assertEquals(0, strategy.getDangerousCount());
        assertEquals(120, strategy.getPrimaryAverage(), 0.001);
    }

    @Test
    @DisplayName("Tres o más lecturas peligrosas generan advertencia de monitoreo")
    void variasPeligrosas() {
        List<Metric> data = List.of(
                new PressureMetric("p1", 150, 95),
                new PressureMetric("p1", 155, 98),
                new PressureMetric("p1", 160, 105));
        strategy.analyze(data);

        assertTrue(strategy.getRecommendation().contains("fuera de rango"));
    }

    @Test
    @DisplayName("Lecturas normales dan recomendación de rango saludable")
    void lecturasNormales() {
        strategy.analyze(List.of(new PressureMetric("p1", 118, 78)));
        assertTrue(strategy.getRecommendation().contains("rangos saludables"));
    }
}
