package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

public class DoctorController {

    @FXML private Label doctorNameLabel, doctorSpecializationLabel, totalPatientsLabel, activeAlertsLabel;
    @FXML private Label currentPatientCommentLabel, currentPatientMetricLabel, currentPatientChartLabel, currentPatientPrescriptionLabel;
    @FXML private VBox dashboardSection, patientsListSection, commentsSection, pendingRequestsSection;
    @FXML private VBox patientMetricsSection, patientChartsSection, prescriptionSection;
    @FXML private VBox alertsContainer, patientsListContainer, doctorCommentsContainer, requestsContainer;
    @FXML private VBox bloodPressureMetricContainer, glucoseMetricContainer, heartRateMetricContainer, weightMetricContainer, oxygenMetricContainer;
    @FXML private VBox bloodPressureChartContainer, glucoseChartContainer, heartRateChartContainer, weightChartContainer, oxygenChartContainer;
    @FXML private VBox prescriptionsContainer;
    @FXML private TextField searchPatientField, prescriptionNameField, prescriptionFrequencyField;
    @FXML private TextArea prescriptionInstructionsArea;
    @FXML private TabPane metricsTab, chartsTab;

    @FXML public void showDashboard() { switchSection(dashboardSection); }
    @FXML public void showPendingRequests() { switchSection(pendingRequestsSection); }
    @FXML public void showPatientsList() { switchSection(patientsListSection); }
    @FXML public void showCommentsSection() { switchSection(commentsSection); }
    @FXML public void showPatientMetrics() { switchSection(patientMetricsSection); }
    @FXML public void showPatientCharts() { switchSection(patientChartsSection); }
    @FXML public void showPrescriptions() { switchSection(prescriptionSection); }

    private void switchSection(VBox target) {
        dashboardSection.setVisible(target == dashboardSection);
        pendingRequestsSection.setVisible(target == pendingRequestsSection);
        patientsListSection.setVisible(target == patientsListSection);
        commentsSection.setVisible(target == commentsSection);
        patientMetricsSection.setVisible(target == patientMetricsSection);
        patientChartsSection.setVisible(target == patientChartsSection);
        prescriptionSection.setVisible(target == prescriptionSection);
    }

    @FXML public void filterPatientsList() {}
    @FXML public void removePatientsFilters() { searchPatientField.clear(); }
    @FXML public void filterComments() {}
    @FXML public void removeCommentsFilter() {}
    @FXML public void savePrescription() {}

    @FXML
    public void logout() throws IOException {
        Stage stage = (Stage) doctorNameLabel.getScene().getWindow();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/ejemplo/consultasmedicas/view/authentication-view.fxml"));
        stage.setScene(new Scene(loader.load(), 1200, 760));
    }
}
