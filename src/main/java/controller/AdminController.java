package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

public class AdminController {

    @FXML private Label adminNameLabel, totalDoctorsLabel, totalPatientsLabel, pendingDoctorsLabel;
    @FXML private VBox dashboardSection, allDoctorsSection, allPatientsSection, pendingDoctorsSection;
    @FXML private VBox pendingDoctorsContainer, allDoctorsContainer, patientsContainer;
    @FXML private TextField searchDoctorField, searchPatientField;

    @FXML
    public void showDashboard() {
        switchSection(dashboardSection);
    }

    @FXML
    public void showAllDoctors() {
        switchSection(allDoctorsSection);
    }

    @FXML
    public void showAllPatients() {
        switchSection(allPatientsSection);
    }

    private void switchSection(VBox target) {
        dashboardSection.setVisible(target == dashboardSection);
        allDoctorsSection.setVisible(target == allDoctorsSection);
        allPatientsSection.setVisible(target == allPatientsSection);
    }

    @FXML public void filterDoctors() {}
    @FXML public void clearDoctorFilters() { searchDoctorField.clear(); }
    @FXML public void filterPatients() {}
    @FXML public void clearPatientFilters() { searchPatientField.clear(); }

    @FXML
    public void logout() throws IOException {
        Stage stage = (Stage) adminNameLabel.getScene().getWindow();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/ejemplo/consultasmedicas/view/authentication-view.fxml"));
        stage.setScene(new Scene(loader.load(), 1200, 760));
    }
}


