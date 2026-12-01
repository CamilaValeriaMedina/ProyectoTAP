package model;

import config.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

public class RecentMetrics {
    private final ObservableList<Metric> recent;

    public RecentMetrics(Patient patient) {
        ObservableList<Metric> all = DatabaseConnection.getInstance().metrics;
        this.recent = FXCollections.observableArrayList(
                all.filtered(m -> m.getUserId().equals(patient.getId()))
        );
        all.addListener((ListChangeListener<Metric>) c -> {
            while (c.next()) {
                if (c.wasAdded()) {
                    for (Metric m : c.getAddedSubList())
                        if (m.getUserId().equals(patient.getId())) recent.add(m);
                } else if (c.wasRemoved()) {
                    recent.removeAll(c.getRemoved());
                }
            }
        });
    }

    public ObservableList<Metric> getRecent() { return recent; }
}
