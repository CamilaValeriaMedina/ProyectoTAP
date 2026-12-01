package model;

public class GlucoseMetric extends Metric {
    private int glucose;

    public GlucoseMetric(String userId, int glucose) {
        super();
        this.userId = userId;
        this.glucose = glucose;
    }
    public GlucoseMetric() {}
    public int getGlucose() { return glucose; }
    public void setGlucose(int glucose) { this.glucose = glucose; }
    @Override public String toString() { return super.toString() + " (glucosa)"; }
}
