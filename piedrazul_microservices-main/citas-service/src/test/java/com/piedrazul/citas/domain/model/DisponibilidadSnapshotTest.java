package com.piedrazul.citas.domain.model;

import com.piedrazul.citas.domain.valueobjects.MedicoId;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DisponibilidadSnapshotTest {

    @Test
    void estaDisponible_retornaTrueCuandoSlotCoincideConHorarioEIntervalo() {
        MedicoId medicoId = MedicoId.of(1L);
        LocalDateTime fechaHora = fechaDeProximo(DayOfWeek.MONDAY, 10, 0);
        DisponibilidadSnapshot snapshot = new DisponibilidadSnapshot(medicoId, 30);
        snapshot.agregarHorarioSemanal(DayOfWeek.MONDAY, new TimeRange(LocalTime.of(9, 0), LocalTime.of(12, 0)));

        assertTrue(snapshot.estaDisponible(medicoId, fechaHora));
    }

    @Test
    void estaDisponible_retornaFalseCuandoElMedicoNoCoincide() {
        MedicoId medicoId = MedicoId.of(1L);
        LocalDateTime fechaHora = fechaDeProximo(DayOfWeek.MONDAY, 10, 0);
        DisponibilidadSnapshot snapshot = new DisponibilidadSnapshot(medicoId, 30);
        snapshot.agregarHorarioSemanal(DayOfWeek.MONDAY, new TimeRange(LocalTime.of(9, 0), LocalTime.of(12, 0)));

        assertFalse(snapshot.estaDisponible(MedicoId.of(2L), fechaHora));
    }

    @Test
    void estaDisponible_retornaFalseCuandoElSlotEstaBloqueado() {
        MedicoId medicoId = MedicoId.of(1L);
        LocalDateTime fechaHora = fechaDeProximo(DayOfWeek.MONDAY, 10, 0);
        DisponibilidadSnapshot snapshot = new DisponibilidadSnapshot(medicoId, 30);
        snapshot.agregarHorarioSemanal(DayOfWeek.MONDAY, new TimeRange(LocalTime.of(9, 0), LocalTime.of(12, 0)));
        snapshot.agregarBloqueo(fechaHora);

        assertFalse(snapshot.estaDisponible(medicoId, fechaHora));
    }

    @Test
    void esSlotValido_retornaFalseCuandoLaHoraNoRespetaIntervalo() {
        MedicoId medicoId = MedicoId.of(1L);
        LocalDateTime fechaHora = fechaDeProximo(DayOfWeek.MONDAY, 10, 15);
        DisponibilidadSnapshot snapshot = new DisponibilidadSnapshot(medicoId, 30);
        snapshot.agregarHorarioSemanal(DayOfWeek.MONDAY, new TimeRange(LocalTime.of(9, 0), LocalTime.of(12, 0)));

        assertFalse(snapshot.esSlotValido(fechaHora));
    }

    @Test
    void agregarHorarioSemanalSinDuplicados_noDuplicaRangosIguales() {
        DisponibilidadSnapshot snapshot = new DisponibilidadSnapshot(MedicoId.of(1L), 30);
        TimeRange rango = new TimeRange(LocalTime.of(8, 0), LocalTime.of(9, 0));

        snapshot.agregarHorarioSemanalSinDuplicados(DayOfWeek.TUESDAY, rango);
        snapshot.agregarHorarioSemanalSinDuplicados(DayOfWeek.TUESDAY, rango);

        assertEquals(1, snapshot.getHorariosSemanales().get(DayOfWeek.TUESDAY).size());
    }

    @Test
    void reemplazarHorariosDelDia_sustituyeLaConfiguracionAnterior() {
        DisponibilidadSnapshot snapshot = new DisponibilidadSnapshot(MedicoId.of(1L), 30);
        snapshot.agregarHorarioSemanal(DayOfWeek.WEDNESDAY, new TimeRange(LocalTime.of(8, 0), LocalTime.of(9, 0)));

        snapshot.reemplazarHorariosDelDia(
                DayOfWeek.WEDNESDAY,
                List.of(new TimeRange(LocalTime.of(14, 0), LocalTime.of(16, 0)))
        );

        assertEquals(1, snapshot.getHorariosSemanales().get(DayOfWeek.WEDNESDAY).size());
        assertEquals(LocalTime.of(14, 0), snapshot.getHorariosSemanales().get(DayOfWeek.WEDNESDAY).get(0).getStart());
    }

    private LocalDateTime fechaDeProximo(DayOfWeek dia, int hora, int minuto) {
        LocalDateTime fecha = LocalDateTime.now().plusDays(1).withHour(hora).withMinute(minuto).withSecond(0).withNano(0);
        while (fecha.getDayOfWeek() != dia) {
            fecha = fecha.plusDays(1);
        }
        return fecha;
    }
}
