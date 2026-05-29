package com.piedrazul.personas.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MedicoTest {

    @Test
    void crear_inicializaMedicoActivo() {
        Medico medico = Medico.crear(1L, TipoProfesional.MEDICO);

        assertEquals(1L, medico.getPersonaId());
        assertEquals(TipoProfesional.MEDICO, medico.getTipoProfesional());
        assertEquals(EstadoMedico.ACTIVO, medico.getEstado());
        assertTrue(medico.estaActivo());
    }

    @Test
    void constructor_rechazaPersonaIdTipoProfesionalYEstadoInvalidos() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new Medico(null, TipoProfesional.MEDICO, EstadoMedico.ACTIVO)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Medico(0L, TipoProfesional.MEDICO, EstadoMedico.ACTIVO)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Medico(1L, null, EstadoMedico.ACTIVO)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Medico(1L, TipoProfesional.MEDICO, null))
        );
    }

    @Test
    void cambiarEstado_actualizaEstadoYActividad() {
        Medico medico = Medico.crear(1L, TipoProfesional.TERAPISTA);

        medico.cambiarEstado(EstadoMedico.INACTIVO);

        assertEquals(EstadoMedico.INACTIVO, medico.getEstado());
        assertFalse(medico.estaActivo());
    }

    @Test
    void actualizarIntervalo_rechazaMinutosInvalidos() {
        Medico medico = Medico.crear(1L, TipoProfesional.MEDICO);

        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> medico.actualizarIntervalo(null)),
                () -> assertThrows(IllegalArgumentException.class, () -> medico.actualizarIntervalo(0)),
                () -> assertThrows(IllegalArgumentException.class, () -> medico.actualizarIntervalo(-15))
        );
    }
}
