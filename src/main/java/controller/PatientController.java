package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

public class PatientController {

    @FXML private Label patientNameLabel, assignedDoctorLabel, healthAlertLabel, requestInfoLabel, doctorNameLabel;
    @FXML private Label pressureRecommendationLabel, heartRateRecommendationLabel, glucoseRecommendationLabel, weightRecommendationLabel, oxygenRecommendationLabel;
    @FXML private Label weatherDescriptionLabel, temperatureLabel, maxTempLabel, minTempLabel, weatherRecommendationLabel;
    @FXML private VBox dashboardSection, historySection, chartsSection, doctorMonitoringSection;
    @FXML private VBox noDoctorWarning, registerMetricsSection, monitoringRequestForm;
    @FXML private HBox doctorInfoCard;
    @FXML private VBox heartRateMetricForm, pressureMetricForm, glucoseMetricForm, weightMetricForm, oxygenMetricForm;
    @FXML private VBox recentMetricsContainer, historyPressureContainer, historyHeartRateContainer, historyGlucoseContainer, historyWeightContainer, historyOxygenContainer;
    @FXML private VBox patientPressureChartContainer, patientHeartRateChartContainer, patientGlucoseChartContainer, patientWeightChartContainer, patientOxygenChartContainer, weatherChartContainer;
    @FXML private VBox prescriptionsContainer, doctorCommentsContainer;
    @FXML private ComboBox<String> metricTypeComboBox, doctorsComboBox;
    @FXML private TextField heartRateField, pressureSystolicField, pressureDiastolicField, glucoseField, weightField, heightField, oxygenField;
    @FXML private TabPane historyTab, chartsTab;

    @FXML
    public void initialize() {
        metricTypeComboBox.getItems().addAll(
                "Frecuencia Cardíaca",
                "Presión Arterial",
                "Glucosa",
                "Peso / IMC",
                "Oxígeno (SpO2)"
        );
        metricTypeComboBox.setValue("Frecuencia Cardíaca");
        showMetricForm("Frecuencia Cardíaca");

        metricTypeComboBox.setOnAction(e -> showMetricForm(metricTypeComboBox.getValue()));
    }

    private void showMetricForm(String type) {
        heartRateMetricForm.setVisible("Frecuencia Cardíaca".equals(type));
        pressureMetricForm.setVisible("Presión Arterial".equals(type));
        glucoseMetricForm.setVisible("Glucosa".equals(type));
        weightMetricForm.setVisible("Peso / IMC".equals(type));
        oxygenMetricForm.setVisible("Oxígeno (SpO2)".equals(type));
    }

    @FXML public void showDashboard() { switchSection(dashboardSection); }
    @FXML public void showHistory() { switchSection(historySection); }
    @FXML public void showCharts() { switchSection(chartsSection); }
    @FXML public void showDoctorMonitoring() { switchSection(doctorMonitoringSection); }

    private void switchSection(VBox target) {
        dashboardSection.setVisible(target == dashboardSection);
        historySection.setVisible(target == historySection);
        chartsSection.setVisible(target == chartsSection);
        doctorMonitoringSection.setVisible(target == doctorMonitoringSection);
    }

    @FXML public void saveHeartRate() {}
    @FXML public void savePressure() {}
    @FXML public void saveGlucose() {}
    @FXML public void saveWeight() {}
    @FXML public void saveOxygen() {}
    @FXML public void analyzeMetrics() {}
    @FXML public void sendMonitoringRequest() {}

    @FXML
    public void logout() throws IOException {
        Stage stage = (Stage) patientNameLabel.getScene().getWindow();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/ejemplo/consultasmedicas/view/authentication-view.fxml"));
        stage.setScene(new Scene(loader.load(), 1200, 760));
    }
}
