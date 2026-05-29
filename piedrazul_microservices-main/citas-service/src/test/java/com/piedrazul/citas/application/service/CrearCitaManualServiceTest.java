package com.piedrazul.citas.application.service;

import com.piedrazul.citas.application.dto.request.CrearCitaRequest;
import com.piedrazul.citas.application.dto.response.CitaResponse;
import com.piedrazul.citas.application.mapper.CitaApplicationMapper;
import com.piedrazul.citas.application.port.outgoing.CitaEventPublisherPort;
import com.piedrazul.citas.application.port.outgoing.CitaRepositoryPort;
import com.piedrazul.citas.application.port.outgoing.DisponibilidadSnapshotRepositoryPort;
import com.piedrazul.citas.application.port.outgoing.MedicoSnapshotRepositoryPort;
import com.piedrazul.citas.application.port.outgoing.PacienteSnapshotRepositoryPort;
import com.piedrazul.citas.domain.exception.DisponibilidadNoDisponibleException;
import com.piedrazul.citas.domain.exception.PacienteNoExisteException;
import com.piedrazul.citas.domain.model.Cita;
import com.piedrazul.citas.domain.model.DisponibilidadSnapshot;
import com.piedrazul.citas.domain.model.EstadoCita;
import com.piedrazul.citas.domain.model.EstadoMedico;
import com.piedrazul.citas.domain.model.MedicoSnapshot;
import com.piedrazul.citas.domain.model.PacienteSnapshot;
import com.piedrazul.citas.domain.model.TimeRange;
import com.piedrazul.citas.domain.valueobjects.MedicoId;
import com.piedrazul.citas.domain.valueobjects.PacienteId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CrearCitaManualServiceTest {

    @Mock
    private CitaRepositoryPort citaRepository;

    @Mock
    private PacienteSnapshotRepositoryPort pacienteRepository;

    @Mock
    private MedicoSnapshotRepositoryPort medicoRepository;

    @Mock
    private DisponibilidadSnapshotRepositoryPort disponibilidadRepository;

    @Mock
    private CitaEventPublisherPort eventPublisher;

    private CrearCitaManualService service;

    @BeforeEach
    void setUp() {
        service = new CrearCitaManualService(
                citaRepository,
                pacienteRepository,
                medicoRepository,
                disponibilidadRepository,
                eventPublisher,
                new CitaApplicationMapper()
        );
    }

    @Test
    void crearCitaManual_conDatosValidos_guardaCitaPublicaEventoYRetornaRespuesta() {
        LocalDateTime fechaHora = LocalDateTime.now().plusDays(2).withHour(9).withMinute(0).withSecond(0).withNano(0);
        CrearCitaRequest request = request(fechaHora);
        PacienteSnapshot paciente = pacienteActivo();
        MedicoSnapshot medico = medicoActivo();
        DisponibilidadSnapshot disponibilidad = disponibilidadPara(MedicoId.of(1L), fechaHora);

        when(pacienteRepository.findById(PacienteId.of(1L))).thenReturn(Optional.of(paciente));
        when(medicoRepository.findById(MedicoId.of(1L))).thenReturn(Optional.of(medico));
        when(disponibilidadRepository.findByMedicoId(MedicoId.of(1L))).thenReturn(Optional.of(disponibilidad));
        when(citaRepository.existsByMedicoIdAndFechaHora(MedicoId.of(1L), fechaHora)).thenReturn(false);
        when(citaRepository.save(any(Cita.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CitaResponse response = service.crearCitaManual(request);

        assertNotNull(response.getId());
        assertEquals(1L, response.getPacienteId());
        assertEquals("Paciente Prueba", response.getPacienteNombre());
        assertEquals(1L, response.getMedicoId());
        assertEquals("Medico Prueba", response.getMedicoNombre());
        assertEquals(fechaHora, response.getFechaHora());
        assertEquals(EstadoCita.PROGRAMADA.getDescripcion(), response.getEstado());

        verify(citaRepository).save(any(Cita.class));
        verify(eventPublisher).publicarCitaAgendada(any(Cita.class));
    }

    @Test
    void crearCitaManual_cuandoPacienteNoExiste_lanzaExcepcionYNoGuarda() {
        LocalDateTime fechaHora = LocalDateTime.now().plusDays(2).withHour(9).withMinute(0).withSecond(0).withNano(0);
        CrearCitaRequest request = request(fechaHora);

        when(pacienteRepository.findById(PacienteId.of(1L))).thenReturn(Optional.empty());

        assertThrows(PacienteNoExisteException.class, () -> service.crearCitaManual(request));

        verify(citaRepository, never()).save(any(Cita.class));
        verify(eventPublisher, never()).publicarCitaAgendada(any(Cita.class));
    }

    @Test
    void crearCitaManual_cuandoHorarioYaEstaOcupado_lanzaExcepcionYNoGuarda() {
        LocalDateTime fechaHora = LocalDateTime.now().plusDays(2).withHour(9).withMinute(0).withSecond(0).withNano(0);
        CrearCitaRequest request = request(fechaHora);
        DisponibilidadSnapshot disponibilidad = disponibilidadPara(MedicoId.of(1L), fechaHora);

        when(pacienteRepository.findById(PacienteId.of(1L))).thenReturn(Optional.of(pacienteActivo()));
        when(medicoRepository.findById(MedicoId.of(1L))).thenReturn(Optional.of(medicoActivo()));
        when(disponibilidadRepository.findByMedicoId(MedicoId.of(1L))).thenReturn(Optional.of(disponibilidad));
        when(citaRepository.existsByMedicoIdAndFechaHora(MedicoId.of(1L), fechaHora)).thenReturn(true);

        assertThrows(DisponibilidadNoDisponibleException.class, () -> service.crearCitaManual(request));

        verify(citaRepository, never()).save(any(Cita.class));
        verify(eventPublisher, never()).publicarCitaAgendada(any(Cita.class));
    }

    private CrearCitaRequest request(LocalDateTime fechaHora) {
        return CrearCitaRequest.builder()
                .pacienteId(1L)
                .medicoId(1L)
                .usuarioCreadorId(1L)
                .fechaHora(fechaHora)
                .build();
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
                new TimeRange(fechaHora.toLocalTime(), fechaHora.toLocalTime().plusHours(1))
        );
        return disponibilidad;
    }
}
