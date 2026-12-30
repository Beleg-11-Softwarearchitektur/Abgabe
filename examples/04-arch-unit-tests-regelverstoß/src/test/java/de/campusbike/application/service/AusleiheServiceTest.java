package de.campusbike.application.service;

import de.campusbike.application.port.in.AusleiheUseCase.StartAusleiheCommand;
import de.campusbike.application.port.out.AusleihePort;
import de.campusbike.application.port.out.KundePort;
import de.campusbike.application.port.out.RadPort;
import de.campusbike.application.port.out.ReservierungPort;
import de.campusbike.application.port.out.StationPort;
import de.campusbike.application.port.out.UnitOfWorkPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AusleiheServiceTest {
    private static final Instant JETZT = Instant.parse("2026-12-30T11:00:00Z");

    private final AusleihePort ausleihePort = mock(AusleihePort.class);
    private final RadPort radPort = mock(RadPort.class);
    private final KundePort kundePort = mock(KundePort.class);
    private final ReservierungPort reservierungPort = mock(ReservierungPort.class);
    private final StationPort stationPort = mock(StationPort.class);
    private final UnitOfWorkPort unitOfWork = new UnitOfWorkPort() {
        @Override
        public <T> T ausfuehren(java.util.function.Supplier<T> operation) {
            return operation.get();
        }
    };
    private AusleiheService service;

    @BeforeEach
    void setUp() {
        service = new AusleiheService(ausleihePort, radPort, kundePort, reservierungPort, stationPort,
                unitOfWork, Clock.fixed(JETZT, ZoneOffset.UTC));
    }

    @Test
    void andererKundeKannReserviertesRadNichtAusleihen() {
        when(kundePort.finden(10L)).thenReturn(Optional.of(new KundePort.KundeData(10L, "Grace", 0)));
        when(radPort.findenZumSperren(4L))
                .thenReturn(Optional.of(new RadPort.RadData(4L, "CB-4", "reserviert", 2L)));
        when(reservierungPort.fuerRadFinden(4L)).thenReturn(Optional.of(
                new ReservierungPort.ReservierungData(12L, 9L, 4L, JETZT.plusSeconds(60))));

        assertThrows(IllegalStateException.class, () -> service.ausleihen(new StartAusleiheCommand(10L, 4L)));

        verify(ausleihePort, never()).speichern(any());
        verify(radPort, never()).speichern(any());
    }

    @Test
    void reservierenderKundeKannRadAusleihenUndReservierungEinloesen() {
        when(kundePort.finden(9L)).thenReturn(Optional.of(new KundePort.KundeData(9L, "Ada", 0)));
        when(radPort.findenZumSperren(4L))
                .thenReturn(Optional.of(new RadPort.RadData(4L, "CB-4", "reserviert", 2L)));
        when(reservierungPort.fuerRadFinden(4L)).thenReturn(Optional.of(
                new ReservierungPort.ReservierungData(12L, 9L, 4L, JETZT.plusSeconds(60))));
        when(ausleihePort.speichern(any())).thenAnswer(invocation -> {
            AusleihePort.AusleiheData data = invocation.getArgument(0);
            return new AusleihePort.AusleiheData(20L, data.kundenId(), data.radId(),
                    data.beginn(), data.ende(), data.aktiv());
        });

        service.ausleihen(new StartAusleiheCommand(9L, 4L));

        verify(reservierungPort).loeschen(4L);
        verify(radPort).speichern(new RadPort.RadData(4L, "CB-4", "ausgeliehen", null));
    }
}
