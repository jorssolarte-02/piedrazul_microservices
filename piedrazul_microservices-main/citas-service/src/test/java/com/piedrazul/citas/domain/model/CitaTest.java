package com.piedrazul.citas.domain.model;

import com.piedrazul.citas.domain.exception.CitaNoCancelableException;
import com.piedrazul.citas.domain.valueobjects.CitaId;
import com.piedrazul.citas.domain.valueobjects.MedicoId;
import com.piedrazul.citas.domain.valueobjects.PacienteId;
import com.piedrazul.citas.domain.valueobjects.UsuarioId;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class CitaTest {

    @Test
    void constructor_creaCitaEnEstadoProgramada() {
        LocalDateTime fechaHora = LocalDateTime.now().plusDays(2);

        Cita cita = nuevaCita(fechaHora);

        assertNotNull(cita.getId());
        assertEquals(PacienteId.of(1L), cita.getPacienteId());
        assertEquals(MedicoId.of(1L), cita.getMedicoId());
        assertEquals(UsuarioId.of(1L), cita.getCreadoPor());
        assertEquals(fechaHora, cita.getFechaHora());
        assertEquals(EstadoCita.PROGRAMADA, cita.getEstado());
        assertNotNull(cita.getAudit());
    }

    @Test
    void cancelar_citaProgramada_cambiaEstadoYRegistraMotivo() {
        Cita cita = nuevaCita(LocalDateTime.now().plusDays(2));

        cita.cancelar("Paciente solicitó cancelar");

        assertEquals(EstadoCita.CANCELADA, cita.getEstado());
        assertEquals("Paciente solicitó cancelar", cita.getMotivoCancelacion());
    }

    @Test
    void cancelar_citaAtendida_lanzaExcepcion() {
        Cita cita = reconstruirConEstado(EstadoCita.ATENDIDA, LocalDateTime.now().minusDays(1));

        assertThrows(CitaNoCancelableException.class, () -> cita.cancelar("No aplica"));
    }

    @Test
    void reagendar_citaProgramadaConDisponibilidad_cambiaFechaYEstado() {
        LocalDateTime fechaOriginal = LocalDateTime.now().plusDays(2).withHour(9).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime nuevaFecha = fechaOriginal.plusDays(1).withHour(10).withMinute(0);
        Cita cita = nuevaCita(fechaOriginal);
        DisponibilidadSnapshot disponibilidad = disponibilidadPara(MedicoId.of(1L), nuevaFecha, 30);

        cita.reagendar(nuevaFecha, disponibilidad);

        assertEquals(nuevaFecha, cita.getFechaHora());
        assertEquals(EstadoCita.REAGENDADA, cita.getEstado());
    }

    @Test
    void marcarComoAtendida_citaConfirmada_cambiaEstadoYFechaAsistencia() {
        Cita cita = reconstruirConEstado(EstadoCita.CONFIRMADA, LocalDateTime.now().minusHours(1));

        cita.marcarComoAtendida();

        assertEquals(EstadoCita.ATENDIDA, cita.getEstado());
        assertNotNull(cita.getFechaAsistencia());
    }

    @Test
    void marcarComoNoAsistida_citaFutura_lanzaExcepcion() {
        Cita cita = reconstruirConEstado(EstadoCita.CONFIRMADA, LocalDateTime.now().plusDays(1));

        assertThrows(IllegalStateException.class, cita::marcarComoNoAsistida);
    }

    private Cita nuevaCita(LocalDateTime fechaHora) {
        return new Cita(
                CitaId.generate(),
                PacienteId.of(1L),
                MedicoId.of(1L),
                UsuarioId.of(1L),
                fechaHora
        );
    }

    private Cita reconstruirConEstado(EstadoCita estado, LocalDateTime fechaHora) {
        return Cita.reconstruir(
                CitaId.generate(),
                PacienteId.of(1L),
                MedicoId.of(1L),
                UsuarioId.of(1L),
                fechaHora,
                estado,
                null,
                null,
                LocalDateTime.now().minusDays(3),
                LocalDateTime.now().minusDays(2),
                "unit-test"
        );
    }

    private DisponibilidadSnapshot disponibilidadPara(MedicoId medicoId, LocalDateTime fechaHora, int intervaloMinutos) {
        DisponibilidadSnapshot disponibilidad = new DisponibilidadSnapshot(medicoId, intervaloMinutos);
        disponibilidad.agregarHorarioSemanal(
                fechaHora.getDayOfWeek(),
                new TimeRange(fechaHora.toLocalTime().minusHours(1), fechaHora.toLocalTime().plusHours(1))
        );
        return disponibilidad;
    }
}
