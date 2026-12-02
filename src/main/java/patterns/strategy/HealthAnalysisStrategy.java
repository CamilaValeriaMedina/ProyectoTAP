package patterns.strategy;

import model.Metric;
import java.util.List;

public interface HealthAnalysisStrategy {
    void analyze(List<Metric> metrics);
    int getDangerousCount();
    double getPrimaryAverage();
    String getRecommendation();
}
