package controller;

import daos.*;
import model.*;
import alerta.AlertUtil;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

public class AuthenticationController {

    private static final String VIEW_PATH = "/com/ejemplo/consultasmedicas/view/";

    private final String aboutUs =
            "Somos una plataforma colaborativa enfocada en el monitoreo y seguimiento de enfermedades crónicas.";

    public StackPane formsSection;
    public Label aboutUsLabel;
    public Button showPatientRegisterBtn;
    public Button showDoctorRegisterBtn;
    public Button showFamilyRegisterBtn;
    public Button showLoginBtn;

    // Formulario de registro para doctor
    public VBox doctorRegisterForm;
    public TextField doctorEmailField;
    public TextField doctorNameField;
    public TextField doctorSpecializationField;
    public TextField doctorLicenseField;
    public PasswordField doctorPasswordField;
    public Button registerDoctorBtn;

    // Formulario de registro para paciente
    public VBox patientRegisterForm;
    public TextField patientEmailField;
    public TextField patientNameField;
    public TextField patientAgeField;       // Opcional si está en el FXML
    public ComboBox<String> patientGenderBox; // Opcional si está en el FXML
    public PasswordField patientPasswordField;
    public Button registerPatientBtn;

    // Formulario de login
    public VBox userLoginForm;
    public TextField loginEmailField;
    public PasswordField loginPasswordField;
    public Button loginBtn;

    // Formulario de registro de familiar
    public VBox familyRegisterForm;
    public TextField familyEmailField;
    public TextField familyNameField;
    public PasswordField familyPasswordField;
    public Button registerFamilyBtn;

    // DAOs
    private DoctorDAO doctorDAO;
    private PatientDAO patientDAO;
    private FamilyMemberDAO familyDAO;
    private AdminDAO adminDAO;
    private DoctorAccountRequestDAO requestDAO;

    private ObservableList<Doctor> doctors;
    private ObservableList<Patient> patients;
    private ObservableList<FamilyMember> familyMembers;
    private ObservableList<Admin> admins;

    public void initialize() {
        aboutUsLabel.setText(aboutUs);
        showForm(userLoginForm);

        patientDAO = new PatientDAO();
        doctorDAO = new DoctorDAO();
        familyDAO = new FamilyMemberDAO();
        adminDAO = new AdminDAO();
        requestDAO = new DoctorAccountRequestDAO(doctorDAO.getAll());

        doctors = doctorDAO.getAll();
        patients = patientDAO.getAll();
        familyMembers = familyDAO.getAll();
        admins = adminDAO.getAll();
    }

    /********************* MOSTRAR FORMULARIOS *******************************/

    public void showDoctorRegister(ActionEvent actionEvent) { showForm(doctorRegisterForm); }
    public void showPatientRegister(ActionEvent actionEvent) { showForm(patientRegisterForm); }
    public void showFamilyRegister(ActionEvent actionEvent) { showForm(familyRegisterForm); }
    public void showLogin(ActionEvent actionEvent) { showForm(userLoginForm); }

    private void showForm(Node showed) {
        for (Node i : formsSection.getChildren()) {
            i.setManaged(false);
            i.setVisible(false);
        }
        showed.setVisible(true);
        showed.setManaged(true);
    }

    /********************* REGISTRO DE USUARIOS ******************************/

    private boolean emptyStr(String str) {
        return str == null || str.trim().isEmpty();
    }

    public void registerDoctor(ActionEvent actionEvent) {
        String email = doctorEmailField.getText().trim();
        String password = doctorPasswordField.getText();
        String name = doctorNameField.getText().trim();
        String specialty = doctorSpecializationField.getText().trim();
        String licenseNumber = (doctorLicenseField != null) ? doctorLicenseField.getText().trim() : "";

        if (emptyStr(email) || emptyStr(name) || emptyStr(password) || emptyStr(specialty) || emptyStr(licenseNumber)) {
            AlertUtil.showErrorAlert("Campos vacíos", "Por favor rellene todos los campos, incluyendo especialidad y número de licencia.");
            return;
        }

        DoctorAccountRequest r = new DoctorAccountRequest();
        r.setEmail(email);
        r.setPassword(password);
        r.setName(name);
        r.setSpecialty(specialty);
        r.setLicenseNumber(licenseNumber);

        cleanDoctorForm();

        requestDAO.create(r,
                () -> Platform.runLater(() -> AlertUtil.showInfoAlert("Solicitud creada.", "Se ha enviado una solicitud para crear tu cuenta de médico.")),
                () -> Platform.runLater(() -> AlertUtil.showErrorAlert("Error al crear solicitud.", "La solicitud no fue creada. Compruebe que la contraseña tenga entre 6 y 24 caracteres (letras y números) y que su email sea correcto.")),
                () -> Platform.runLater(() -> AlertUtil.showErrorAlert("Email en uso.", "El email indicado ya se encuentra en uso. Por favor utilice otro."))
        );
    }

    private void cleanDoctorForm() {
        doctorEmailField.clear();
        doctorPasswordField.clear();
        doctorNameField.clear();
        doctorSpecializationField.clear();
        if (doctorLicenseField != null) doctorLicenseField.clear();
    }

    public void registerPatient(ActionEvent actionEvent) {
        String email = patientEmailField.getText().trim();
        String password = patientPasswordField.getText();
        String name = patientNameField.getText().trim();

        if (emptyStr(email) || emptyStr(name) || emptyStr(password)) {
            AlertUtil.showErrorAlert("Campos vacíos", "Por favor rellene todos los campos.");
            return;
        }

        int age = 0;
        if (patientAgeField != null && !emptyStr(patientAgeField.getText())) {
            try {
                age = Integer.parseInt(patientAgeField.getText().trim());
            } catch (NumberFormatException e) {
                AlertUtil.showErrorAlert("Edad inválida", "Ingrese un número válido para la edad.");
                return;
            }
        }

        String gender = (patientGenderBox != null && patientGenderBox.getValue() != null)
                ? patientGenderBox.getValue() : "";

        // Ajustado al constructor exacto de tu clase Patient (7 parámetros)
        Patient p = new Patient(email, password, name, "", "", age, gender);
        cleanPatientForm();

        patientDAO.create(p,
                () -> Platform.runLater(() -> AlertUtil.showInfoAlert("Paciente creado.", "Paciente registrado. Inicie sesión para entrar.")),
                () -> Platform.runLater(() -> AlertUtil.showErrorAlert("Error al crear paciente.", "El paciente no fue creado. Compruebe que la contraseña tenga entre 6 y 24 caracteres y que su email sea correcto.")),
                () -> Platform.runLater(() -> AlertUtil.showErrorAlert("Email en uso.", "El email indicado ya se encuentra en uso. Por favor utilice otro."))
        );
    }

    private void cleanPatientForm() {
        patientEmailField.clear();
        patientNameField.clear();
        patientPasswordField.clear();
        if (patientAgeField != null) patientAgeField.clear();
    }

    public void registerFamily(ActionEvent actionEvent) {
        String email = familyEmailField.getText().trim();
        String password = familyPasswordField.getText();
        String name = familyNameField.getText().trim();

        if (emptyStr(email) || emptyStr(name) || emptyStr(password)) {
            AlertUtil.showErrorAlert("Campos vacíos", "Por favor rellene todos los campos.");
            return;
        }

        FamilyMember f = new FamilyMember(email, password, name);
        cleanFamilyForm();

        familyDAO.create(f,
                () -> Platform.runLater(() -> AlertUtil.showInfoAlert("Familiar creado.", "Familiar registrado. Inicie sesión para entrar.")),
                () -> Platform.runLater(() -> AlertUtil.showErrorAlert("Error al crear el familiar.", "El familiar no fue creado. Compruebe que la contraseña tenga entre 6 y 24 caracteres y que su email sea correcto.")),
                () -> Platform.runLater(() -> AlertUtil.showErrorAlert("Email en uso.", "El email indicado ya se encuentra en uso. Por favor utilice otro."))
        );
    }

    private void cleanFamilyForm() {
        familyEmailField.clear();
        familyNameField.clear();
        familyPasswordField.clear();
    }

    /********************* INICIO DE SESIÓN **********************************/

    public void login(ActionEvent actionEvent) throws IOException {
        String email = loginEmailField.getText().trim();
        String password = loginPasswordField.getText();

        if (emptyStr(email) || emptyStr(password)) {
            AlertUtil.showErrorAlert("Campos vacíos", "Por favor rellene todos los campos.");
            return;
        }

        Doctor dLogged = doctors.stream()
                .filter(i -> i.getEmail().equalsIgnoreCase(email) && i.getPassword().equals(password))
                .findFirst().orElse(null);

        Patient pLogged = patients.stream()
                .filter(i -> i.getEmail().equalsIgnoreCase(email) && i.getPassword().equals(password))
                .findFirst().orElse(null);

        FamilyMember fLogged = familyMembers.stream()
                .filter(i -> i.getEmail().equalsIgnoreCase(email) && i.getPassword().equals(password))
                .findFirst().orElse(null);

        Admin aLogged = admins.stream()
                .filter(i -> i.getEmail().equalsIgnoreCase(email) && i.getPassword().equals(password))
                .findFirst().orElse(null);

        if (dLogged == null && pLogged == null && fLogged == null && aLogged == null) {
            AlertUtil.showErrorAlert("Cuenta inexistente.", "El email o la contraseña son incorrectos. Por favor inténtelo de nuevo.");
            return;
        }

        if (dLogged != null) loadDoctorView(actionEvent, dLogged);
        else if (pLogged != null) loadPatientView(actionEvent, pLogged);
        else if (fLogged != null) loadFamilyView(actionEvent, fLogged);
        else loadAdminView(actionEvent, aLogged);
    }

    private void loadFamilyView(ActionEvent event, FamilyMember logged) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(VIEW_PATH + "family-view.fxml"));
        Parent root = loader.load();
        FamilyController controller = loader.getController();
        controller.setLoggedUser(familyDAO, logged, patientDAO);
        switchScene(event, root);
    }

    private void loadAdminView(ActionEvent event, Admin logged) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(VIEW_PATH + "admin-view.fxml"));
        Parent root = loader.load();
        AdminController controller = loader.getController();
        controller.setLoggedUser(adminDAO, logged, patientDAO, doctorDAO, requestDAO);
        switchScene(event, root);
    }

    private void loadDoctorView(ActionEvent event, Doctor logged) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(VIEW_PATH + "doctor-view.fxml"));
        Parent root = loader.load();
        DoctorController controller = loader.getController();
        controller.setLoggedUser(doctorDAO, logged, patientDAO);
        switchScene(event, root);
    }

    private void loadPatientView(ActionEvent event, Patient logged) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(VIEW_PATH + "patient-view.fxml"));
        Parent root = loader.load();
        PatientController controller = loader.getController();
        controller.setLoggedUser(patientDAO, doctorDAO, logged);
        switchScene(event, root);
    }

    private void switchScene(ActionEvent event, Parent root) {
        Scene currentScene = ((Node) event.getSource()).getScene();
        Stage stage = (Stage) currentScene.getWindow();
        stage.setScene(new Scene(root, currentScene.getWidth(), currentScene.getHeight()));
        stage.show();
    }
}