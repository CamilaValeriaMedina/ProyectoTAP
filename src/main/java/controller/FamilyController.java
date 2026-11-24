package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

public class FamilyController {

    @FXML private Label familyNameLabel, patientCountLabel, lastAlertLabel;
    @FXML private VBox dashboardSection, patientsListSection, metricsSection, chartsSection;
    @FXML private VBox alertsContainer, patientsContainer;
    @FXML private VBox pressureMetricsContainer, glucoseMetricsContainer, heartRateMetricsContainer, weightMetricsContainer, oxygenMetricsContainer;
    @FXML private VBox pressureChartContainer, glucoseChartContainer, heartRateChartContainer, weightChartContainer, oxygenChartContainer;
    @FXML private TextField patientEmailField, searchPatientField;
    @FXML private PasswordField patientPasswordField;
    @FXML private ComboBox<String> patientSelector, patientChartSelector;
    @FXML private TabPane metricsTabPane, chartsTabPane;

    @FXML public void showDashboard() { switchSection(dashboardSection); }
    @FXML public void showPatientsList() { switchSection(patientsListSection); }
    @FXML public void showMetrics() { switchSection(metricsSection); }
    @FXML public void showCharts() { switchSection(chartsSection); }

    private void switchSection(VBox target) {
        dashboardSection.setVisible(target == dashboardSection);
        patientsListSection.setVisible(target == patientsListSection);
        metricsSection.setVisible(target == metricsSection);
        chartsSection.setVisible(target == chartsSection);
    }

    @FXML public void addPatient() {}
    @FXML public void filterPatients() {}
    @FXML public void clearFilter() { searchPatientField.clear(); }
    @FXML public void onPatientSelected() {}
    @FXML public void onPatientChartSelected() {}

    @FXML
    public void logout() throws IOException {
        Stage stage = (Stage) familyNameLabel.getScene().getWindow();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/ejemplo/consultasmedicas/view/authentication-view.fxml"));
        stage.setScene(new Scene(loader.load(), 1200, 760));
    }
}