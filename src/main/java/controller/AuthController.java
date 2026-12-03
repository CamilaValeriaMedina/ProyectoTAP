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

public class AuthController {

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
    public TextField doctorSpecialtyField;   // mismo nombre que fx:id en el FXML
    public TextField doctorLicenseField;
    public PasswordField doctorPasswordField;
    public Button registerDoctorBtn;
    public Label doctorMessageLabel;

    // Formulario de registro para paciente
    public VBox patientRegisterForm;
    public TextField patientEmailField;
    public TextField patientNameField;
    public TextField patientAgeField;       // Opcional si está en el FXML
    public ComboBox<String> patientGenderBox; // Opcional si está en el FXML
    public TextField patientGenderField;      // campo de género que usa el FXML
    public PasswordField patientPasswordField;
    public Button registerPatientBtn;
    public Label patientMessageLabel;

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
    public Label familyMessageLabel;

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
        hideAllMessages();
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

    /**
     * Muestra un mensaje de texto debajo del formulario.
     * success = true -> letras verdes (confirmación), false -> letras rojas (error).
     */
    private void showMessage(Label label, String message, boolean success) {
        if (label == null) return;
        Platform.runLater(() -> {
            label.setText(message);
            label.getStyleClass().removeAll("form-message-success", "form-message-error");
            label.getStyleClass().add(success ? "form-message-success" : "form-message-error");
            label.setVisible(true);
            label.setManaged(true);
        });
    }

    private void hideMessage(Label label) {
        if (label == null) return;
        label.setText("");
        label.setVisible(false);
        label.setManaged(false);
    }

    private void hideAllMessages() {
        hideMessage(doctorMessageLabel);
        hideMessage(patientMessageLabel);
        hideMessage(familyMessageLabel);
    }

    public void registerDoctor(ActionEvent actionEvent) {
        hideMessage(doctorMessageLabel);

        String email = doctorEmailField.getText().trim();
        String password = doctorPasswordField.getText();
        String name = doctorNameField.getText().trim();
        String specialty = doctorSpecialtyField.getText().trim();
        String licenseNumber = (doctorLicenseField != null) ? doctorLicenseField.getText().trim() : "";

        if (emptyStr(email) || emptyStr(name) || emptyStr(password) || emptyStr(specialty) || emptyStr(licenseNumber)) {
            showMessage(doctorMessageLabel, "Por favor rellene todos los campos, incluyendo especialidad y licencia.", false);
            return;
        }

        DoctorAccountRequest r = new DoctorAccountRequest();
        r.setEmail(email);
        r.setPassword(password);
        r.setName(name);
        r.setSpecialty(specialty);
        r.setLicenseNumber(licenseNumber);

        requestDAO.create(r,
                () -> {
                    cleanDoctorForm();
                    showMessage(doctorMessageLabel,
                            "✔ ¡Solicitud enviada! El administrador revisará tus datos y aprobará tu cuenta de médico.", true);
                },
                () -> showMessage(doctorMessageLabel,
                        "No se pudo enviar la solicitud. La contraseña debe tener entre 6 y 24 caracteres (letras y números) y el email debe ser válido.", false),
                () -> showMessage(doctorMessageLabel,
                        "El email indicado ya está en uso o ya tiene una solicitud pendiente.", false)
        );
    }

    private void cleanDoctorForm() {
        doctorEmailField.clear();
        doctorPasswordField.clear();
        doctorNameField.clear();
        doctorSpecialtyField.clear();
        if (doctorLicenseField != null) doctorLicenseField.clear();
    }

    public void registerPatient(ActionEvent actionEvent) {
        hideMessage(patientMessageLabel);

        String email = patientEmailField.getText().trim();
        String password = patientPasswordField.getText();
        String name = patientNameField.getText().trim();

        if (emptyStr(email) || emptyStr(name) || emptyStr(password)) {
            showMessage(patientMessageLabel, "Por favor rellene todos los campos.", false);
            return;
        }

        int age = 0;
        if (patientAgeField != null && !emptyStr(patientAgeField.getText())) {
            try {
                age = Integer.parseInt(patientAgeField.getText().trim());
            } catch (NumberFormatException e) {
                showMessage(patientMessageLabel, "Ingrese un número válido para la edad.", false);
                return;
            }
        }

        String gender = "";
        if (patientGenderField != null && !emptyStr(patientGenderField.getText())) {
            gender = patientGenderField.getText().trim();
        } else if (patientGenderBox != null && patientGenderBox.getValue() != null) {
            gender = patientGenderBox.getValue();
        }

        // Ajustado al constructor exacto de tu clase Patient (7 parámetros)
        Patient p = new Patient(email, password, name, "", "", age, gender);

        patientDAO.create(p,
                () -> {
                    cleanPatientForm();
                    showMessage(patientMessageLabel,
                            "✔ ¡Registro exitoso! Ya puedes iniciar sesión con tu cuenta de paciente.", true);
                },
                () -> showMessage(patientMessageLabel,
                        "No se pudo crear la cuenta. La contraseña debe tener entre 6 y 24 caracteres (letras y números) y el email debe ser válido.", false),
                () -> showMessage(patientMessageLabel,
                        "El email indicado ya está en uso. Por favor utilice otro.", false)
        );
    }

    private void cleanPatientForm() {
        patientEmailField.clear();
        patientNameField.clear();
        patientPasswordField.clear();
        if (patientAgeField != null) patientAgeField.clear();
        if (patientGenderField != null) patientGenderField.clear();
    }

    public void registerFamily(ActionEvent actionEvent) {
        hideMessage(familyMessageLabel);

        String email = familyEmailField.getText().trim();
        String password = familyPasswordField.getText();
        String name = familyNameField.getText().trim();

        if (emptyStr(email) || emptyStr(name) || emptyStr(password)) {
            showMessage(familyMessageLabel, "Por favor rellene todos los campos.", false);
            return;
        }

        FamilyMember f = new FamilyMember(email, password, name);

        familyDAO.create(f,
                () -> {
                    cleanFamilyForm();
                    showMessage(familyMessageLabel,
                            "✔ ¡Registro exitoso! Ya puedes iniciar sesión con tu cuenta de familiar.", true);
                },
                () -> showMessage(familyMessageLabel,
                        "No se pudo crear la cuenta. La contraseña debe tener entre 6 y 24 caracteres (letras y números) y el email debe ser válido.", false),
                () -> showMessage(familyMessageLabel,
                        "El email indicado ya está en uso. Por favor utilice otro.", false)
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

        try {
            if (dLogged != null) loadDoctorView(actionEvent, dLogged);
            else if (pLogged != null) loadPatientView(actionEvent, pLogged);
            else if (fLogged != null) loadFamilyView(actionEvent, fLogged);
            else loadAdminView(actionEvent, aLogged);
        } catch (Exception e) {
            // Si la vista no se puede cargar, se avisa en pantalla en lugar de no hacer nada
            e.printStackTrace();
            Throwable cause = e;
            while (cause.getCause() != null) cause = cause.getCause();
            AlertUtil.showErrorAlert("No se pudo abrir la vista",
                    "Ocurrió un error al cargar la pantalla del usuario:\n" + cause);
        }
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