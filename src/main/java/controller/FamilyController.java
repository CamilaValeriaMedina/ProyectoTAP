package controller;

import daos.FamilyMemberDAO;
import daos.MetricDAO;
import daos.PatientDAO;
import model.*;
import patterns.factory.ChartFactory;
import patterns.factory.MetricDisplayFactory;
import alerta.AlertUtil;
import views.MetricDisplay;
import views.PatientDisplay;
import util.SearchUtil;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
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

public class FamilyController {

    private static final String VIEW_PATH = "/com/ejemplo/consultasmedicas/view/";

    public Label familyNameLabel;
    public ScrollPane mainScrollPane;
    public StackPane mainContent;

    // Dashboard
    public VBox dashboardSection;
    public Label patientCountLabel;
    public Label lastAlertLabel;
    public VBox alertsContainer;
    public TextField patientEmailField;
    public PasswordField patientPasswordField;

    // Pacientes
    public VBox patientsListSection;
    public TextField searchPatientField;
    public VBox patientsContainer;

    // Métricas
    public VBox metricsSection;
    public ComboBox<Patient> patientSelector;
    public TabPane metricsTabPane;
    public VBox pressureMetricsContainer;
    public VBox glucoseMetricsContainer;
    public VBox heartRateMetricsContainer;
    public VBox weightMetricsContainer;
    public VBox oxygenMetricsContainer;

    // Gráficos
    public VBox chartsSection;
    public ComboBox<Patient> patientChartSelector;
    public TabPane chartsTabPane;
    public VBox pressureChartContainer;
    public VBox glucoseChartContainer;
    public VBox heartRateChartContainer;
    public VBox weightChartContainer;
    public VBox oxygenChartContainer;

    private FamilyMemberDAO familyDAO;
    private FamilyMember logged;
    private ObservableList<Patient> familyPatients;
    private PatientDAO patientDAO;

    public void initialize() {
        hideAllSections();
        dashboardSection.setManaged(true);
        dashboardSection.setVisible(true);

        // Filtra la lista de pacientes mientras se escribe
        searchPatientField.textProperty().addListener((obs, oldText, newText) -> applyPatientsFilter(newText));
    }

    public void setLoggedUser(FamilyMemberDAO familyDAO, FamilyMember logged, PatientDAO patientDAO) {
        this.familyDAO = familyDAO;
        this.logged = logged;
        this.patientDAO = patientDAO;

        familyNameLabel.setText(logged.getName());

        createFamilyPatientsList();
        loadPatients();
    }

    public void showDashboard(ActionEvent actionEvent) {
        hideAllSections();
        dashboardSection.setManaged(true);
        dashboardSection.setVisible(true);
    }

    public void showPatientsList(ActionEvent actionEvent) {
        hideAllSections();
        patientsListSection.setManaged(true);
        patientsListSection.setVisible(true);
    }

    public void showMetrics(ActionEvent actionEvent) {
        hideAllSections();
        metricsSection.setManaged(true);
        metricsSection.setVisible(true);
    }

    public void showCharts(ActionEvent actionEvent) {
        hideAllSections();
        chartsSection.setManaged(true);
        chartsSection.setVisible(true);
    }

    private void hideAllSections() {
        for (Node i : mainContent.getChildren()) {
            i.setManaged(false);
            i.setVisible(false);
        }
    }

    public void logout(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(VIEW_PATH + "authentication-view.fxml"));
        Parent root = loader.load();
        Scene currentScene = ((Node) event.getSource()).getScene();
        Stage stage = (Stage) currentScene.getWindow();
        stage.setScene(new Scene(root, currentScene.getWidth(), currentScene.getHeight()));
        stage.show();
    }

    private void reloadTab(TabPane pane) {
        Tab selected = pane.getSelectionModel().getSelectedItem();
        pane.getSelectionModel().clearSelection();
        pane.getSelectionModel().select(selected);
    }

    public void addPatient(ActionEvent actionEvent) {
        String patientEmail = patientEmailField.getText().trim();
        String patientPassword = patientPasswordField.getText();
        cleanPatientForm();

        Patient patient = null;
        for (Patient i : patientDAO.getAll()) {
            if (i.getEmail().equalsIgnoreCase(patientEmail) && i.getPassword().equals(patientPassword)) {
                patient = i;
                break;
            }
        }

        if (patient == null) {
            AlertUtil.showErrorAlert("Paciente no encontrado", "No se encontró el paciente, verifique el email y la contraseña.");
            return;
        }

        if (logged.getPatientsId().contains(patient.getId())) {
            AlertUtil.showErrorAlert("Paciente registrado", "Ya ha registrado a este paciente.");
            return;
        }

        familyPatients.add(patient);
        logged.addPatientId(patient.getId());

        familyDAO.update(logged,
                () -> Platform.runLater(() ->
                        AlertUtil.showInfoAlert("Paciente agregado", "El paciente fue agregado correctamente a su cuenta.")),
                () -> Platform.runLater(() ->
                        AlertUtil.showErrorAlert("Error", "El paciente no pudo ser agregado, inténtelo de nuevo."))
        );
    }

    private void cleanPatientForm() {
        patientEmailField.clear();
        patientPasswordField.clear();
    }

    private void createFamilyPatientsList() {
        familyPatients = FXCollections.observableArrayList();
        patientSelector.setItems(familyPatients);
        patientChartSelector.setItems(familyPatients);

        for (String i : logged.getPatientsId()) {
            Patient p = patientDAO.get(i);
            if (p != null) familyPatients.add(p);
        }
    }

    private void loadPatients() {
        patientsContainer.getChildren().clear();

        for (Patient i : familyPatients) {
            PatientDisplay p = new PatientDisplay(i);
            addPatientEvents(p);
            patientsContainer.getChildren().add(p);
        }
        patientCountLabel.setText(String.valueOf(familyPatients.size()));

        familyPatients.addListener((ListChangeListener<Patient>) change -> {
            while (change.next()) {
                Platform.runLater(() -> patientCountLabel.setText(String.valueOf(familyPatients.size())));
                if (change.wasAdded()) {
                    for (Patient i : change.getAddedSubList()) {
                        if (i == null) continue;
                        PatientDisplay p = new PatientDisplay(i);
                        addPatientEvents(p);
                        Platform.runLater(() -> patientsContainer.getChildren().add(p));
                    }
                } else if (change.wasRemoved()) {
                    for (Patient i : change.getRemoved()) {
                        for (Node j : patientsContainer.getChildren()) {
                            if (j instanceof PatientDisplay display && display.displaysPatient(i)) {
                                Platform.runLater(() -> patientsContainer.getChildren().remove(j));
                                break;
                            }
                        }
                    }
                }
            }
        });
    }

    private void addPatientEvents(PatientDisplay p) {
        p.getCommentBtn().setManaged(false);
        p.getCommentBtn().setVisible(false);
        p.getRemoveBtn().setManaged(false);
        p.getRemoveBtn().setVisible(false);
        p.getVisualizeBtn().setManaged(false);
        p.getVisualizeBtn().setVisible(false);
    }

    public void filterPatients(ActionEvent actionEvent) {
        applyPatientsFilter(searchPatientField.getText());
    }

    /**
     * Muestra solo los pacientes cuyo nombre o correo coinciden con el texto.
     * No distingue mayúsculas ni acentos y acepta varias palabras.
     */
    private void applyPatientsFilter(String filter) {
        for (Node i : patientsContainer.getChildren()) {
            if (!(i instanceof PatientDisplay display)) continue;
            boolean match = SearchUtil.matches(filter, display.getPatientName(), display.getPatientEmail());
            i.setVisible(match);
            i.setManaged(match);
        }
    }

    public void clearFilter(ActionEvent actionEvent) {
        searchPatientField.clear();   // el listener vuelve a mostrar todos
        removeFilters();
    }

    private void removeFilters() {
        for (Node i : patientsContainer.getChildren()) {
            i.setVisible(true);
            i.setManaged(true);
        }
    }

    public void onPatientSelected(ActionEvent actionEvent) {
        if (patientSelector.getValue() != null) {
            loadMetricDisplays(patientSelector.getValue());
        }
    }

    private void loadMetricDisplays(Patient p) {
        MetricDAO pressureDAO = new MetricDAO(p, MetricDAO.PRESSURE);
        MetricDAO glucoseDAO = new MetricDAO(p, MetricDAO.GLUCOSE);
        MetricDAO heartRateDAO = new MetricDAO(p, MetricDAO.HEART_RATE);
        MetricDAO weightDAO = new MetricDAO(p, MetricDAO.WEIGHT);
        MetricDAO oxygenDAO = new MetricDAO(p, MetricDAO.OXYGEN);

        loadDisplay(pressureDAO.getAll(), pressureMetricsContainer, PressureMetric.class);
        loadDisplay(heartRateDAO.getAll(), heartRateMetricsContainer, HeartRateMetric.class);
        loadDisplay(glucoseDAO.getAll(), glucoseMetricsContainer, GlucoseMetric.class);
        loadDisplay(weightDAO.getAll(), weightMetricsContainer, WeightMetric.class);
        loadDisplay(oxygenDAO.getAll(), oxygenMetricsContainer, OxygenMetric.class);

        reloadTab(metricsTabPane);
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
                reloadTab(metricsTabPane);
            }
        });
    }

    public void onPatientChartSelected(ActionEvent actionEvent) {
        Patient selected = patientChartSelector.getValue();
        if (selected == null) return;

        MetricDAO pressureDAO = new MetricDAO(selected, MetricDAO.PRESSURE);
        MetricDAO glucoseDAO = new MetricDAO(selected, MetricDAO.GLUCOSE);
        MetricDAO heartRateDAO = new MetricDAO(selected, MetricDAO.HEART_RATE);
        MetricDAO weightDAO = new MetricDAO(selected, MetricDAO.WEIGHT);
        MetricDAO oxygenDAO = new MetricDAO(selected, MetricDAO.OXYGEN);

        pressureChartContainer.getChildren().setAll(
                ChartFactory.createChart(ChartFactory.ChartType.PRESSURE, pressureDAO.getAll()));
        glucoseChartContainer.getChildren().setAll(
                ChartFactory.createChart(ChartFactory.ChartType.GLUCOSE, glucoseDAO.getAll()));
        heartRateChartContainer.getChildren().setAll(
                ChartFactory.createChart(ChartFactory.ChartType.HEART_RATE, heartRateDAO.getAll()));
        weightChartContainer.getChildren().setAll(
                ChartFactory.createChart(ChartFactory.ChartType.WEIGHT, weightDAO.getAll()));
        oxygenChartContainer.getChildren().setAll(
                ChartFactory.createChart(ChartFactory.ChartType.OXYGEN, oxygenDAO.getAll()));
    }
}