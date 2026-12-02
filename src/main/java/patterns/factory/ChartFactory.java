package patterns.factory;

import model.*;
import javafx.collections.ObservableList;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;

public class ChartFactory {

    public enum ChartType {
        PRESSURE,
        GLUCOSE,
        HEART_RATE,
        WEIGHT,
        OXYGEN
    }

    /**
     * Genera un LineChart de JavaFX configurado y estilizado según el tipo de signo vital.
     */
    public static LineChart<String, Number> createChart(ChartType type, ObservableList<? extends Metric> metrics) {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Fecha / Hora");

        NumberAxis yAxis = new NumberAxis();
        LineChart<String, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setAnimated(false);
        lineChart.setCreateSymbols(true);

        switch (type) {
            case PRESSURE -> configurePressureChart(lineChart, yAxis, metrics);
            case GLUCOSE -> configureGlucoseChart(lineChart, yAxis, metrics);
            case HEART_RATE -> configureHeartRateChart(lineChart, yAxis, metrics);
            case WEIGHT -> configureWeightChart(lineChart, yAxis, metrics);
            case OXYGEN -> configureOxygenChart(lineChart, yAxis, metrics);
        }

        return lineChart;
    }

    private static void configurePressureChart(LineChart<String, Number> chart, NumberAxis yAxis, ObservableList<? extends Metric> metrics) {
        chart.setTitle("Evolución de Presión Arterial");
        yAxis.setLabel("mmHg");
        chart.getStyleClass().add("pressure-chart");

        XYChart.Series<String, Number> systolicSeries = new XYChart.Series<>();
        systolicSeries.setName("Sistólica");

        XYChart.Series<String, Number> diastolicSeries = new XYChart.Series<>();
        diastolicSeries.setName("Diastólica");

        for (Metric m : metrics) {
            if (m instanceof PressureMetric pm) {
                String label = formatLabel(pm);
                systolicSeries.getData().add(new XYChart.Data<>(label, pm.getSystolic()));
                diastolicSeries.getData().add(new XYChart.Data<>(label, pm.getDiastolic()));
            }
        }

        chart.getData().addAll(systolicSeries, diastolicSeries);
    }

    private static void configureGlucoseChart(LineChart<String, Number> chart, NumberAxis yAxis, ObservableList<? extends Metric> metrics) {
        chart.setTitle("Evolución de Glucosa");
        yAxis.setLabel("mg/dL");
        chart.getStyleClass().add("glucose-chart");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Glucosa");

        for (Metric m : metrics) {
            if (m instanceof GlucoseMetric gm) {
                series.getData().add(new XYChart.Data<>(formatLabel(gm), gm.getGlucose()));
            }
        }

        chart.getData().add(series);
    }

    private static void configureHeartRateChart(LineChart<String, Number> chart, NumberAxis yAxis, ObservableList<? extends Metric> metrics) {
        chart.setTitle("Evolución de Frecuencia Cardíaca");
        yAxis.setLabel("BPM");
        chart.getStyleClass().add("heart-rate-chart");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Frecuencia Cardíaca");

        for (Metric m : metrics) {
            if (m instanceof HeartRateMetric hrm) {
                series.getData().add(new XYChart.Data<>(formatLabel(hrm), hrm.getHeartRate()));
            }
        }

        chart.getData().add(series);
    }

    private static void configureWeightChart(LineChart<String, Number> chart, NumberAxis yAxis, ObservableList<? extends Metric> metrics) {
        chart.setTitle("Evolución de Peso / IMC");
        yAxis.setLabel("kg / IMC");
        chart.getStyleClass().add("weight-chart");

        XYChart.Series<String, Number> weightSeries = new XYChart.Series<>();
        weightSeries.setName("Peso (kg)");

        XYChart.Series<String, Number> bmiSeries = new XYChart.Series<>();
        bmiSeries.setName("IMC");

        for (Metric m : metrics) {
            if (m instanceof WeightMetric wm) {
                String label = formatLabel(wm);
                weightSeries.getData().add(new XYChart.Data<>(label, wm.getWeight()));
                bmiSeries.getData().add(new XYChart.Data<>(label, wm.getBmi()));
            }
        }

        chart.getData().addAll(weightSeries, bmiSeries);
    }

    private static void configureOxygenChart(LineChart<String, Number> chart, NumberAxis yAxis, ObservableList<? extends Metric> metrics) {
        chart.setTitle("Evolución de Saturación de Oxígeno");
        yAxis.setLabel("SpO2 (%)");
        chart.getStyleClass().add("oxygen-chart");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Oxígeno (SpO2)");

        for (Metric m : metrics) {
            if (m instanceof OxygenMetric om) {
                series.getData().add(new XYChart.Data<>(formatLabel(om), om.getOxygen()));
            }
        }

        chart.getData().add(series);
    }

    private static String formatLabel(Metric m) {
        String date = (m.getDate() != null) ? m.getDate() : "";
        String time = (m.getTime() != null && m.getTime().length() >= 5) ? m.getTime().substring(0, 5) : "";
        return time.isEmpty() ? date : date + " " + time;
    }
}