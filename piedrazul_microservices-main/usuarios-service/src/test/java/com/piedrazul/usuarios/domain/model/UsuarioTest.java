package com.piedrazul.usuarios.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioTest {

    @Test
    void incrementarIntentosFallidos_desactivaUsuarioAlTercerIntento() {
        Usuario usuario = Usuario.builder()
                .username("paciente")
                .passwordHash("hash")
                .estado(EstadoUsuario.ACTIVO)
                .intentosFallidos(0)
                .build();

        usuario.incrementarIntentosFallidos();
        usuario.incrementarIntentosFallidos();
        usuario.incrementarIntentosFallidos();

        assertEquals(3, usuario.getIntentosFallidos());
        assertEquals(EstadoUsuario.INACTIVO, usuario.getEstado());
        assertFalse(usuario.estaActivo());
    }

    @Test
    void resetearIntentosFallidos_dejaContadorEnCero() {
        Usuario usuario = Usuario.builder()
                .username("paciente")
                .passwordHash("hash")
                .estado(EstadoUsuario.ACTIVO)
                .intentosFallidos(2)
                .build();

        usuario.resetearIntentosFallidos();

        assertEquals(0, usuario.getIntentosFallidos());
    }

    @Test
    void asignarRol_agregaRolYPermiteConsultarloIgnorandoMayusculas() {
        Usuario usuario = Usuario.builder()
                .username("admin")
                .passwordHash("hash")
                .estado(EstadoUsuario.ACTIVO)
                .build();

        usuario.asignarRol(Rol.builder().id(1).nombre("ADMIN").build());

        assertTrue(usuario.tieneRol("admin"));
    }

    @Test
    void asignarRol_rechazaRolNulo() {
        Usuario usuario = Usuario.builder()
                .username("admin")
                .passwordHash("hash")
                .estado(EstadoUsuario.ACTIVO)
                .build();

        assertThrows(IllegalArgumentException.class, () -> usuario.asignarRol(null));
    }

    @Test
    void cambiarPasswordHash_rechazaValorVacio() {
        Usuario usuario = Usuario.builder()
                .username("admin")
                .passwordHash("hash")
                .estado(EstadoUsuario.ACTIVO)
                .build();

        assertThrows(IllegalArgumentException.class, () -> usuario.cambiarPasswordHash(" "));
    }
}
