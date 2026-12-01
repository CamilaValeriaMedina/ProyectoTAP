package model;

public class HeartRateMetric extends Metric {
    private int heartRate;

    public HeartRateMetric(String userId, int heartRate) {
        super();
        this.userId = userId;
        this.heartRate = heartRate;
    }
    public HeartRateMetric() {}
    public int getHeartRate() { return heartRate; }
    public void setHeartRate(int heartRate) { this.heartRate = heartRate; }
    @Override public String toString() { return super.toString() + " (Frecuencia cardiaca)"; }
}
