package patterns.strategy;

import model.OxygenMetric;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de {@link OxygenAnalysisStrategy}.
 */
@DisplayName("Estrategia de análisis de saturación de oxígeno")
class OxygenAnalysisStrategyTest {

    private OxygenAnalysisStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new OxygenAnalysisStrategy();
    }

    @Test
    @DisplayName("Una lectura menor a 90 % es peligrosa")
    void menorA90EsPeligrosa() {
        strategy.analyze(List.of(new OxygenMetric("p1", 89), new OxygenMetric("p1", 90)));
        assertEquals(1, strategy.getDangerousCount());
    }

    @Test
    @DisplayName("Dos lecturas bajas recomiendan evaluación médica")
    void dosLecturasBajas() {
        strategy.analyze(List.of(new OxygenMetric("p1", 85), new OxygenMetric("p1", 88)));
        assertTrue(strategy.getRecommendation().contains("evaluación médica"));
    }

    @Test
    @DisplayName("Un promedio entre 90 y 94 % se considera ligeramente bajo")
    void promedioLigeramenteBajo() {
        strategy.analyze(List.of(new OxygenMetric("p1", 92), new OxygenMetric("p1", 93)));
        assertEquals(0, strategy.getDangerousCount());
        assertTrue(strategy.getRecommendation().contains("ligeramente baja"));
    }

    @Test
    @DisplayName("Valores de 95 % o más están en rango óptimo")
    void rangoOptimo() {
        strategy.analyze(List.of(new OxygenMetric("p1", 97), new OxygenMetric("p1", 99)));
        assertEquals(98, strategy.getPrimaryAverage(), 0.001);
        assertTrue(strategy.getRecommendation().contains("óptimos"));
    }
}
