package controller;

import alerta.AlertUtil;
import daos.*;
import model.*;
import patterns.factory.ChartFactory;
import util.SearchUtil;
import views.DoctorDisplay;
import views.PatientDisplay;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controlador de la vista del administrador ({@code admin-view.fxml}).
 * <p>
 * Permite al administrador:
 * <ul>
 *     <li>Ver un panel general con totales y una gráfica de pastel de los usuarios.</li>
 *     <li>Aprobar o rechazar las solicitudes de cuenta de los médicos.</li>
 *     <li>Consultar, filtrar y eliminar médicos y pacientes.</li>
 *     <li>Cerrar sesión y regresar a la pantalla de inicio.</li>
 * </ul>
 *
 * @author Equipo ConsultasMedicas
 * @version 1.1
 */
public class AdminController {

    private static final String VIEW_PATH = "/com/ejemplo/consultasmedicas/view/";

    public Label adminNameLabel;
    public StackPane mainContent;

    //gráfica de usuarios del panel general
    public VBox usersChartContainer;
    private PieChart usersChart;

    //dashboard
    public VBox dashboardSection;
    public Label totalDoctorsLabel;
    public Label totalPatientsLabel;
    public Label pendingDoctorsLabel;

    //doctores pendientes
    public VBox pendingDoctorsSection;
    public VBox pendingDoctorsContainer;
    public VBox allDoctorsSection;
    public TextField searchDoctorField;
    public VBox allDoctorsContainer;

    //pacientes
    public VBox allPatientsSection;
    public TextField searchPatientField;
    public VBox patientsContainer;

    //daos
    private AdminDAO adminDAO;
    private PatientDAO patientDAO;
    private DoctorDAO doctorDAO;
    private DoctorAccountRequestDAO requestDAO;

    //listas
    ObservableList<Admin> admins;
    ObservableList<Patient> patients;
    ObservableList<Doctor> doctors;
    ObservableList<DoctorAccountRequest> requests;

    private Admin logged;

    /**
     * Recibe los datos de la sesión desde {@code AuthController} y carga
     * toda la información que se muestra en la vista.
     *
     * @param adminDAO   DAO de administradores
     * @param logged     administrador que inició sesión
     * @param patientDAO DAO de pacientes
     * @param doctorDAO  DAO de médicos (no se usa; se crea uno propio con el administrador)
     * @param requestDAO DAO de solicitudes de cuenta de médicos
     */
    public void setLoggedUser(AdminDAO adminDAO, Admin logged, PatientDAO patientDAO, DoctorDAO doctorDAO, DoctorAccountRequestDAO requestDAO) {
        this.logged = logged;
        this.adminDAO = adminDAO;
        //this.doctorDAO = doctorDAO;
        this.doctorDAO = new DoctorDAO(logged);
        this.patientDAO = patientDAO;
        this.requestDAO = requestDAO;

        patients = patientDAO.getAll();
        doctors = this.doctorDAO.getAll();
        admins = adminDAO.getAll();
        this.requests = requestDAO.getAll();

        adminNameLabel.setText(logged.getName());

        loadPatients();
        loadDoctors();
        refreshRequests();
        loadDoctorRequests();

        // Filtrado en vivo mientras se escribe en las barras de búsqueda
        searchDoctorField.textProperty().addListener((obs, oldText, newText) -> startDoctorFilter(newText));
        searchPatientField.textProperty().addListener((obs, oldText, newText) -> startFilter(newText));
        updateUsersChart();

        /*Doctor d = new Doctor("doctorprueba@gmail.com", "password1", "Prueba", "Prueba");
        doctorDAO.create(d);*/
    }

    /******************************* MOSTRAR SECCIONES *****************************************/

    /**
     * Muestra el panel general con los totales y la gráfica de usuarios.
     *
     * @param actionEvent evento del botón del menú
     */
    public void showDashboard(ActionEvent actionEvent) {
        refreshRequests();
        hideAllSections();
        dashboardSection.setVisible(true);
        dashboardSection.setManaged(true);
    }

    /**
     * Muestra la sección de solicitudes de médicos pendientes.
     *
     * @param actionEvent evento del botón del menú
     */
    public void showPendingDoctors(ActionEvent actionEvent) {
        refreshRequests();
        hideAllSections();
        pendingDoctorsSection.setVisible(true);
        pendingDoctorsSection.setManaged(true);
    }

    /**
     * Muestra el directorio de médicos.
     *
     * @param actionEvent evento del botón del menú
     */
    public void showAllDoctors(ActionEvent actionEvent) {
        hideAllSections();
        allDoctorsSection.setVisible(true);
        allDoctorsSection.setManaged(true);
    }

    /**
     * Muestra el directorio de pacientes.
     *
     * @param actionEvent evento del botón del menú
     */
    public void showAllPatients(ActionEvent actionEvent) {
        hideAllSections();
        allPatientsSection.setVisible(true);
        allPatientsSection.setManaged(true);
    }

    private void hideAllSections() {
        for (Node i: mainContent.getChildren()) {
            i.setManaged(false);
            i.setVisible(false);
        }
    }


    /**
     * Cierra la sesión y regresa a la pantalla de inicio de sesión.
     *
     * @param event evento del botón "Cerrar sesión"
     * @throws IOException si no se puede cargar {@code authentication-view.fxml}
     */
    public void logout(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(VIEW_PATH + "authentication-view.fxml"));
        Parent root = loader.load();
        Scene currentScene = ((Node) event.getSource()).getScene();
        Stage stage = (Stage) currentScene.getWindow();
        stage.setScene(new Scene(root, currentScene.getWidth(), currentScene.getHeight()));
        stage.show();
    }

    /******************************* SECCIÓN DE DASHBOARD *****************************************/

    /** Recarga las solicitudes desde la base de datos (bandeja siempre al día). */
    private void refreshRequests() {
        if (requestDAO != null) requestDAO.refresh();
    }

    /** Actualiza el contador de solicitudes pendientes y la gráfica. */
    private void updatePendingCount() {
        Platform.runLater(() -> pendingDoctorsLabel.setText("" + requests.size()));
        updateUsersChart();
    }

    /**
     * Vuelve a dibujar la gráfica de pastel con los totales actuales
     * de médicos, pacientes y solicitudes pendientes.
     */
    private void updateUsersChart() {
        if (usersChartContainer == null || doctors == null || patients == null || requests == null) return;

        Platform.runLater(() -> {
            if (usersChart != null) usersChartContainer.getChildren().remove(usersChart);
            usersChart = ChartFactory.createUsersPieChart(doctors.size(), patients.size(), requests.size());
            usersChartContainer.getChildren().add(usersChart);
        });
    }

    private void loadDoctorRequests() {
        pendingDoctorsContainer.getChildren().clear();
        for (DoctorAccountRequest i: requests) {
            DoctorDisplay display = new DoctorDisplay(i);
            addDoctorAccountDisplayEvents(display);
            pendingDoctorsContainer.getChildren().addFirst(display);
        }
        updatePendingCount();

        requests.addListener((ListChangeListener<DoctorAccountRequest>) change -> {
            while (change.next()) {

                if (change.wasAdded()) {

                    for (DoctorAccountRequest i: change.getAddedSubList()) {
                        Platform.runLater(() -> createDoctorRequestDisplay(i));
                    }

                } else if (change.wasRemoved()) {
                    for (DoctorAccountRequest i: change.getRemoved()) {
                        removeDoctorRequest(i);
                    }
                    updatePendingCount();

                }

            }
        });
    }

    private void createDoctorRequestDisplay(DoctorAccountRequest r) {
        DoctorDisplay display = new DoctorDisplay(r);
        addDoctorAccountDisplayEvents(display);
        pendingDoctorsContainer.getChildren().addFirst(display);
        updatePendingCount();
    }

    private void removeDoctorRequest(DoctorAccountRequest r) {
        for (Node i: pendingDoctorsContainer.getChildren()) {
            if ( !(i instanceof DoctorDisplay) ) continue;
            DoctorDisplay display = (DoctorDisplay) i;

            if (display.displaysDoctorRequest(r)) {
                Platform.runLater(() -> pendingDoctorsContainer.getChildren().remove(i));
                break;
            }
        }
    }

    private void addDoctorAccountDisplayEvents(DoctorDisplay display) {
        display.getRemoveBtn().setOnAction(event -> {
            AlertUtil.showConfirmationAlert(
                    "Eliminar solicitud",
                    "¿Está seguro que quiere eliminar esta solicitud?",
                    () -> {
                        DoctorAccountRequest request = requestDAO.get(display.getRequestId());
                        if (request != null) requestDAO.delete(request);
                    });
        });

        display.getAcceptBtn().setOnAction(event -> {
            AlertUtil.showConfirmationAlert(
                    "Aceptar solicitud",
                    "¿Está seguro que quiere aceptar esta solicitud y crear una cuenta de médico?",
                    () -> createDoctorFromRequest(requestDAO.get(display.getRequestId())));
        });
    }

    private void createDoctorFromRequest(DoctorAccountRequest r) {
        if (r == null) {
            System.out.println("solicitud es null");
            return;
        }

        Doctor d = new Doctor(logged.getId(), r.getEmail(), r.getPassword(), r.getName(), r.getSpecialty(), r.getLicenseNumber());
        doctorDAO.create(d,
                () -> Platform.runLater(() -> {
                    AlertUtil.showInfoAlert("Cuenta creada", "La cuenta de médico fue creada correctamente.");
                    requestDAO.delete(r);
                }),

                () -> Platform.runLater(() -> AlertUtil.showErrorAlert("Cuenta no creada", "La cuenta de médico no pudo ser creada. Intentelo de nuevo más tarde")),

                () -> System.out.println("email used"));
    }


    /******************************* SECCIÓN DE DOCTORES *****************************************/

    private void loadDoctors() {

        allDoctorsContainer.getChildren().clear();

        Runnable refresh = () -> {
            Platform.runLater(() -> allDoctorsContainer.getChildren().clear());
            for (Doctor i : doctors) {
                DoctorDisplay d = new DoctorDisplay(i);
                addDoctorEvents(d);
                Platform.runLater(() ->
                        allDoctorsContainer.getChildren().add(d));
            }

            Platform.runLater(() -> {
                totalDoctorsLabel.setText(doctors.size() + "");
                //pendingDoctorsLabel.setText("0");
            });
        };

        refresh.run();

        /* Listener para cambios futuros */
        doctors.addListener((ListChangeListener<Doctor>) change -> {

            while (change.next()) {

                Platform.runLater(() ->
                        totalDoctorsLabel.setText(doctors.size() + ""));
                updateUsersChart();

                if (change.wasAdded()) {
                    for (Doctor i : change.getAddedSubList()) {
                        if (i == null) {
                            System.out.println("Doctor recibido (null)");
                            continue;
                        }
                        System.out.println("Doctor recibido: " + i.getName());
                        DoctorDisplay d = new DoctorDisplay(i);
                        addDoctorEvents(d);

                        Platform.runLater(() ->
                                allDoctorsContainer.getChildren().add(d));
                    }

                } else if (change.wasRemoved()) {
                    for (Doctor i : change.getRemoved()) {
                        for (Node j : allDoctorsContainer.getChildren()) {
                            if (!(j instanceof DoctorDisplay)) continue;

                            if (((DoctorDisplay) j).displaysDoctor(i)) {
                                Platform.runLater(() -> allDoctorsContainer.getChildren().remove(j));
                                break;
                            }
                        }
                    }
                }
            }
        });
    }

    private void addDoctorEvents(DoctorDisplay d) {
        d.getRemoveBtn().setOnAction(event -> {
            AlertUtil.showConfirmationAlert(
                    "Eliminar médico",
                    "¿Está seguro que quiere eliminar la cuenta de este médico?",
                    () -> removeDoctor(d.getDoctorId()));
        });
    }

    private void removeDoctor(String id) {
        Doctor d = doctorDAO.get(id);
        if (d != null) doctorDAO.delete(d);
    }


    /**
     * Filtra el directorio de médicos por nombre, email o especialidad.
     *
     * @param actionEvent evento del botón o del campo de búsqueda
     */
    public void filterDoctors(ActionEvent actionEvent) {
        startDoctorFilter(searchDoctorField.getText());
    }

    /**
     * Quita el filtro del directorio de médicos.
     *
     * @param actionEvent evento del botón
     */
    public void clearDoctorFilters(ActionEvent actionEvent) {
        searchDoctorField.clear();
        removeDoctorFilters();
    }


    /**
     * Muestra solo los médicos cuyo nombre, correo o especialidad coinciden
     * con el texto buscado. La comparación se hace en un hilo secundario y
     * el resultado se aplica de una sola vez en el hilo de JavaFX.
     *
     * @param filter texto a buscar
     */
    public void startDoctorFilter(String filter) {
        // copia de la lista para recorrerla con seguridad desde otro hilo
        java.util.List<Node> nodes = new java.util.ArrayList<>(allDoctorsContainer.getChildren());

        Thread t = new Thread(() -> {
            java.util.Map<Node, Boolean> result = new java.util.HashMap<>();
            for (Node i : nodes) {
                if (!(i instanceof DoctorDisplay d)) continue;
                result.put(i, SearchUtil.matches(filter,
                        d.getDoctorName(), d.getDoctorEmail(), d.getDoctorSpecialty()));
            }
            Platform.runLater(() -> result.forEach((node, match) -> {
                node.setVisible(match);
                node.setManaged(match);
            }));
        });
        t.setDaemon(true);
        t.start();
    }

    /**
     * Vuelve a mostrar todos los médicos del directorio.
     */
    public void removeDoctorFilters() {
        for (Node i:  allDoctorsContainer.getChildren()) {
            Platform.runLater(() -> {
                i.setVisible(true);
                i.setManaged(true);
            });
        }
    }

    /******************************* SECCIÓN DE DOCTORES *****************************************/

    private void loadPatients() {
        patientsContainer.getChildren().clear();

        Runnable refresh = () -> {
            Platform.runLater(() -> patientsContainer.getChildren().clear());

            for (Patient i : patients) {
                PatientDisplay p = new PatientDisplay(i);
                addPatientEvents(p);
                Platform.runLater(() ->
                        patientsContainer.getChildren().add(p));
            }

            Platform.runLater(() ->
                    totalPatientsLabel.setText(patients.size() + ""));
        };

        refresh.run();

        //evento para los futuros pacientes agregados
        patients.addListener((ListChangeListener<Patient>) change -> {
            while(change.next()) {
                Platform.runLater(() ->
                        totalPatientsLabel.setText(patients.size() + ""));
                updateUsersChart();

                if (change.wasAdded()) {

                    for (Patient i: change.getAddedSubList()) {
                        if (i == null) {
                            System.out.println("Paciente recibido (null)");
                            continue;
                        }
                        System.out.println("Paciente recibido: " + i.getName() + "(" + i.getDoctorId() + ")");
                        PatientDisplay p = new PatientDisplay(i);
                        addPatientEvents(p);
                        Platform.runLater(() ->
                                patientsContainer.getChildren().add(p));
                    }

                } else if (change.wasRemoved()) {

                    for (Patient i: change.getRemoved()) {
                        for (Node j: patientsContainer.getChildren()) {
                            if (!(j instanceof PatientDisplay)) continue;
                            if ( ((PatientDisplay) j).displaysPatient(i) ) {
                                Platform.runLater(() ->
                                        patientsContainer.getChildren().remove(j));
                                break;
                            }
                        }
                    }

                }
            }
        });
    }

    private void addPatientEvents(PatientDisplay p) {
        p.getCommentBtn().setVisible(false);
        p.getCommentBtn().setManaged(false);

        p.getVisualizeBtn().setManaged(false);
        p.getVisualizeBtn().setVisible(false);

        p.getRemoveBtn().setText(" Eliminar cuenta");

        p.getRemoveBtn().setOnAction(event -> {
            AlertUtil.showConfirmationAlert(
                    "Eliminar paciente",
                    "¿Está seguro que quiere eliminar la cuenta de este paciente?",
                    () -> removePatient(p.getPatientId()));
        });
    }

    private void removePatient(String id) {
        Patient p = patientDAO.get(id);

        if (p != null) patientDAO.delete(p);
    }

    /**
     * Filtra el directorio de pacientes por nombre o email.
     *
     * @param actionEvent evento del botón o del campo de búsqueda
     */
    public void filterPatients(ActionEvent actionEvent) {
        startFilter(searchPatientField.getText());
    }

    /**
     * Quita el filtro del directorio de pacientes.
     *
     * @param actionEvent evento del botón
     */
    public void clearPatientFilters(ActionEvent actionEvent) {
        searchPatientField.clear();
        removeFilters();
    }


    /**
     * Muestra solo los pacientes cuyo nombre o correo coinciden con el texto
     * buscado. La comparación se hace en un hilo secundario y el resultado
     * se aplica de una sola vez en el hilo de JavaFX.
     *
     * @param filter texto a buscar
     */
    public void startFilter(String filter) {
        java.util.List<Node> nodes = new java.util.ArrayList<>(patientsContainer.getChildren());

        Thread t = new Thread(() -> {
            java.util.Map<Node, Boolean> result = new java.util.HashMap<>();
            for (Node i : nodes) {
                if (!(i instanceof PatientDisplay p)) continue;
                result.put(i, SearchUtil.matches(filter, p.getPatientName(), p.getPatientEmail()));
            }
            Platform.runLater(() -> result.forEach((node, match) -> {
                node.setVisible(match);
                node.setManaged(match);
            }));
        });
        t.setDaemon(true);
        t.start();
    }

    /**
     * Vuelve a mostrar todos los pacientes del directorio.
     */
    public void removeFilters() {
        for (Node i: patientsContainer.getChildren()) {
            Platform.runLater(() -> {
                i.setVisible(true);
                i.setManaged(true);
            });
        }
    }

    /**
     * Asigna el administrador actual a todos los médicos y guarda el cambio.
     */
    public void addAdminToDoctors() {
        ObservableList<Doctor> copy = FXCollections.observableArrayList(doctors);

        for (Doctor i: copy) {
            i.setAdminId(logged.getId());
            doctorDAO.update(i);
        }
    }
}
