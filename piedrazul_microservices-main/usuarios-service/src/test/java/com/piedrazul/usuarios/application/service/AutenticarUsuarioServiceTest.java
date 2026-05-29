package com.piedrazul.usuarios.application.service;

import com.piedrazul.usuarios.application.exception.CredencialesInvalidasException;
import com.piedrazul.usuarios.application.security.PasswordHasher;
import com.piedrazul.usuarios.domain.model.EstadoUsuario;
import com.piedrazul.usuarios.domain.model.Usuario;
import com.piedrazul.usuarios.domain.repository.IUsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AutenticarUsuarioServiceTest {

    @Mock
    private IUsuarioRepository usuarioRepository;

    @Mock
    private PasswordHasher passwordHasher;

    private AutenticarUsuarioService service;

    @BeforeEach
    void setUp() {
        service = new AutenticarUsuarioService(usuarioRepository, passwordHasher);
    }

    @Test
    void autenticar_conCredencialesValidas_reseteaIntentosYGuardaUsuario() {
        Usuario usuario = Usuario.builder()
                .username("paciente")
                .passwordHash("hash")
                .estado(EstadoUsuario.ACTIVO)
                .intentosFallidos(2)
                .build();
        when(usuarioRepository.buscarPorUsername("paciente")).thenReturn(Optional.of(usuario));
        when(passwordHasher.matches("Clave1!", "hash")).thenReturn(true);
        when(usuarioRepository.guardar(usuario)).thenReturn(usuario);

        Usuario autenticado = service.autenticar(" paciente ", "Clave1!");

        assertEquals(0, autenticado.getIntentosFallidos());
        verify(usuarioRepository).guardar(usuario);
    }

    @Test
    void autenticar_conPasswordIncorrecto_incrementaIntentosYGuardaAntesDeLanzarExcepcion() {
        Usuario usuario = Usuario.builder()
                .username("paciente")
                .passwordHash("hash")
                .estado(EstadoUsuario.ACTIVO)
                .intentosFallidos(0)
                .build();
        when(usuarioRepository.buscarPorUsername("paciente")).thenReturn(Optional.of(usuario));
        when(passwordHasher.matches("mala", "hash")).thenReturn(false);

        assertThrows(CredencialesInvalidasException.class, () -> service.autenticar("paciente", "mala"));

        assertEquals(1, usuario.getIntentosFallidos());
        verify(usuarioRepository).guardar(usuario);
    }

    @Test
    void autenticar_conUsuarioInactivo_lanzaExcepcion() {
        Usuario usuario = Usuario.builder()
                .username("paciente")
                .passwordHash("hash")
                .estado(EstadoUsuario.INACTIVO)
                .build();
        when(usuarioRepository.buscarPorUsername("paciente")).thenReturn(Optional.of(usuario));

        assertThrows(IllegalStateException.class, () -> service.autenticar("paciente", "Clave1!"));

        verify(usuarioRepository, never()).guardar(any(Usuario.class));
    }
}
