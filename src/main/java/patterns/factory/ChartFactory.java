package patterns.factory;

import model.*;
import javafx.collections.ObservableList;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;

/**
 * Fábrica de gráficas de JavaFX (patrón Factory).
 * <p>
 * Centraliza la creación de las gráficas que se muestran en la aplicación:
 * <ul>
 *     <li>Gráficas de línea ({@link LineChart}) con la evolución de cada signo vital
 *     de un paciente.</li>
 *     <li>Gráfica de pastel ({@link PieChart}) con la distribución de usuarios
 *     del sistema para el panel del administrador.</li>
 * </ul>
 * Los controladores solo piden la gráfica que necesitan y no se preocupan
 * por cómo se configura cada una.
 *
 * @author Camila Medina
 * @version 1.1
 */
public class ChartFactory {

    /**
     * Tipos de gráfica de signos vitales que puede generar la fábrica.
     */
    public enum ChartType {
        /** Presión arterial (sistólica y diastólica). */
        PRESSURE,
        /** Glucosa en sangre. */
        GLUCOSE,
        /** Frecuencia cardiaca. */
        HEART_RATE,
        /** Peso corporal e índice de masa corporal. */
        WEIGHT,
        /** Saturación de oxígeno (SpO2). */
        OXYGEN
    }

    /**
     * Constructor privado: la clase solo tiene métodos estáticos
     * y no debe instanciarse.
     */
    private ChartFactory() {
    }

    /**
     * Genera un {@link LineChart} configurado y estilizado según el tipo de signo vital.
     *
     * @param type    tipo de signo vital que se va a graficar
     * @param metrics lista de mediciones del paciente; solo se toman en cuenta
     *                las que corresponden al tipo indicado
     * @return la gráfica de línea lista para agregarse a la interfaz
     */
    public static LineChart<String, Number> createChart(ChartType type, ObservableList<? extends Metric> metrics) {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Fecha / Hora");

        NumberAxis yAxis = new NumberAxis();
        LineChart<String, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setAnimated(false);
        lineChart.setCreateSymbols(true);
        // tamaño mínimo para que la gráfica no se vea recortada dentro de las pestañas
        lineChart.setMinHeight(380);
        lineChart.setPrefHeight(420);
        lineChart.setMaxWidth(Double.MAX_VALUE);

        switch (type) {
            case PRESSURE -> configurePressureChart(lineChart, yAxis, metrics);
            case GLUCOSE -> configureGlucoseChart(lineChart, yAxis, metrics);
            case HEART_RATE -> configureHeartRateChart(lineChart, yAxis, metrics);
            case WEIGHT -> configureWeightChart(lineChart, yAxis, metrics);
            case OXYGEN -> configureOxygenChart(lineChart, yAxis, metrics);
        }

        return lineChart;
    }

    /**
     * Genera una gráfica de pastel con la distribución de usuarios del sistema.
     * Se usa en el panel general del administrador.
     *
     * @param doctors  número de médicos activos
     * @param patients número de pacientes registrados
     * @param pending  número de solicitudes de médicos pendientes de aprobar
     * @return la gráfica de pastel lista para agregarse a la interfaz
     */
    public static PieChart createUsersPieChart(int doctors, int patients, int pending) {
        PieChart pieChart = new PieChart();
        pieChart.setTitle("Distribución de usuarios");
        pieChart.setAnimated(false);
        pieChart.setLabelsVisible(true);
        pieChart.setLegendVisible(true);
        pieChart.setPrefHeight(320);
        pieChart.getStyleClass().add("users-pie-chart");

        pieChart.getData().add(new PieChart.Data("Médicos (" + doctors + ")", doctors));
        pieChart.getData().add(new PieChart.Data("Pacientes (" + patients + ")", patients));
        pieChart.getData().add(new PieChart.Data("Solicitudes pendientes (" + pending + ")", pending));

        return pieChart;
    }

    /**
     * Configura la gráfica de presión arterial con dos series:
     * sistólica y diastólica.
     *
     * @param chart   gráfica a configurar
     * @param yAxis   eje vertical de la gráfica
     * @param metrics mediciones del paciente
     */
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

        chart.getData().add(systolicSeries);
        chart.getData().add(diastolicSeries);
    }

    /**
     * Configura la gráfica de glucosa.
     *
     * @param chart   gráfica a configurar
     * @param yAxis   eje vertical de la gráfica
     * @param metrics mediciones del paciente
     */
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

    /**
     * Configura la gráfica de frecuencia cardiaca.
     *
     * @param chart   gráfica a configurar
     * @param yAxis   eje vertical de la gráfica
     * @param metrics mediciones del paciente
     */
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

    /**
     * Configura la gráfica de peso con dos series: peso en kg e IMC.
     *
     * @param chart   gráfica a configurar
     * @param yAxis   eje vertical de la gráfica
     * @param metrics mediciones del paciente
     */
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

        chart.getData().add(weightSeries);
        chart.getData().add(bmiSeries);
    }

    /**
     * Configura la gráfica de saturación de oxígeno.
     *
     * @param chart   gráfica a configurar
     * @param yAxis   eje vertical de la gráfica
     * @param metrics mediciones del paciente
     */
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

    /**
     * Construye la etiqueta del eje X a partir de la fecha y la hora de la medición.
     *
     * @param m medición de la que se toma la fecha y la hora
     * @return texto con el formato "aaaa-mm-dd hh:mm", o solo la fecha si no hay hora
     */
    private static String formatLabel(Metric m) {
        String date = (m.getDate() != null) ? m.getDate() : "";
        String time = (m.getTime() != null && m.getTime().length() >= 5) ? m.getTime().substring(0, 5) : "";
        return time.isEmpty() ? date : date + " " + time;
    }
}
