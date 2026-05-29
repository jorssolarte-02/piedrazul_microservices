package com.piedrazul.citas.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConfiguracionSistemaTest {

    @Test
    void constructor_aceptaSemanasMayoresACero() {
        ConfiguracionSistema configuracion = new ConfiguracionSistema(4);

        assertEquals(4, configuracion.getSemanasDisponibles());
    }

    @Test
    void constructor_rechazaSemanasNulas() {
        assertThrows(IllegalArgumentException.class, () -> new ConfiguracionSistema(null));
    }

    @Test
    void constructor_rechazaSemanasMenoresOIgualesACero() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new ConfiguracionSistema(0)),
                () -> assertThrows(IllegalArgumentException.class, () -> new ConfiguracionSistema(-1))
        );
    }
}
