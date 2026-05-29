package com.piedrazul.citas.domain.builder;

import com.piedrazul.citas.domain.exception.DisponibilidadNoDisponibleException;
import com.piedrazul.citas.domain.exception.MedicoNoDisponibleException;
import com.piedrazul.citas.domain.exception.PacienteNoExisteException;
import com.piedrazul.citas.domain.model.*;
import com.piedrazul.citas.domain.valueobjects.MedicoId;
import com.piedrazul.citas.domain.valueobjects.PacienteId;
import com.piedrazul.citas.domain.valueobjects.UsuarioId;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class CitaBuilderTest {

    @Test
    void citaManualBuilder_conDatosValidos_construyeCitaProgramada() {
        LocalDateTime fechaHora = LocalDateTime.now().plusDays(3).withHour(9).withMinute(0).withSecond(0).withNano(0);

        Cita cita = builderManualValido(fechaHora).build();

        assertEquals(EstadoCita.PROGRAMADA, cita.getEstado());
        assertEquals(PacienteId.of(1L), cita.getPacienteId());
        assertEquals(MedicoId.of(1L), cita.getMedicoId());
    }

    @Test
    void citaManualBuilder_rechazaPacienteInactivo() {
        LocalDateTime fechaHora = LocalDateTime.now().plusDays(3).withHour(9).withMinute(0).withSecond(0).withNano(0);
        CitaManualBuilder builder = new CitaManualBuilder();

        builder.conPaciente(PacienteId.of(1L), new PacienteSnapshot(PacienteId.of(1L), "Paciente", "p@test.com", "300", false))
                .conMedico(MedicoId.of(1L), medicoActivo())
                .creadaPor(UsuarioId.of(1L))
                .paraFecha(fechaHora)
                .conDisponibilidad(disponibilidadPara(MedicoId.of(1L), fechaHora));

        assertThrows(PacienteNoExisteException.class, builder::build);
    }

    @Test
    void citaManualBuilder_rechazaMedicoInactivo() {
        LocalDateTime fechaHora = LocalDateTime.now().plusDays(3).withHour(9).withMinute(0).withSecond(0).withNano(0);
        CitaManualBuilder builder = new CitaManualBuilder();

        builder.conPaciente(PacienteId.of(1L), pacienteActivo())
                .conMedico(MedicoId.of(1L), new MedicoSnapshot(MedicoId.of(1L), "Medico", "m@test.com", "General", EstadoMedico.INACTIVO))
                .creadaPor(UsuarioId.of(1L))
                .paraFecha(fechaHora)
                .conDisponibilidad(disponibilidadPara(MedicoId.of(1L), fechaHora));

        assertThrows(MedicoNoDisponibleException.class, builder::build);
    }

    @Test
    void citaManualBuilder_rechazaHorarioSinDisponibilidad() {
        LocalDateTime fechaHora = LocalDateTime.now().plusDays(3).withHour(9).withMinute(0).withSecond(0).withNano(0);
        DisponibilidadSnapshot disponibilidad = new DisponibilidadSnapshot(MedicoId.of(1L), 30);
        CitaManualBuilder builder = new CitaManualBuilder();

        builder.conPaciente(PacienteId.of(1L), pacienteActivo())
                .conMedico(MedicoId.of(1L), medicoActivo())
                .creadaPor(UsuarioId.of(1L))
                .paraFecha(fechaHora)
                .conDisponibilidad(disponibilidad);

        assertThrows(DisponibilidadNoDisponibleException.class, builder::build);
    }

    @Test
    void citaAutonomaBuilder_rechazaCitasConMenosDe24Horas() {
        LocalDateTime fechaHora = LocalDateTime.now().plusHours(2).withSecond(0).withNano(0);
        CitaAutonomaBuilder builder = new CitaAutonomaBuilder();

        builder.conPaciente(PacienteId.of(1L), pacienteActivo())
                .conMedico(MedicoId.of(1L), medicoActivo())
                .creadaPor(UsuarioId.of(1L))
                .paraFecha(fechaHora)
                .conDisponibilidad(disponibilidadPara(MedicoId.of(1L), fechaHora));

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void factoryDeBuilders_retornaBuilderSegunTipoDeAgendamiento() {
        assertInstanceOf(CitaManualBuilder.class, CitaBuilderFactory.crear(TipoAgendamiento.MANUAL));
        assertInstanceOf(CitaAutonomaBuilder.class, CitaBuilderFactory.crear(TipoAgendamiento.AUTONOMO));
        assertNull(CitaBuilderFactory.crear(TipoAgendamiento.REAGENDAMIENTO));
    }

    private CitaManualBuilder builderManualValido(LocalDateTime fechaHora) {
        CitaManualBuilder builder = new CitaManualBuilder();
        builder.conPaciente(PacienteId.of(1L), pacienteActivo())
                .conMedico(MedicoId.of(1L), medicoActivo())
                .creadaPor(UsuarioId.of(1L))
                .paraFecha(fechaHora)
                .conDisponibilidad(disponibilidadPara(MedicoId.of(1L), fechaHora));
        return builder;
    }

    private PacienteSnapshot pacienteActivo() {
        return new PacienteSnapshot(PacienteId.of(1L), "Paciente Prueba", "paciente@test.com", "3000000000", true);
    }

    private MedicoSnapshot medicoActivo() {
        return new MedicoSnapshot(MedicoId.of(1L), "Medico Prueba", "medico@test.com", "General", EstadoMedico.ACTIVO);
    }

    private DisponibilidadSnapshot disponibilidadPara(MedicoId medicoId, LocalDateTime fechaHora) {
        DisponibilidadSnapshot disponibilidad = new DisponibilidadSnapshot(medicoId, 30);
        disponibilidad.agregarHorarioSemanal(
                fechaHora.getDayOfWeek(),
                new TimeRange(fechaHora.toLocalTime(), fechaHora.toLocalTime().plusMinutes(30))
        );
        return disponibilidad;
    }
}
