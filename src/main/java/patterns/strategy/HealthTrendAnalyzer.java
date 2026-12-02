package patterns.strategy;

import model.*;
import javafx.collections.ObservableList;
import model.Metric;
import model.MetricAlert;
import java.util.LinkedHashMap;
import java.util.Map;

public class HealthTrendAnalyzer {

    private final ObservableList<Metric> recentMetrics;
    private final Map<String, HealthAnalysisStrategy> strategies;
    private HealthAnalysisStrategy currentStrategy;

    public HealthTrendAnalyzer(ObservableList<Metric> recent) {
        this.recentMetrics = recent;
        this.strategies = new LinkedHashMap<>();

        // estrategias disponibles
        strategies.put("PRESSURE", new PressureAnalysisStrategy());
        strategies.put("GLUCOSE", new GlucoseAnalysisStrategy());
        strategies.put("HEART_RATE", new HeartRateAnalysisStrategy());
        strategies.put("WEIGHT", new WeightAnalysisStrategy());
        strategies.put("OXYGEN", new OxygenAnalysisStrategy());

        analyzeAll();
    }

    /**
     * Permite cambiar dinámicamente la estrategia activa (Patrón Strategy).
     */
    public void setStrategy(HealthAnalysisStrategy strategy) {
        this.currentStrategy = strategy;
    }

    /**
     * Ejecuta la estrategia activa sobre las métricas recientes.
     */
    public String executeCurrentStrategy() {
        if (currentStrategy == null) {
            throw new IllegalStateException("No se ha asignado una estrategia de análisis.");
        }
        currentStrategy.analyze(recentMetrics);
        return currentStrategy.getRecommendation();
    }

    /**
     * Ejecuta todas las estrategias registradas sobre el historial reciente.
     */
    public void analyzeAll() {
        for (HealthAnalysisStrategy strategy : strategies.values()) {
            strategy.analyze(recentMetrics);
        }
    }

    public HealthAnalysisStrategy getStrategy(String key) {
        return strategies.get(key);
    }

    public boolean hasDangerousTendencies() {
        return strategies.values().stream()
                .anyMatch(s -> s.getDangerousCount() > 0);
    }

    public MetricAlert getAlert(String patientId, String doctorId) {
        if (!hasDangerousTendencies()) return null;

        return new MetricAlert.Builder()
                .patientId(patientId)
                .doctorId(doctorId)
                .dangerousPressureCounter(strategies.get("PRESSURE").getDangerousCount())
                .dangerousGlucoseCounter(strategies.get("GLUCOSE").getDangerousCount())
                .dangerousHeartRateCounter(strategies.get("HEART_RATE").getDangerousCount())
                .dangerousWeightCounter(strategies.get("WEIGHT").getDangerousCount())
                .build();
    }

    // métodos para compatibilidad con controladores y vistas.

    public String getPressureRecommendation() {
        return strategies.get("PRESSURE").getRecommendation();
    }

    public String getGlucoseRecommendation() {
        return strategies.get("GLUCOSE").getRecommendation();
    }

    public String getHeartRateRecommendation() {
        return strategies.get("HEART_RATE").getRecommendation();
    }

    public String getWeightRecommendation() {
        return strategies.get("WEIGHT").getRecommendation();
    }

    public String getOxygenRecommendation() {
        return strategies.get("OXYGEN").getRecommendation();
    }
}