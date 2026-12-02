package model;

import java.time.LocalDate;
import java.time.LocalTime;

public class MetricAlert {
    private String id;
    private String patientId;
    private String doctorId;
    private int dangerousPressureCounter;
    private int dangerousGlucoseCounter;
    private int dangerousHeartRateCounter;
    private int dangerousWeightCounter;
    private String date;
    private String time;
    private LocalDate dateObj;
    private LocalTime timeObj;

    public MetricAlert(String patientId, String doctorId,
                       int dangerousPressureCounter, int dangerousGlucoseCounter,
                       int dangerousHeartRateCounter, int dangerousWeightCounter) {
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.dangerousPressureCounter = dangerousPressureCounter;
        this.dangerousGlucoseCounter = dangerousGlucoseCounter;
        this.dangerousHeartRateCounter = dangerousHeartRateCounter;
        this.dangerousWeightCounter = dangerousWeightCounter;
        this.dateObj = LocalDate.now();
        this.timeObj = LocalTime.now();
        this.date = dateObj.toString();
        this.time = timeObj.toString();
    }

    public MetricAlert() {}

    private MetricAlert(Builder builder) {
        this.id = builder.id;
        this.patientId = builder.patientId;
        this.doctorId = builder.doctorId;
        this.dangerousPressureCounter = builder.dangerousPressureCounter;
        this.dangerousGlucoseCounter = builder.dangerousGlucoseCounter;
        this.dangerousHeartRateCounter = builder.dangerousHeartRateCounter;
        this.dangerousWeightCounter = builder.dangerousWeightCounter;
        this.dateObj = (builder.date != null) ? LocalDate.parse(builder.date) : LocalDate.now();
        this.timeObj = (builder.time != null) ? LocalTime.parse(builder.time) : LocalTime.now();
        this.date = dateObj.toString();
        this.time = timeObj.toString();
    }

    public static class Builder {
        private String id = "";
        private String patientId;
        private String doctorId;
        private int dangerousPressureCounter = 0;
        private int dangerousGlucoseCounter = 0;
        private int dangerousHeartRateCounter = 0;
        private int dangerousWeightCounter = 0;
        private String date;
        private String time;

        public Builder id(String id) { this.id = id; return this; }
        public Builder patientId(String patientId) { this.patientId = patientId; return this; }
        public Builder doctorId(String doctorId) { this.doctorId = doctorId; return this; }
        public Builder dangerousPressureCounter(int v) { this.dangerousPressureCounter = v; return this; }
        public Builder dangerousGlucoseCounter(int v) { this.dangerousGlucoseCounter = v; return this; }
        public Builder dangerousHeartRateCounter(int v) { this.dangerousHeartRateCounter = v; return this; }
        public Builder dangerousWeightCounter(int v) { this.dangerousWeightCounter = v; return this; }
        public Builder date(String date) { this.date = date; return this; }
        public Builder time(String time) { this.time = time; return this; }

        public MetricAlert build() {
            return new MetricAlert(this);
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public String getDoctorId() { return doctorId; }
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }

    public int getDangerousPressureCounter() { return dangerousPressureCounter; }
    public void setDangerousPressureCounter(int v) { this.dangerousPressureCounter = v; }

    public int getDangerousGlucoseCounter() { return dangerousGlucoseCounter; }
    public void setDangerousGlucoseCounter(int v) { this.dangerousGlucoseCounter = v; }

    public int getDangerousHeartRateCounter() { return dangerousHeartRateCounter; }
    public void setDangerousHeartRateCounter(int v) { this.dangerousHeartRateCounter = v; }

    public int getDangerousWeightCounter() { return dangerousWeightCounter; }
    public void setDangerousWeightCounter(int v) { this.dangerousWeightCounter = v; }

    public String getDate() { return date; }
    public void setDate(String date) {
        this.date = date;
        if (date != null && !date.isEmpty()) this.dateObj = LocalDate.parse(date);
    }

    public String getTime() { return time; }
    public void setTime(String time) {
        this.time = time;
        if (time != null && !time.isEmpty()) this.timeObj = LocalTime.parse(time);
    }

    public int getAllDangerousTendencies() {
        return dangerousPressureCounter + dangerousGlucoseCounter + dangerousHeartRateCounter + dangerousWeightCounter;
    }

    public LocalDate getDateObj() { return dateObj; }
    public LocalTime getTimeObj() { return timeObj; }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof MetricAlert m)) return false;
        if (m.getId() == null || m.getId().isEmpty()) return false;
        return m.getId().equals(id);
    }
}