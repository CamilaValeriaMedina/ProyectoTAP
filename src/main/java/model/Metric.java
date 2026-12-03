package model;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Clase base de todas las mediciones de signos vitales de un paciente.
 * <p>
 * Guarda los datos comunes a cualquier medición: identificador, paciente
 * al que pertenece, fecha y hora. Cada tipo de signo vital (presión, glucosa,
 * frecuencia cardiaca, peso y oxígeno) es una subclase con sus propios valores.
 *
 * @author Camila Medina
 * @version 1.1
 * @see PressureMetric
 * @see GlucoseMetric
 * @see HeartRateMetric
 * @see WeightMetric
 * @see OxygenMetric
 */
public abstract class Metric {
    /** Identificador único de la medición (UUID). */
    protected String id;
    /** Identificador del paciente al que pertenece la medición. */
    protected String userId;
    /** Fecha de la medición en formato ISO (aaaa-mm-dd). */
    protected String date;
    /** Hora de la medición en formato ISO (hh:mm:ss). */
    protected String time;
    /** Fecha de la medición como objeto {@link LocalDate}. */
    protected LocalDate dateObj;
    /** Hora de la medición como objeto {@link LocalTime}. */
    protected LocalTime timeObj;

    /**
     * Crea una medición vacía con la fecha y la hora actuales.
     */
    public Metric() {
        id = "";
        userId = "";
        dateObj = LocalDate.now();
        timeObj = LocalTime.now();
        date = dateObj.toString();
        time = timeObj.toString();
    }

    /**
     * @return el identificador de la medición
     */
    public String getId() { return id; }

    /**
     * @param id nuevo identificador de la medición
     */
    public void setId(String id) { this.id = id; }

    /**
     * @return el identificador del paciente dueño de la medición
     */
    public String getUserId() { return userId; }

    /**
     * @param userId identificador del paciente dueño de la medición
     */
    public void setUserId(String userId) { this.userId = userId; }

    /**
     * @return la fecha de la medición en formato aaaa-mm-dd
     */
    public String getDate() { return date; }

    /**
     * Cambia la fecha de la medición y actualiza también {@link #getDateObj()}.
     *
     * @param date fecha en formato aaaa-mm-dd
     * @throws java.time.format.DateTimeParseException si el texto no es una fecha válida
     */
    public void setDate(String date) {
        this.date = date;
        if (date != null && !date.isEmpty()) this.dateObj = LocalDate.parse(date);
    }

    /**
     * @return la hora de la medición en formato hh:mm:ss
     */
    public String getTime() { return time; }

    /**
     * Cambia la hora de la medición y actualiza también {@link #getTimeObj()}.
     *
     * @param time hora en formato hh:mm o hh:mm:ss
     * @throws java.time.format.DateTimeParseException si el texto no es una hora válida
     */
    public void setTime(String time) {
        this.time = time;
        if (time != null && !time.isEmpty()) this.timeObj = LocalTime.parse(time);
    }

    /**
     * @return la fecha de la medición como {@link LocalDate}
     */
    public LocalDate getDateObj() { return dateObj; }

    /**
     * @return la hora de la medición como {@link LocalTime}
     */
    public LocalTime getTimeObj() { return timeObj; }

    /**
     * Dos mediciones son iguales si son de la misma clase y tienen
     * el mismo identificador (no vacío).
     *
     * @param o objeto a comparar
     * @return {@code true} si representan la misma medición
     */
    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (o == null || this.getClass() != o.getClass()) return false;
        Metric m = (Metric) o;
        if (m.getId() == null || m.getId().isEmpty()) return false;
        return m.getId().equals(id);
    }

    /**
     * @return texto con el paciente, la fecha y la hora de la medición
     */
    @Override
    public String toString() {
        return userId + ": " + date + ", " + timeObj.getHour() + ":" + timeObj.getMinute();
    }
}
