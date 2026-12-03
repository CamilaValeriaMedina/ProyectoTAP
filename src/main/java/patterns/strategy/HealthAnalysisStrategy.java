package patterns.strategy;

import model.Metric;
import java.util.List;

/**
 * Estrategia de análisis de un signo vital (patrón Strategy).
 * <p>
 * Cada implementación sabe analizar un tipo de medición: calcula el promedio,
 * cuenta las lecturas peligrosas y genera una recomendación para el paciente.
 * {@link HealthTrendAnalyzer} usa estas estrategias de forma intercambiable.
 *
 * @author Camila Medina
 * @version 1.1
 */
public interface HealthAnalysisStrategy {

    /**
     * Analiza la lista de mediciones. Solo se toman en cuenta las mediciones
     * del tipo que maneja la estrategia; las demás se ignoran.
     * Cada llamada reinicia los resultados del análisis anterior.
     *
     * @param metrics mediciones del paciente (puede incluir varios tipos)
     */
    void analyze(List<Metric> metrics);

    /**
     * @return cuántas lecturas quedaron fuera del rango seguro en el último análisis
     */
    int getDangerousCount();

    /**
     * @return el promedio del valor principal del signo vital en el último análisis
     */
    double getPrimaryAverage();

    /**
     * @return una recomendación en texto según el resultado del último análisis
     */
    String getRecommendation();
}
