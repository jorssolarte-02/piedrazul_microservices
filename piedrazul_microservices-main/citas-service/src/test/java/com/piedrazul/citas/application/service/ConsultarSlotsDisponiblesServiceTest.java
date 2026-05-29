package com.piedrazul.citas.application.service;

import com.piedrazul.citas.application.port.outgoing.CitaRepositoryPort;
import com.piedrazul.citas.application.port.outgoing.ConfiguracionRepositoryPort;
import com.piedrazul.citas.application.port.outgoing.DisponibilidadSnapshotRepositoryPort;
import com.piedrazul.citas.domain.model.ConfiguracionSistema;
import com.piedrazul.citas.domain.model.DisponibilidadSnapshot;
import com.piedrazul.citas.domain.model.TimeRange;
import com.piedrazul.citas.domain.valueobjects.MedicoId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsultarSlotsDisponiblesServiceTest {

    @Mock
    private DisponibilidadSnapshotRepositoryPort disponibilidadRepo;

    @Mock
    private CitaRepositoryPort citaRepo;

    @Mock
    private ConfiguracionRepositoryPort configRepo;

    private ConsultarSlotsDisponiblesService service;

    @BeforeEach
    void setUp() {
        service = new ConsultarSlotsDisponiblesService(disponibilidadRepo, citaRepo, configRepo);
    }

    @Test
    void consultar_generaSlotsFuturosSegunDisponibilidadEIntervalo() {
        MedicoId medicoId = MedicoId.of(1L);
        LocalDate fecha = LocalDate.now().plusDays(1);
        DisponibilidadSnapshot snapshot = new DisponibilidadSnapshot(medicoId, 30);
        snapshot.agregarHorarioSemanal(fecha.getDayOfWeek(), new TimeRange(LocalTime.of(15, 0), LocalTime.of(16, 0)));

        when(disponibilidadRepo.findByMedicoId(medicoId)).thenReturn(Optional.of(snapshot));
        when(configRepo.obtener()).thenReturn(new ConfiguracionSistema(1));
        when(citaRepo.findFechasOcupadasPorMedico(eq(medicoId), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of());

        List<LocalDateTime> slots = service.consultar(medicoId);

        assertTrue(slots.contains(LocalDateTime.of(fecha, LocalTime.of(15, 0))));
        assertTrue(slots.contains(LocalDateTime.of(fecha, LocalTime.of(15, 30))));
    }

    @Test
    void consultar_excluyeSlotsOcupadosYBloqueados() {
        MedicoId medicoId = MedicoId.of(1L);
        LocalDate fecha = LocalDate.now().plusDays(1);
        LocalDateTime slotBloqueado = LocalDateTime.of(fecha, LocalTime.of(9, 0));
        LocalDateTime slotOcupado = LocalDateTime.of(fecha, LocalTime.of(9, 30));
        DisponibilidadSnapshot snapshot = new DisponibilidadSnapshot(medicoId, 30);
        snapshot.agregarHorarioSemanal(fecha.getDayOfWeek(), new TimeRange(LocalTime.of(9, 0), LocalTime.of(10, 0)));
        snapshot.agregarBloqueo(slotBloqueado);

        when(disponibilidadRepo.findByMedicoId(medicoId)).thenReturn(Optional.of(snapshot));
        when(configRepo.obtener()).thenReturn(new ConfiguracionSistema(1));
        when(citaRepo.findFechasOcupadasPorMedico(eq(medicoId), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(slotOcupado));

        List<LocalDateTime> slots = service.consultar(medicoId);

        assertFalse(slots.contains(slotBloqueado));
        assertFalse(slots.contains(slotOcupado));
    }

    @Test
    void consultar_cuandoNoExisteDisponibilidad_lanzaExcepcion() {
        MedicoId medicoId = MedicoId.of(1L);
        when(disponibilidadRepo.findByMedicoId(medicoId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.consultar(medicoId));
    }
}
