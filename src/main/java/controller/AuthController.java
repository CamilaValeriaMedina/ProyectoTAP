package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

public class AuthController {

    @FXML private Label aboutUsLabel;
    @FXML private Button showLoginBtn, showDoctorRegisterBtn, showPatientRegisterBtn, showFamilyRegisterBtn;
    @FXML private VBox userLoginForm, doctorRegisterForm, patientRegisterForm, familyRegisterForm;
    @FXML private TextField loginEmailField, doctorEmailField, doctorNameField, doctorSpecializationField;
    @FXML private TextField patientEmailField, patientNameField, familyEmailField, familyNameField;
    @FXML private PasswordField loginPasswordField, doctorPasswordField, patientPasswordField, familyPasswordField;
    @FXML private Button loginBtn, registerDoctorBtn, registerPatientBtn, registerFamilyBtn;

    @FXML
    public void showLogin() {
        switchForm(userLoginForm);
    }

    @FXML
    public void showDoctorRegister() {
        switchForm(doctorRegisterForm);
    }

    @FXML
    public void showPatientRegister() {
        switchForm(patientRegisterForm);
    }

    @FXML
    public void showFamilyRegister() {
        switchForm(familyRegisterForm);
    }

    private void switchForm(VBox activeForm) {
        userLoginForm.setVisible(activeForm == userLoginForm);
        doctorRegisterForm.setVisible(activeForm == doctorRegisterForm);
        patientRegisterForm.setVisible(activeForm == patientRegisterForm);
        familyRegisterForm.setVisible(activeForm == familyRegisterForm);
    }

    @FXML
    public void login() throws IOException {
        String email = loginEmailField.getText() != null ? loginEmailField.getText().trim().toLowerCase() : "";
        String viewPath = "/com/ejemplo/consultasmedicas/view/patient-view.fxml";

        if (email.contains("admin")) {
            viewPath = "/com/ejemplo/consultasmedicas/view/admin-view.fxml";
        } else if (email.contains("doctor")) {
            viewPath = "/com/ejemplo/consultasmedicas/view/doctor-view.fxml";
        } else if (email.contains("family")) {
            viewPath = "/com/ejemplo/consultasmedicas/view/family-view.fxml";
        }

        Stage stage = (Stage) loginEmailField.getScene().getWindow();
        FXMLLoader loader = new FXMLLoader(getClass().getResource(viewPath));
        stage.setScene(new Scene(loader.load(), 1280, 800));
    }

    @FXML public void registerDoctor() {}
    @FXML public void registerPatient() {}
    @FXML public void registerFamily() {}
}
