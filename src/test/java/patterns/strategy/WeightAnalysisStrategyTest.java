package patterns.strategy;

import model.WeightMetric;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de {@link WeightAnalysisStrategy}.
 */
@DisplayName("Estrategia de análisis de peso / IMC")
class WeightAnalysisStrategyTest {

    private WeightAnalysisStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new WeightAnalysisStrategy();
    }

    @Test
    @DisplayName("Un IMC de 35 o más es peligroso")
    void imcMuyAltoEsPeligroso() {
        // 110 kg / 1.75^2 = 35.9
        strategy.analyze(List.of(new WeightMetric("p1", 175, 110)));
        assertEquals(1, strategy.getDangerousCount());
    }

    @Test
    @DisplayName("Un IMC normal no es peligroso y da recomendación estable")
    void imcNormal() {
        // 70 kg / 1.75^2 = 22.9
        strategy.analyze(List.of(new WeightMetric("p1", 175, 70)));
        assertEquals(0, strategy.getDangerousCount());
        assertTrue(strategy.getRecommendation().contains("rango estable"));
    }

    @Test
    @DisplayName("Un IMC promedio menor a 18.5 se considera bajo")
    void imcBajo() {
        // 50 kg / 1.70^2 = 17.3
        strategy.analyze(List.of(new WeightMetric("p1", 170, 50)));
        assertEquals(17.3, strategy.getPrimaryAverage(), 0.05);
        assertTrue(strategy.getRecommendation().contains("bajo"));
    }
}
