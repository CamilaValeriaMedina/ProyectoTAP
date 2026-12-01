package model;

public class WeightMetric extends Metric {
    private int weight;
    private int height;
    private double bmi;

    public WeightMetric(String userId, int height, int weight) {
        super();
        this.userId = userId;
        this.weight = weight;
        this.height = height;
        calculateBmi();
    }

    public WeightMetric() {}

    private void calculateBmi() {
        double mHeight = ((double) height) * 0.01;
        bmi = mHeight > 0 ? ((double) weight) / Math.pow(mHeight, 2) : 0;
    }

    public int getWeight() { return weight; }
    public void setWeight(int weight) { this.weight = weight; calculateBmi(); }

    public int getHeight() { return height; }
    public void setHeight(int height) { this.height = height; calculateBmi(); }

    public double getBmi() { return bmi; }
    public void setBmi(double bmi) { this.bmi = bmi; }

    @Override
    public String toString() {
        return super.toString() + " (peso/imc)";
    }
}
