package patterns.strategy;

import model.*;
import javafx.collections.ObservableList;
import model.Metric;
import model.MetricAlert;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Analizador de tendencias de salud de un paciente (contexto del patrón Strategy).
 * <p>
 * Registra una estrategia de análisis por cada signo vital y las ejecuta
 * sobre las mediciones recientes del paciente. Con los resultados puede
 * generar recomendaciones y una alerta para el médico si hay lecturas peligrosas.
 *
 * @author Camila Medina
 * @version 1.1
 * @see HealthAnalysisStrategy
 */
public class HealthTrendAnalyzer {

    private final ObservableList<Metric> recentMetrics;
    private final Map<String, HealthAnalysisStrategy> strategies;
    private HealthAnalysisStrategy currentStrategy;

    /**
     * Crea el analizador, registra las cinco estrategias y analiza
     * de inmediato las mediciones recibidas.
     *
     * @param recent mediciones recientes del paciente
     */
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
     *
     * @param strategy estrategia que se usará en {@link #executeCurrentStrategy()}
     */
    public void setStrategy(HealthAnalysisStrategy strategy) {
        this.currentStrategy = strategy;
    }

    /**
     * Ejecuta la estrategia activa sobre las métricas recientes.
     *
     * @return la recomendación generada por la estrategia activa
     * @throws IllegalStateException si no se ha asignado una estrategia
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

    /**
     * Obtiene una de las estrategias registradas.
     *
     * @param key clave del signo vital: PRESSURE, GLUCOSE, HEART_RATE, WEIGHT u OXYGEN
     * @return la estrategia correspondiente, o {@code null} si la clave no existe
     */
    public HealthAnalysisStrategy getStrategy(String key) {
        return strategies.get(key);
    }

    /**
     * @return {@code true} si alguna estrategia encontró al menos una lectura peligrosa
     */
    public boolean hasDangerousTendencies() {
        return strategies.values().stream()
                .anyMatch(s -> s.getDangerousCount() > 0);
    }

    /**
     * Crea una alerta para el médico con el número de lecturas peligrosas
     * de cada signo vital.
     *
     * @param patientId identificador del paciente
     * @param doctorId  identificador del médico que lo atiende
     * @return la alerta, o {@code null} si no hay lecturas peligrosas
     */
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

    /**
     * @return la recomendación de presión arterial
     */
    public String getPressureRecommendation() {
        return strategies.get("PRESSURE").getRecommendation();
    }

    /**
     * @return la recomendación de glucosa
     */
    public String getGlucoseRecommendation() {
        return strategies.get("GLUCOSE").getRecommendation();
    }

    /**
     * @return la recomendación de frecuencia cardiaca
     */
    public String getHeartRateRecommendation() {
        return strategies.get("HEART_RATE").getRecommendation();
    }

    /**
     * @return la recomendación de peso
     */
    public String getWeightRecommendation() {
        return strategies.get("WEIGHT").getRecommendation();
    }

    /**
     * @return la recomendación de oxígeno
     */
    public String getOxygenRecommendation() {
        return strategies.get("OXYGEN").getRecommendation();
    }
}