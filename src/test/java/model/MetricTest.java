package model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de {@link Metric} y de sus subclases:
 * constructores, getters/setters, fechas e igualdad.
 */
@DisplayName("Metric - datos comunes de las mediciones")
class MetricTest {

    @Test
    @DisplayName("Una medición nueva tiene la fecha de hoy")
    void constructorUsaFechaActual() {
        GlucoseMetric g = new GlucoseMetric("p1", 100);
        assertEquals(LocalDate.now(), g.getDateObj());
        assertEquals(LocalDate.now().toString(), g.getDate());
        assertNotNull(g.getTimeObj());
    }

    @Test
    @DisplayName("Los constructores guardan el paciente y los valores")
    void constructoresGuardanValores() {
        PressureMetric p = new PressureMetric("p1", 120, 80);
        assertEquals("p1", p.getUserId());
        assertEquals(120, p.getSystolic());
        assertEquals(80, p.getDiastolic());

        assertEquals(95, new GlucoseMetric("p1", 95).getGlucose());
        assertEquals(72, new HeartRateMetric("p1", 72).getHeartRate());
        assertEquals(98, new OxygenMetric("p1", 98).getOxygen());
    }

    @Test
    @DisplayName("setDate y setTime actualizan los objetos LocalDate y LocalTime")
    void setDateYSetTimeActualizanObjetos() {
        HeartRateMetric h = new HeartRateMetric();
        h.setDate("2025-03-15");
        h.setTime("08:30");

        assertEquals(LocalDate.of(2025, 3, 15), h.getDateObj());
        assertEquals(LocalTime.of(8, 30), h.getTimeObj());
    }

    @Test
    @DisplayName("Una fecha con formato inválido lanza DateTimeParseException")
    void fechaInvalidaLanzaExcepcion() {
        OxygenMetric o = new OxygenMetric();
        assertThrows(DateTimeParseException.class, () -> o.setDate("15/03/2025"));
    }

    @Test
    @DisplayName("Dos mediciones del mismo tipo con el mismo id son iguales")
    void mismoIdMismaClaseSonIguales() {
        GlucoseMetric a = new GlucoseMetric("p1", 100);
        GlucoseMetric b = new GlucoseMetric("p1", 150);
        a.setId("abc");
        b.setId("abc");
        assertEquals(a, b);
    }

    @Test
    @DisplayName("Mediciones de distinto tipo nunca son iguales")
    void distintaClaseNoSonIguales() {
        GlucoseMetric g = new GlucoseMetric("p1", 100);
        HeartRateMetric h = new HeartRateMetric("p1", 100);
        g.setId("abc");
        h.setId("abc");
        assertNotEquals(g, h);
    }

    @Test
    @DisplayName("Una medición sin id no es igual a otra")
    void idVacioNoEsIgual() {
        GlucoseMetric a = new GlucoseMetric("p1", 100);
        GlucoseMetric b = new GlucoseMetric("p1", 100);
        assertNotEquals(a, b);
        assertEquals(a, a); // pero sí es igual a sí misma
    }
}
