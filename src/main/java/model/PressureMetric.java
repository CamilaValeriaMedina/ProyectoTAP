package model;

public class PressureMetric extends Metric {
    private int systolic;
    private int diastolic;

    public PressureMetric(String userId, int systolic, int diastolic) {
        super();
        this.userId = userId;
        this.systolic = systolic;
        this.diastolic = diastolic;
    }
    public PressureMetric() {}
    public int getSystolic() { return systolic; }
    public void setSystolic(int systolic) { this.systolic = systolic; }
    public int getDiastolic() { return diastolic; }
    public void setDiastolic(int diastolic) { this.diastolic = diastolic; }
    @Override public String toString() { return super.toString() + " (presion arterial)"; }
}
