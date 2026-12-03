package controller;

import daos.*;
import model.*;
import patterns.factory.ChartFactory;
import patterns.factory.MetricDisplayFactory;
import alerta.AlertUtil;
import util.SearchUtil;
import views.*;
import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class DoctorController {

    private static final String VIEW_PATH = "/com/ejemplo/consultasmedicas/view/";

    public ScrollPane mainScrollPane;
    public StackPane mainContent;
    public Label doctorNameLabel;
    public Label doctorSpecialtyLabel;
    public Label doctorLicenseLabel;

    // Dashboard
    public VBox dashboardSection;
    public Label totalPatientsLabel;
    public Label activeAlertsLabel;
    public VBox alertsContainer;

    // Pacientes
    public VBox patientsListSection;
    public TextField searchPatientField;
    public Button filterPatientsListBtn;
    public VBox patientsListContainer;

    // Solicitudes
    public VBox pendingRequestsSection;
    public VBox requestsContainer;

    // Métricas
    public VBox patientMetricsSection;
    public TabPane metricsTab;
    public Label currentPatientMetricLabel;
    public VBox bloodPressureMetricContainer;
    public VBox glucoseMetricContainer;
    public VBox heartRateMetricContainer;
    public VBox weightMetricContainer;
    public VBox oxygenMetricContainer;

    // Gráficos
    public VBox patientChartsSection;
    public TabPane chartsTab;
    public Label currentPatientChartLabel;
    public VBox bloodPressureChartContainer;
    public VBox glucoseChartContainer;
    public VBox heartRateChartContainer;
    public VBox weightChartContainer;
    public VBox oxygenChartContainer;

    // Comentarios
    public VBox commentsSection;
    public Label currentPatientCommentLabel;
    public VBox doctorCommentsContainer;
    public Button filterCommentsBtn;
    public Button removeCommentsFilterBtn;

    // Recetas médicas
    public VBox prescriptionSection;
    public Label currentPatientPrescriptionLabel;
    public TextField prescriptionNameField;
    public TextField prescriptionFrequencyField;
    public TextArea prescriptionInstructionsArea;
    public Button savePrescriptionBtn;
    public VBox prescriptionsContainer;

    // DAOs y doctor loggeado
    private DoctorDAO doctorDAO;
    private Doctor logged;

    // Pacientes
    private PatientDAO patientDAO;
    private ObservableList<Patient> patients;
    private ObservableList<Patient> allPatients;

    // Solicitudes
    private MonitoringRequestDAO requestDAO;
    private ObservableList<MonitoringRequest> requests;

    // Paciente visualizado
    private Patient current;
    private MetricDAO currentPressureDAO;
    private MetricDAO currentGlucoseDAO;
    private MetricDAO currentHeartRateDAO;
    private MetricDAO currentWeightDAO;
    private MetricDAO currentOxygenDAO;
    private PrescriptionDAO currentPrescriptionDAO;

    // Alertas y comentarios
    private MetricAlertDAO alertDAO;
    private ObservableList<MetricAlert> alerts;
    private CommentDAO commentDAO;
    private ObservableList<Comment> comments;

    public void initialize() {
        hideAllSections();
        dashboardSection.setVisible(true);
        dashboardSection.setManaged(true);

        // Filtra la lista de pacientes mientras se escribe
        searchPatientField.textProperty().addListener((obs, oldText, newText) -> applyPatientsFilter(newText));
    }

    public void setLoggedUser(DoctorDAO dao, Doctor logged, PatientDAO allPatientsDAO) {
        this.logged = logged;
        this.doctorDAO = dao;
        this.allPatients = allPatientsDAO.getAll();

        this.patientDAO = new PatientDAO(logged);
        this.patients = patientDAO.getAll();

        this.requestDAO = new MonitoringRequestDAO(logged);
        this.requests = requestDAO.getAll();

        // evita "Dr. Dr." si el nombre ya trae el título
        String doctorName = logged.getName() == null ? "" : logged.getName().trim();
        boolean hasTitle = doctorName.toLowerCase().matches("^dra?\\.?\\s.*");
        doctorNameLabel.setText(hasTitle ? doctorName : "Dr. " + doctorName);
        if (doctorSpecialtyLabel != null) {
            doctorSpecialtyLabel.setText(logged.getSpecialty());
        }
        if (doctorLicenseLabel != null) {
            String license = (logged.getLicenseNumber() != null && !logged.getLicenseNumber().isEmpty())
                    ? logged.getLicenseNumber() : "---";
            doctorLicenseLabel.setText("Licencia: " + license);
        }

        currentPatientMetricLabel.setText("Sin paciente seleccionado.");
        currentPatientChartLabel.setText("Sin paciente seleccionado.");
        currentPatientCommentLabel.setText("Sin paciente seleccionado.");
        currentPatientPrescriptionLabel.setText("Sin paciente seleccionado.");

        alertDAO = new MetricAlertDAO(logged);
        alerts = alertDAO.getAll();

        commentDAO = new CommentDAO(logged);
        comments = commentDAO.getAll();

        showPatients();
        showPendingRequests();
        showAlerts();
        showComments();
    }

    /******************************** MOSTRAR SECCIONES *****************************************/

    public void showDashboard(ActionEvent event) {
        hideAllSections();
        dashboardSection.setVisible(true);
        dashboardSection.setManaged(true);
        totalPatientsLabel.setText(String.valueOf(patients.size()));
    }

    public void showPatientsList(ActionEvent event) {
        hideAllSections();
        patientsListSection.setVisible(true);
        patientsListSection.setManaged(true);
    }

    public void showCommentsSection(ActionEvent actionEvent) {
        hideAllSections();
        commentsSection.setVisible(true);
        commentsSection.setManaged(true);
    }

    public void showPendingRequests(ActionEvent event) {
        hideAllSections();
        pendingRequestsSection.setVisible(true);
        pendingRequestsSection.setManaged(true);
    }

    public void showPatientMetrics(ActionEvent event) {
        hideAllSections();
        patientMetricsSection.setVisible(true);
        patientMetricsSection.setManaged(true);
    }

    public void showPatientCharts(ActionEvent event) {
        hideAllSections();
        patientChartsSection.setVisible(true);
        patientChartsSection.setManaged(true);
        refreshCharts();
    }

    public void showPrescriptions(ActionEvent event) {
        hideAllSections();
        prescriptionSection.setVisible(true);
        prescriptionSection.setManaged(true);
    }

    public void logout(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(VIEW_PATH + "authentication-view.fxml"));
        Parent root = loader.load();
        Scene currentScene = ((Node) event.getSource()).getScene();
        Stage stage = (Stage) currentScene.getWindow();
        stage.setScene(new Scene(root, currentScene.getWidth(), currentScene.getHeight()));
        stage.show();
    }

    private void hideAllSections() {
        for (Node i : mainContent.getChildren()) {
            i.setManaged(false);
            i.setVisible(false);
        }
    }

    private void reloadTab(TabPane pane) {
        Tab selected = pane.getSelectionModel().getSelectedItem();
        pane.getSelectionModel().clearSelection();
        pane.getSelectionModel().select(selected);
    }

    /******************************** DASHBOARD *****************************************/

    private void showAlerts() {
        activeAlertsLabel.setText(String.valueOf(alerts.size()));
        alertsContainer.getChildren().clear();

        for (MetricAlert i : alerts) {
            MetricAlertDisplay d = new MetricAlertDisplay(i, patientDAO.get(i.getPatientId()));
            addAlertEvents(d);
            alertsContainer.getChildren().addFirst(d);
        }

        alerts.addListener((ListChangeListener<MetricAlert>) change -> {
            while (change.next()) {
                Platform.runLater(() -> activeAlertsLabel.setText(String.valueOf(alerts.size())));
                if (change.wasAdded()) {
                    for (MetricAlert i : change.getAddedSubList()) {
                        MetricAlertDisplay d = new MetricAlertDisplay(i, patientDAO.get(i.getPatientId()));
                        addAlertEvents(d);
                        Platform.runLater(() -> alertsContainer.getChildren().addFirst(d));
                    }
                } else if (change.wasRemoved()) {
                    for (MetricAlert i : change.getRemoved()) {
                        removeAlertDisplay(i);
                    }
                }
            }
        });
    }

    private void removeAlertDisplay(MetricAlert m) {
        for (Node i : alertsContainer.getChildren()) {
            if (i instanceof MetricAlertDisplay display && display.displaysAlert(m)) {
                Platform.runLater(() -> alertsContainer.getChildren().remove(i));
                return;
            }
        }
    }

    private void addAlertEvents(MetricAlertDisplay d) {
        d.getDismissBtn().setOnAction(event ->
                AlertUtil.showConfirmationAlert(
                        "Eliminar alerta",
                        "¿Realmente quiere eliminar esta alerta?",
                        () -> alertDAO.delete(d.getAlert())));

        d.getCommentBtn().setOnAction(event ->
                createCommentAlert(patientDAO.get(d.getPatientId()),
                        "Alerta del " + d.getAlert().getDate(),
                        ""));
    }

    /******************************** SECCIÓN DE PACIENTES *****************************************/

    private void showPatients() {
        patientsListContainer.getChildren().clear();

        for (Patient i : patients) {
            PatientDisplay p = new PatientDisplay(i);
            addPatientEvents(p);
            patientsListContainer.getChildren().add(p);
        }
        totalPatientsLabel.setText(String.valueOf(patients.size()));

        patients.addListener((ListChangeListener<Patient>) change -> {
            while (change.next()) {
                Platform.runLater(() -> totalPatientsLabel.setText(String.valueOf(patients.size())));
                if (change.wasAdded()) {
                    for (Patient i : change.getAddedSubList()) {
                        if (i == null) continue;
                        PatientDisplay p = new PatientDisplay(i);
                        addPatientEvents(p);
                        Platform.runLater(() -> patientsListContainer.getChildren().add(p));
                    }
                } else if (change.wasRemoved()) {
                    for (Patient i : change.getRemoved()) {
                        for (Node j : patientsListContainer.getChildren()) {
                            if (j instanceof PatientDisplay display && display.displaysPatient(i)) {
                                Platform.runLater(() -> patientsListContainer.getChildren().remove(j));
                                break;
                            }
                        }
                    }
                }
            }
        });
    }

    private void addPatientEvents(PatientDisplay p) {
        addRemoveEvent(p);
        addVisualizeEvent(p);
        addCommentEvent(p);
    }

    private void removePatient(String id) {
        Patient p = patientDAO.get(id);
        if (p == null) return;
        p.setDoctorId("");
        patientDAO.update(p);
        patients.remove(p);
    }

    public void filterPatientsList(ActionEvent event) {
        applyPatientsFilter(searchPatientField.getText());
    }

    /**
     * Muestra solo los pacientes cuyo nombre o correo coinciden con el texto.
     * No distingue mayúsculas ni acentos y acepta varias palabras.
     */
    private void applyPatientsFilter(String filter) {
        for (Node i : patientsListContainer.getChildren()) {
            if (!(i instanceof PatientDisplay display)) continue;
            boolean match = SearchUtil.matches(filter, display.getPatientName(), display.getPatientEmail());
            i.setVisible(match);
            i.setManaged(match);
        }
    }

    public void removePatientsFilters(ActionEvent event) {
        searchPatientField.clear();   // el listener vuelve a mostrar todos
        removeFilters();
    }

    private void removeFilters() {
        for (Node i : patientsListContainer.getChildren()) {
            i.setVisible(true);
            i.setManaged(true);
        }
    }

    private void addCommentEvent(PatientDisplay p) {
        p.getCommentBtn().setOnAction(event -> {
            Patient patient = patientDAO.get(p.getPatientId());
            if (patient != null) createCommentAlert(patient);
        });
    }

    private void addRemoveEvent(PatientDisplay p) {
        p.getRemoveBtn().setOnAction(event ->
                AlertUtil.showConfirmationAlert(
                        "Eliminar paciente",
                        "¿Está seguro que quiere eliminar este paciente?",
                        () -> removePatient(p.getPatientId())));
    }

    private void addVisualizeEvent(PatientDisplay p) {
        p.getVisualizeBtn().setOnAction(event -> {
            current = patientDAO.get(p.getPatientId());
            String currentPatientStr = current.getName() + " (" + current.getEmail() + ")";
            currentPatientMetricLabel.setText(currentPatientStr);
            currentPatientChartLabel.setText(currentPatientStr);
            currentPatientCommentLabel.setText(currentPatientStr);
            currentPatientPrescriptionLabel.setText(currentPatientStr);

            currentPressureDAO = new MetricDAO(current, MetricDAO.PRESSURE);
            currentGlucoseDAO = new MetricDAO(current, MetricDAO.GLUCOSE);
            currentHeartRateDAO = new MetricDAO(current, MetricDAO.HEART_RATE);
            currentWeightDAO = new MetricDAO(current, MetricDAO.WEIGHT);
            currentOxygenDAO = new MetricDAO(current, MetricDAO.OXYGEN);
            currentPrescriptionDAO = new PrescriptionDAO(current);

            prescriptionsContainer.getChildren().clear();

            loadMetricDisplay(currentPressureDAO.getAll(), bloodPressureMetricContainer, PressureMetric.class);
            loadMetricDisplay(currentGlucoseDAO.getAll(), glucoseMetricContainer, GlucoseMetric.class);
            loadMetricDisplay(currentHeartRateDAO.getAll(), heartRateMetricContainer, HeartRateMetric.class);
            loadMetricDisplay(currentWeightDAO.getAll(), weightMetricContainer, WeightMetric.class);
            loadMetricDisplay(currentOxygenDAO.getAll(), oxygenMetricContainer, OxygenMetric.class);
            loadPrescriptionDisplays(currentPrescriptionDAO.getAll());

            refreshCharts();
            reloadTab(metricsTab);
        });
    }

    private void refreshCharts() {
        if (current == null) return;
        bloodPressureChartContainer.getChildren().setAll(
                ChartFactory.createChart(ChartFactory.ChartType.PRESSURE, currentPressureDAO.getAll()));
        glucoseChartContainer.getChildren().setAll(
                ChartFactory.createChart(ChartFactory.ChartType.GLUCOSE, currentGlucoseDAO.getAll()));
        heartRateChartContainer.getChildren().setAll(
                ChartFactory.createChart(ChartFactory.ChartType.HEART_RATE, currentHeartRateDAO.getAll()));
        weightChartContainer.getChildren().setAll(
                ChartFactory.createChart(ChartFactory.ChartType.WEIGHT, currentWeightDAO.getAll()));
        oxygenChartContainer.getChildren().setAll(
                ChartFactory.createChart(ChartFactory.ChartType.OXYGEN, currentOxygenDAO.getAll()));
    }

    private void loadMetricDisplay(ObservableList<Metric> list, VBox container, Class<? extends Metric> metricClass) {
        container.getChildren().clear();

        for (Metric i : list) {
            if (i.getClass() != metricClass) continue;
            MetricDisplay display = MetricDisplayFactory.createDisplay(i);
            display.hideTitle();
            container.getChildren().addFirst(display);
        }

        list.addListener((ListChangeListener<? super Metric>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    for (Metric i : change.getAddedSubList()) {
                        if (i.getClass() != metricClass) continue;
                        MetricDisplay display = MetricDisplayFactory.createDisplay(i);
                        display.hideTitle();
                        Platform.runLater(() -> {
                            container.getChildren().addFirst(display);
                            reloadTab(metricsTab);
                        });
                    }
                } else if (change.wasRemoved()) {
                    for (Metric i : change.getRemoved()) {
                        for (Node j : container.getChildren()) {
                            if (j instanceof MetricDisplay display && display.isMetric(i)) {
                                Platform.runLater(() -> container.getChildren().remove(j));
                                break;
                            }
                        }
                    }
                }
            }
        });
    }

    private void loadPrescriptionDisplays(ObservableList<Prescription> prescriptions) {
        for (Prescription i : prescriptions) {
            prescriptionsContainer.getChildren().add(getPrescriptionDisplay(i));
        }

        prescriptions.addListener((ListChangeListener<Prescription>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    for (Prescription i : change.getAddedSubList()) {
                        Platform.runLater(() -> prescriptionsContainer.getChildren().add(getPrescriptionDisplay(i)));
                    }
                } else if (change.wasRemoved()) {
                    for (Prescription i : change.getRemoved()) {
                        deletePrescriptionDisplay(i);
                    }
                }
            }
        });
    }

    private PrescriptionDisplay getPrescriptionDisplay(Prescription p) {
        PrescriptionDisplay display = new PrescriptionDisplay(p);
        addPrescriptionEvents(display);
        return display;
    }

    private void addPrescriptionEvents(PrescriptionDisplay display) {
        display.getRemoveBtn().setOnAction(actionEvent ->
                AlertUtil.showConfirmationAlert(
                        "Eliminar receta",
                        "¿Está seguro de eliminar esta receta médica?",
                        () -> {
                            Prescription p = currentPrescriptionDAO.get(display.getPrescriptionId());
                            currentPrescriptionDAO.delete(p);
                        }));
    }

    private void deletePrescriptionDisplay(Prescription p) {
        for (Node i : prescriptionsContainer.getChildren()) {
            if (i instanceof PrescriptionDisplay display && display.displaysPrescription(p)) {
                Platform.runLater(() -> prescriptionsContainer.getChildren().remove(i));
                break;
            }
        }
    }

    /******************************** SOLICITUDES *****************************************/

    private void showPendingRequests() {
        requestsContainer.getChildren().clear();

        for (MonitoringRequest i : requests) {
            Patient patient = getUnmonitoredPatient(i.getPatientId());
            if (patient == null) continue;

            MonitoringRequestDisplay r = new MonitoringRequestDisplay(i, patient);
            addRequestDisplayEvents(r, patient);
            requestsContainer.getChildren().add(r);
        }

        requests.addListener((ListChangeListener<MonitoringRequest>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    for (MonitoringRequest i : change.getAddedSubList()) {
                        Patient patient = getUnmonitoredPatient(i.getPatientId());
                        if (patient == null) continue;

                        MonitoringRequestDisplay r = new MonitoringRequestDisplay(i, patient);
                        addRequestDisplayEvents(r, patient);
                        Platform.runLater(() -> requestsContainer.getChildren().add(r));
                    }
                } else if (change.wasRemoved()) {
                    for (MonitoringRequest i : change.getRemoved()) {
                        for (Node j : requestsContainer.getChildren()) {
                            if (j instanceof MonitoringRequestDisplay display && display.displaysRequest(i)) {
                                Platform.runLater(() -> requestsContainer.getChildren().remove(j));
                                break;
                            }
                        }
                    }
                }
            }
        });
    }

    private Patient getUnmonitoredPatient(String id) {
        for (Patient i : allPatients) {
            boolean hasNoDoctor = (i.getDoctorId() == null || i.getDoctorId().isEmpty());
            if (i.getId().equals(id) && hasNoDoctor) return i;
        }
        return null;
    }

    private void addRequestDisplayEvents(MonitoringRequestDisplay r, Patient p) {
        r.getAcceptBtn().setOnAction(event -> {
            p.setDoctorId(logged.getId());
            patientDAO.update(p);
            if (!patients.contains(p)) patients.add(p);
            requestDAO.delete(r.getRequest());
        });

        r.getDeclineBtn().setOnAction(event ->
                AlertUtil.showConfirmationAlert(
                        "Rechazar solicitud de seguimiento médico",
                        "¿Está seguro que quiere rechazar la solicitud?",
                        () -> requestDAO.delete(r.getRequest())));
    }

    /******************************** COMENTARIOS *****************************************/

    private void createCommentAlert(Patient p, String title, String content) {
        showCommentDialog(p, title, content, true);
    }

    private void createCommentAlert(Patient p) {
        showCommentDialog(p, "", "", false);
    }

    private void showCommentDialog(Patient p, String initialTitle, String initialContent, boolean fromAlert) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Comentario");
        alert.setHeaderText("Crear un nuevo comentario para " + p.getName());
        AlertUtil.addAlertCss(alert);

        TextField commentTitle = new TextField(initialTitle);
        TextArea commentContent = new TextArea(initialContent);

        GridPane grid = new GridPane();
        grid.add(new Label("Título"), 0, 0);
        grid.add(commentTitle, 1, 0);
        grid.add(new Label("Contenido"), 0, 1);
        grid.add(commentContent, 1, 1);
        grid.setVgap(10);
        grid.setHgap(10);

        alert.getDialogPane().setContent(grid);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Comment c = new Comment(p.getId(), logged.getId(), commentTitle.getText(), commentContent.getText(), fromAlert);
            commentDAO.create(c,
                    () -> Platform.runLater(() -> AlertUtil.showInfoAlert("Comentario creado", "El comentario fue creado correctamente.")),
                    () -> Platform.runLater(() -> AlertUtil.showErrorAlert("Comentario no creado", "No se pudo enviar el comentario. Inténtelo de nuevo más tarde."))
            );
        }
    }

    public void showComments() {
        doctorCommentsContainer.getChildren().clear();

        for (Comment i : comments) {
            Patient p = patientDAO.get(i.getPatientId());
            if (p == null) continue;
            doctorCommentsContainer.getChildren().add(new CommentDisplay(i, p));
        }

        comments.addListener((ListChangeListener<Comment>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    for (Comment i : change.getAddedSubList()) {
                        Patient p = patientDAO.get(i.getPatientId());
                        if (p == null) continue;
                        CommentDisplay display = new CommentDisplay(i, p);
                        Platform.runLater(() -> doctorCommentsContainer.getChildren().addFirst(display));
                    }
                } else if (change.wasRemoved()) {
                    for (Comment i : change.getRemoved()) {
                        removeComment(i);
                    }
                }
            }
        });
    }

    private void removeComment(Comment c) {
        for (Node i : doctorCommentsContainer.getChildren()) {
            if (i instanceof CommentDisplay display && display.displaysComment(c)) {
                Platform.runLater(() -> doctorCommentsContainer.getChildren().remove(i));
                break;
            }
        }
    }

    public void filterComments(ActionEvent actionEvent) {
        for (Node i : doctorCommentsContainer.getChildren()) {
            if (!(i instanceof CommentDisplay display)) continue;
            String id = display.getComment().getPatientId();
            Patient p = patientDAO.get(id);
            boolean isForPatient = p != null && p.equals(current);
            i.setVisible(isForPatient);
            i.setManaged(isForPatient);
        }
    }

    public void removeCommentsFilter(ActionEvent actionEvent) {
        for (Node i : doctorCommentsContainer.getChildren()) {
            i.setVisible(true);
            i.setManaged(true);
        }
    }

    /******************************** RECETAS MÉDICAS *****************************************/

    public void savePrescription(ActionEvent actionEvent) {
        if (current == null) {
            AlertUtil.showErrorAlert("Sin paciente visualizado", "No tienes ningún paciente visualizado. Selecciona un paciente para agregar una receta.");
            return;
        }

        String name = prescriptionNameField.getText().trim();
        String frequency = prescriptionFrequencyField.getText().trim();
        String instructions = prescriptionInstructionsArea.getText().trim();

        if (name.isEmpty() || frequency.isEmpty() || instructions.isEmpty()) {
            AlertUtil.showErrorAlert("Campos incompletos", "Todos los campos son obligatorios.");
            return;
        }

        Prescription prescription = new Prescription.Builder()
                .patientId(current.getId())
                .name(name)
                .frequency(frequency)
                .instructions(instructions)
                .build();

        currentPrescriptionDAO.create(
                prescription,
                () -> {
                    Platform.runLater(() -> AlertUtil.showInfoAlert("Receta asignada", "La receta fue asignada correctamente."));
                    clearPrescriptionForm();
                },
                () -> Platform.runLater(() ->
                        AlertUtil.showErrorAlert("No se creó la receta.", "No se pudo crear la receta médica. Inténtelo de nuevo más tarde."))
        );
    }

    private void clearPrescriptionForm() {
        prescriptionNameField.clear();
        prescriptionFrequencyField.clear();
        prescriptionInstructionsArea.clear();
    }
}