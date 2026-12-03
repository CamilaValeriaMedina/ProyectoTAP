package patterns.strategy;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de {@link HealthTrendAnalyzer} (contexto del patrón Strategy).
 */
@DisplayName("HealthTrendAnalyzer - análisis conjunto de signos vitales")
class HealthTrendAnalyzerTest {

    @Test
    @DisplayName("Registra las cinco estrategias")
    void registraEstrategias() {
        HealthTrendAnalyzer analyzer = new HealthTrendAnalyzer(FXCollections.observableArrayList());

        assertInstanceOf(PressureAnalysisStrategy.class, analyzer.getStrategy("PRESSURE"));
        assertInstanceOf(GlucoseAnalysisStrategy.class, analyzer.getStrategy("GLUCOSE"));
        assertInstanceOf(HeartRateAnalysisStrategy.class, analyzer.getStrategy("HEART_RATE"));
        assertInstanceOf(WeightAnalysisStrategy.class, analyzer.getStrategy("WEIGHT"));
        assertInstanceOf(OxygenAnalysisStrategy.class, analyzer.getStrategy("OXYGEN"));
        assertNull(analyzer.getStrategy("NO_EXISTE"));
    }

    @Test
    @DisplayName("Sin lecturas peligrosas no genera alerta")
    void sinPeligroNoHayAlerta() {
        ObservableList<Metric> data = FXCollections.observableArrayList(
                new PressureMetric("p1", 120, 80),
                new GlucoseMetric("p1", 100));
        HealthTrendAnalyzer analyzer = new HealthTrendAnalyzer(data);

        assertFalse(analyzer.hasDangerousTendencies());
        assertNull(analyzer.getAlert("p1", "d1"));
    }

    @Test
    @DisplayName("Con lecturas peligrosas genera alerta con los contadores correctos")
    void conPeligroGeneraAlerta() {
        ObservableList<Metric> data = FXCollections.observableArrayList(
                new PressureMetric("p1", 170, 110),
                new GlucoseMetric("p1", 250),
                new GlucoseMetric("p1", 60),
                new HeartRateMetric("p1", 75));
        HealthTrendAnalyzer analyzer = new HealthTrendAnalyzer(data);

        assertTrue(analyzer.hasDangerousTendencies());

        MetricAlert alert = analyzer.getAlert("p1", "d1");
        assertNotNull(alert);
        assertEquals("p1", alert.getPatientId());
        assertEquals("d1", alert.getDoctorId());
        assertEquals(1, alert.getDangerousPressureCounter());
        assertEquals(2, alert.getDangerousGlucoseCounter());
        assertEquals(0, alert.getDangerousHeartRateCounter());
        assertEquals(3, alert.getAllDangerousTendencies());
    }

    @Test
    @DisplayName("Sin estrategia asignada, executeCurrentStrategy lanza excepción")
    void sinEstrategiaLanzaExcepcion() {
        HealthTrendAnalyzer analyzer = new HealthTrendAnalyzer(FXCollections.observableArrayList());
        assertThrows(IllegalStateException.class, analyzer::executeCurrentStrategy);
    }

    @Test
    @DisplayName("setStrategy permite cambiar la estrategia activa")
    void cambiarEstrategia() {
        ObservableList<Metric> data = FXCollections.observableArrayList(new OxygenMetric("p1", 98));
        HealthTrendAnalyzer analyzer = new HealthTrendAnalyzer(data);

        analyzer.setStrategy(new OxygenAnalysisStrategy());
        assertTrue(analyzer.executeCurrentStrategy().contains("óptimos"));

        analyzer.setStrategy(new GlucoseAnalysisStrategy());
        assertTrue(analyzer.executeCurrentStrategy().contains("No hay suficientes datos"));
    }
}
