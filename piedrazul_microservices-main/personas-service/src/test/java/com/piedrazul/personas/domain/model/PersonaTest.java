package com.piedrazul.personas.domain.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PersonaTest {

    @Test
    void crear_conDatosValidos_normalizaCamposYCalculaNombreCompleto() {
        Persona persona = Persona.crear(
                " Carlos ",
                " Andres ",
                " Martinez ",
                " Gomez ",
                Genero.HOMBRE,
                LocalDate.of(1998, 1, 15),
                " 3000000000 ",
                " 123456789 ",
                " correo@test.com "
        );

        assertEquals("Carlos", persona.getPrimerNombre());
        assertEquals("Andres", persona.getSegundoNombre());
        assertEquals("Martinez", persona.getPrimerApellido());
        assertEquals("Gomez", persona.getSegundoApellido());
        assertEquals("Carlos Andres Martinez Gomez", persona.getNombreCompleto());
        assertEquals("3000000000", persona.getTelefono());
        assertEquals("123456789", persona.getDni());
        assertEquals("correo@test.com", persona.getCorreo());
    }

    @Test
    void crear_rechazaNombreApellidoGeneroTelefonoYDniInvalidos() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> Persona.crear(null, null, "Perez", null, Genero.HOMBRE, null, "300", "123", null)),
                () -> assertThrows(IllegalArgumentException.class, () -> Persona.crear("Ana", null, " ", null, Genero.MUJER, null, "300", "123", null)),
                () -> assertThrows(IllegalArgumentException.class, () -> Persona.crear("Ana", null, "Perez", null, null, null, "300", "123", null)),
                () -> assertThrows(IllegalArgumentException.class, () -> Persona.crear("Ana", null, "Perez", null, Genero.MUJER, null, " ", "123", null)),
                () -> assertThrows(IllegalArgumentException.class, () -> Persona.crear("Ana", null, "Perez", null, Genero.MUJER, null, "300", " ", null))
        );
    }

    @Test
    void crear_rechazaFechaNacimientoFutura() {
        assertThrows(IllegalArgumentException.class, () -> Persona.crear(
                "Ana",
                null,
                "Perez",
                null,
                Genero.MUJER,
                LocalDate.now().plusDays(1),
                "3000000000",
                "123456789",
                null
        ));
    }

    @Test
    void actualizarDatosBasicos_actualizaSinModificarDni() {
        Persona persona = Persona.crear("Ana", null, "Perez", null, Genero.MUJER, null, "300", "123", null);

        persona.actualizarDatosBasicos(
                "Laura",
                "Maria",
                "Lopez",
                null,
                Genero.OTRO,
                LocalDate.of(2000, 5, 20),
                "301",
                "laura@test.com"
        );

        assertEquals("Laura Maria Lopez", persona.getNombreCompleto());
        assertEquals("123", persona.getDni());
        assertEquals("301", persona.getTelefono());
        assertEquals("laura@test.com", persona.getCorreo());
    }
}
