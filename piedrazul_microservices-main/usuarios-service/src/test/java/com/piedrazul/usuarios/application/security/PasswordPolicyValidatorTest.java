package com.piedrazul.usuarios.application.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordPolicyValidatorTest {

    private final PasswordPolicyValidator validator = new PasswordPolicyValidator();

    @Test
    void validar_aceptaPasswordConLongitudMayusculaNumeroYEspecial() {
        assertDoesNotThrow(() -> validator.validar("Clave1!"));
    }

    @Test
    void validar_rechazaPasswordNuloOCorto() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> validator.validar(null)),
                () -> assertThrows(IllegalArgumentException.class, () -> validator.validar("A1!"))
        );
    }

    @Test
    void validar_rechazaPasswordSinMayusculaNumeroOCaracterEspecial() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> validator.validar("clave1!")),
                () -> assertThrows(IllegalArgumentException.class, () -> validator.validar("Clave!!")),
                () -> assertThrows(IllegalArgumentException.class, () -> validator.validar("Clave12"))
        );
    }
}
