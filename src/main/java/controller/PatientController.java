package controller;

import daos.*;
import model.*;
import patterns.factory.ChartFactory;
import patterns.factory.MetricDisplayFactory;
import patterns.strategy.HealthTrendAnalyzer;
import alerta.AlertUtil;
import views.CommentDisplay;
import views.MetricDisplay;
import views.PrescriptionDisplay;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.io.IOException;


public class PatientController {

    private static final String VIEW_PATH = "/com/ejemplo/consultasmedicas/view/";

    public ScrollPane mainScrollPane;
    public StackPane mainContent;
    public Label patientNameLabel;
    public Label assignedDoctorLabel;

    // Dashboard
    public VBox dashboardSection;
    public VBox noDoctorWarning;
    public Label healthAlertLabel;
    public VBox recentMetricsContainer;
    public Button analyzeMetricsBtn;

    // Historial de mediciones
    public VBox historySection;
    public TabPane historyTab;
    public VBox historyPressureContainer;
    public VBox historyGlucoseContainer;
    public VBox historyHeartRateContainer;
    public VBox historyWeightContainer;
    public VBox historyOxygenContainer;

    // Gráficos
    public VBox chartsSection;
    public TabPane chartsTab;
    public VBox patientGlucoseChartContainer;
    public VBox patientPressureChartContainer;
    public VBox patientHeartRateChartContainer;
    public VBox patientWeightChartContainer;
    public VBox patientOxygenChartContainer;
    public VBox weatherChartContainer;

    // Seguimiento médico
    public VBox doctorMonitoringSection;
    public VBox doctorCommentsContainer;
    public VBox prescriptionsContainer;

    // Formularios de registro de métricas
    public VBox registerMetricsSection;
    public ComboBox<String> metricTypeComboBox;
    public StackPane metricFormsStackPane;

    public VBox heartRateMetricForm;
    public TextField heartRateField;
    public Button saveHeartRateBtn;

    public VBox pressureMetricForm;
    public TextField pressureSystolicField;
    public TextField pressureDiastolicField;
    public Button savePressureBtn;

    public VBox glucoseMetricForm;
    public TextField glucoseField;
    public Button saveGlucoseBtn;

    public VBox weightMetricForm;
    public TextField weightField;
    public TextField heightField;
    public Button saveWeightBtn;

    public TextField oxygenField;
    public VBox oxygenMetricForm;
    public Button saveOxygenBtn;

    // Solicitud de seguimiento
    public VBox monitoringRequestForm;
    public ComboBox<Doctor> doctorsComboBox;
    public Button sendMonitoringRequestBtn;
    public HBox doctorInfoCard;
    public Label doctorNameLabel;
    public Label requestInfoLabel;

    // Clima
    public VBox weatherCard;
    public Label weatherIconLabel;
    public Label weatherDescriptionLabel;
    public Label temperatureLabel;
    public Label maxTempLabel;
    public Label minTempLabel;

    // Recomendaciones
    public Label pressureRecommendationLabel;
    public Label heartRateRecommendationLabel;
    public Label weightRecommendationLabel;
    public Label glucoseRecommendationLabel;
    public Label weatherRecommendationLabel;
    public Label oxygenRecommendationLabel;

    // Información de pacientes y doctores
    private PatientDAO patientDAO;
    private DoctorDAO doctorDAO;
    private Patient logged;
    private Doctor monitoring;

    // DAOs
    private MetricDAO heartRateDAO;
    private MetricDAO pressureDAO;
    private MetricDAO glucoseDAO;
    private MetricDAO weightDAO;
    private MetricDAO oxygenDAO;
    private MonitoringRequestDAO requestDAO;
    private PrescriptionDAO prescriptionDAO;
    private MetricAlertDAO alertDAO;
    private CommentDAO commentDAO;

    // Listas
    private ObservableList<Doctor> doctors;
    private ObservableList<MonitoringRequest> requests;
    private ObservableList<Metric> heartRate;
    private ObservableList<Metric> pressure;
    private ObservableList<Metric> glucose;
    private ObservableList<Metric> weight;
    private ObservableList<Metric> oxygen;
    private ObservableList<Metric> recent;
    private ObservableList<Prescription> prescriptions;
    private ObservableList<MetricAlert> alerts;
    private ObservableList<Comment> comments;

    public void initialize() {
        hideAllSections();
        dashboardSection.setManaged(true);
        dashboardSection.setVisible(true);

    }

    private void initMetricDAOs() {
        heartRateDAO = new MetricDAO(logged, MetricDAO.HEART_RATE);
        pressureDAO = new MetricDAO(logged, MetricDAO.PRESSURE);
        glucoseDAO = new MetricDAO(logged, MetricDAO.GLUCOSE);
        weightDAO = new MetricDAO(logged, MetricDAO.WEIGHT);
        oxygenDAO = new MetricDAO(logged, MetricDAO.OXYGEN);
        requestDAO = new MonitoringRequestDAO(logged);
        alertDAO = new MetricAlertDAO(logged);
        commentDAO = new CommentDAO(logged);
        prescriptionDAO = new PrescriptionDAO(logged);

        heartRate = heartRateDAO.getAll();
        pressure = pressureDAO.getAll();
        glucose = glucoseDAO.getAll();
        weight = weightDAO.getAll();
        oxygen = oxygenDAO.getAll();
        requests = requestDAO.getAll();
        alerts = alertDAO.getAll();
        comments = commentDAO.getAll();
        prescriptions = prescriptionDAO.getAll();
    }

    public void setLoggedUser(PatientDAO dao, DoctorDAO doctorDAO, Patient logged) {
        this.logged = logged;
        this.patientDAO = dao;
        this.doctorDAO = doctorDAO;
        this.doctors = doctorDAO.getAll();

        patientNameLabel.setText(logged.getName());

        initMetricDAOs();
        syncAssignedDoctor();
        showDoctorInfo();
        updateRequestInfo();

        initMetricTypeCombobox();
        initDoctorsComboBox();

        loadMetricDisplays();
        loadRecentDisplays();
        updateAlertLabel();
        showComments();
        refreshCharts();
        loadPrescriptionDisplays();
    }

    private void syncAssignedDoctor() {
        if (logged.getDoctorId() != null && !logged.getDoctorId().isEmpty()) {
            monitoring = doctorDAO.get(logged.getDoctorId());
        } else {
            monitoring = null;
        }
    }

    private void updateRequestInfo() {
        requests.addListener((ListChangeListener<MonitoringRequest>) change -> {
            while (change.next()) {
                Platform.runLater(this::showDoctorInfo);
            }
        });
    }

    private void showDoctorInfo() {
        syncAssignedDoctor();
        boolean noDoctor = (monitoring == null);

        String requestInfo = "No tienes una solicitud activa";
        if (!requests.isEmpty()) {
            Doctor requestedDoc = doctorDAO.get(requests.getFirst().getDoctorId());
            if (requestedDoc != null) {
                requestInfo = "Solicitud enviada a " + requestedDoc.getName();
            }
        }
        requestInfoLabel.setText("(" + requestInfo + ")");

        noDoctorWarning.setVisible(noDoctor);
        noDoctorWarning.setManaged(noDoctor);

        monitoringRequestForm.setVisible(noDoctor);
        monitoringRequestForm.setManaged(noDoctor);

        doctorInfoCard.setVisible(!noDoctor);
        doctorInfoCard.setManaged(!noDoctor);

        if (!noDoctor) {
            doctorNameLabel.setText(monitoring.toString());
            if (assignedDoctorLabel != null) assignedDoctorLabel.setText("Dr. " + monitoring.getName());
        }
    }

    /*************** MOSTRAR SECCIONES ***********/

    @FXML
    public void showDashboard(ActionEvent event) {
        hideAllSections();
        dashboardSection.setVisible(true);
        dashboardSection.setManaged(true);
    }

    @FXML
    public void showHistory(ActionEvent event) {
        hideAllSections();
        historySection.setVisible(true);
        historySection.setManaged(true);
        reloadTab(historyTab);
    }

    @FXML
    public void showCharts(ActionEvent event) {
        hideAllSections();
        chartsSection.setVisible(true);
        chartsSection.setManaged(true);
        refreshCharts();
    }

    public void showDoctorMonitoring(ActionEvent actionEvent) {
        hideAllSections();
        doctorMonitoringSection.setManaged(true);
        doctorMonitoringSection.setVisible(true);
        showDoctorInfo();
    }

    public void showRegisterMetrics(ActionEvent actionEvent) {
        hideAllSections();
        registerMetricsSection.setManaged(true);
        registerMetricsSection.setVisible(true);
    }

    @FXML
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
            i.setVisible(false);
            i.setManaged(false);
        }
    }

    private void reloadTab(TabPane pane) {
        Tab selected = pane.getSelectionModel().getSelectedItem();
        pane.getSelectionModel().clearSelection();
        pane.getSelectionModel().select(selected);
    }

    /************************* REGISTRO DE MÉTRICAS ******************************/

    private void initMetricTypeCombobox() {
        final String heartRateStr = "Frecuencia cardíaca";
        final String pressureStr = "Presión arterial";
        final String glucoseStr = "Glucosa";
        final String weightStr = "Indice de masa corporal";
        final String oxygenStr = "Saturación de oxígeno";

        metricTypeComboBox.setItems(FXCollections.observableArrayList(
                pressureStr, heartRateStr, glucoseStr, weightStr, oxygenStr));

        metricTypeComboBox.setOnAction(event -> {
            switch (metricTypeComboBox.getValue()) {
                case heartRateStr -> showMetricForm(heartRateMetricForm);
                case pressureStr -> showMetricForm(pressureMetricForm);
                case glucoseStr -> showMetricForm(glucoseMetricForm);
                case weightStr -> showMetricForm(weightMetricForm);
                case oxygenStr -> showMetricForm(oxygenMetricForm);
            }
        });

        showMetricForm(pressureMetricForm);
        metricTypeComboBox.setValue(pressureStr);
    }

    private void showMetricForm(Node n) {
        for (Node i : metricFormsStackPane.getChildren()) {
            i.setManaged(false);
            i.setVisible(false);
        }
        n.setManaged(true);
        n.setVisible(true);
    }

    public void saveHeartRate(ActionEvent actionEvent) {
        try {
            int val = Integer.parseInt(heartRateField.getText().strip());
            heartRateField.clear();
            HeartRateMetric h = new HeartRateMetric(logged.getId(), val);
            heartRateDAO.create(h);
            recent.add(h);
        } catch (Exception e) {
            AlertUtil.showErrorAlert("Datos inválidos", "Ingrese solo números enteros válidos.");
        }
    }

    public void savePressure(ActionEvent actionEvent) {
        try {
            int sys = Integer.parseInt(pressureSystolicField.getText().strip());
            int dia = Integer.parseInt(pressureDiastolicField.getText().strip());
            pressureSystolicField.clear();
            pressureDiastolicField.clear();
            PressureMetric p = new PressureMetric(logged.getId(), sys, dia);
            pressureDAO.create(p);
            recent.add(p);
        } catch (Exception e) {
            AlertUtil.showErrorAlert("Datos inválidos", "Ingrese solo números enteros válidos.");
        }
    }

    public void saveGlucose(ActionEvent actionEvent) {
        try {
            int val = Integer.parseInt(glucoseField.getText().strip());
            glucoseField.clear();
            GlucoseMetric g = new GlucoseMetric(logged.getId(), val);
            glucoseDAO.create(g);
            recent.add(g);
        } catch (Exception e) {
            AlertUtil.showErrorAlert("Datos inválidos", "Ingrese solo números enteros válidos.");
        }
    }

    public void saveWeight(ActionEvent actionEvent) {
        try {
            int wVal = Integer.parseInt(weightField.getText().strip());
            int hVal = Integer.parseInt(heightField.getText().strip());
            weightField.clear();
            heightField.clear();
            WeightMetric w = new WeightMetric(logged.getId(), hVal, wVal);
            weightDAO.create(w);
            recent.add(w);
        } catch (Exception e) {
            AlertUtil.showErrorAlert("Datos inválidos", "Ingrese solo números enteros válidos.");
        }
    }

    public void saveOxygen(ActionEvent actionEvent) {
        try {
            int oVal = Integer.parseInt(oxygenField.getText().strip());
            if (oVal < 0 || oVal > 100) throw new IllegalArgumentException();
            oxygenField.clear();
            OxygenMetric o = new OxygenMetric(logged.getId(), oVal);
            oxygenDAO.create(o);
            recent.add(o);
        } catch (Exception e) {
            AlertUtil.showErrorAlert("Datos inválidos", "Ingrese un porcentaje válido entre 0 y 100.");
        }
    }

    /********************************** ANÁLISIS Y ALERTAS (STRATEGY) ******************************************/

    private void updateAlertLabel() {
        showTendencies();
        alerts.addListener((ListChangeListener<MetricAlert>) change -> {
            while (change.next()) {
                Platform.runLater(this::showTendencies);
            }
        });
    }

    public void analyzeMetrics(ActionEvent event) {
        if (monitoring == null) {
            AlertUtil.showErrorAlert("Sin médico asignado", "Necesitas un médico asignado antes de analizar tus métricas.");
            return;
        }

        HealthTrendAnalyzer analyzer = new HealthTrendAnalyzer(recent);

        if (analyzer.hasDangerousTendencies()) {
            MetricAlert a = analyzer.getAlert(logged.getId(), monitoring.getId());
            registerAlert(a);
        } else {
            AlertUtil.showInfoAlert("Métricas correctas", "Tus métricas se encuentran en rangos normales. ¡Continúa así!");
        }

        pressureRecommendationLabel.setText(analyzer.getPressureRecommendation());
        glucoseRecommendationLabel.setText(analyzer.getGlucoseRecommendation());
        heartRateRecommendationLabel.setText(analyzer.getHeartRateRecommendation());
        weightRecommendationLabel.setText(analyzer.getWeightRecommendation());
        if (oxygenRecommendationLabel != null) {
            oxygenRecommendationLabel.setText(analyzer.getOxygenRecommendation());
        }
    }

    private void registerAlert(MetricAlert a) {
        alertDAO.create(a,
                () -> Platform.runLater(() ->
                        AlertUtil.showInfoAlert("Tendencia peligrosa", "Se detectó una tendencia peligrosa. Se ha enviado una alerta a tu médico.")),
                () -> Platform.runLater(() ->
                        AlertUtil.showInfoAlert("No se creó la alerta", "Ya se ha registrado una alerta hoy. Espera a mañana para realizar otra."))
        );
    }

    private void showTendencies() {
        if (monitoring == null) healthAlertLabel.setText("Necesitas un médico asignado para realizar un análisis de tus métricas.");
        else if (alerts.isEmpty()) healthAlertLabel.setText("Tus métricas se encuentran en rangos normales.");
        else healthAlertLabel.setText("Tienes " + alerts.size() + " alerta(s). Espera la respuesta de tu médico en la sección de comentarios.");
    }

    /********************************** DISPLAYS E HISTORIAL (FACTORY) ******************************************/

    private void loadMetricDisplays() {
        loadDisplay(pressure, historyPressureContainer, PressureMetric.class);
        loadDisplay(heartRate, historyHeartRateContainer, HeartRateMetric.class);
        loadDisplay(glucose, historyGlucoseContainer, GlucoseMetric.class);
        loadDisplay(weight, historyWeightContainer, WeightMetric.class);
        loadDisplay(oxygen, historyOxygenContainer, OxygenMetric.class);
    }

    private void loadDisplay(ObservableList<Metric> list, VBox container, Class<? extends Metric> metricClass) {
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
                        Platform.runLater(() -> container.getChildren().addFirst(display));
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

    private void loadRecentDisplays() {
        recent = FXCollections.observableArrayList();
        recent.addAll(pressure);
        recent.addAll(heartRate);
        recent.addAll(glucose);
        recent.addAll(weight);
        recent.addAll(oxygen);

        recentMetricsContainer.getChildren().clear();
        for (Metric i : recent) {
            recentMetricsContainer.getChildren().addFirst(MetricDisplayFactory.createDisplay(i));
        }

        recent.addListener((ListChangeListener<? super Metric>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    for (Metric i : change.getAddedSubList()) {
                        Platform.runLater(() -> recentMetricsContainer.getChildren().addFirst(MetricDisplayFactory.createDisplay(i)));
                    }
                }
                refreshCharts();
            }
        });
    }

    /********************************** SOLICITUD, COMENTARIOS Y RECETAS ******************************************/

    private void initDoctorsComboBox() {
        doctorsComboBox.setItems(doctors);
    }

    public void sendMonitoringRequest(ActionEvent actionEvent) {
        Doctor d = doctorsComboBox.getValue();
        doctorsComboBox.setValue(null);

        if (d == null) {
            AlertUtil.showErrorAlert("Seleccione médico", "No fue posible mandar la solicitud, por favor seleccione un médico.");
            return;
        }

        MonitoringRequest m = new MonitoringRequest(logged.getId(), d.getId());

        requestDAO.create(m,
                () -> Platform.runLater(() ->
                        AlertUtil.showInfoAlert("Solicitud enviada", "Una solicitud de seguimiento médico fue enviada a " + d + ".")),
                () -> Platform.runLater(() ->
                        AlertUtil.showErrorAlert("Solicitud no enviada", "La solicitud no fue enviada. Por favor inténtelo de nuevo."))
        );

        showDoctorInfo();
    }

    public void showComments() {
        doctorCommentsContainer.getChildren().clear();
        for (Comment i : comments) {
            doctorCommentsContainer.getChildren().add(new CommentDisplay(i));
        }

        comments.addListener((ListChangeListener<Comment>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    for (Comment i : change.getAddedSubList()) {
                        CommentDisplay display = new CommentDisplay(i);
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

    private void loadPrescriptionDisplays() {
        prescriptionsContainer.getChildren().clear();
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
        display.hideRemoveButton();
        return display;
    }

    private void deletePrescriptionDisplay(Prescription p) {
        for (Node i : prescriptionsContainer.getChildren()) {
            if (i instanceof PrescriptionDisplay display && display.displaysPrescription(p)) {
                Platform.runLater(() -> prescriptionsContainer.getChildren().remove(i));
                break;
            }
        }
    }

    /********************************** GRÁFICOS (FACTORY + CLIMA) ******************************************/

    private void refreshCharts() {
        if (pressure == null) return;
        patientPressureChartContainer.getChildren().setAll(
                ChartFactory.createChart(ChartFactory.ChartType.PRESSURE, pressure));
        patientGlucoseChartContainer.getChildren().setAll(
                ChartFactory.createChart(ChartFactory.ChartType.GLUCOSE, glucose));
        patientHeartRateChartContainer.getChildren().setAll(
                ChartFactory.createChart(ChartFactory.ChartType.HEART_RATE, heartRate));
        patientWeightChartContainer.getChildren().setAll(
                ChartFactory.createChart(ChartFactory.ChartType.WEIGHT, weight));
        patientOxygenChartContainer.getChildren().setAll(
                ChartFactory.createChart(ChartFactory.ChartType.OXYGEN, oxygen));
    }
}