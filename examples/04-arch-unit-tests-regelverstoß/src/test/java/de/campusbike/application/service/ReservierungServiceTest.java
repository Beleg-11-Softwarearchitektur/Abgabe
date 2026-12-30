package de.campusbike.application.service;

import de.campusbike.application.port.in.ReservierungUseCase.ReservierungCommand;
import de.campusbike.application.port.out.KundePort;
import de.campusbike.application.port.out.RadPort;
import de.campusbike.application.port.out.ReservierungPort;
import de.campusbike.application.port.out.UnitOfWorkPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ReservierungServiceTest {
    private static final Instant JETZT = Instant.parse("2026-12-30T11:00:00Z");

    private final ReservierungPort reservierungPort = mock(ReservierungPort.class);
    private final RadPort radPort = mock(RadPort.class);
    private final KundePort kundePort = mock(KundePort.class);
    private final UnitOfWorkPort unitOfWork = new UnitOfWorkPort() {
        @Override
        public <T> T ausfuehren(java.util.function.Supplier<T> operation) {
            return operation.get();
        }
    };
    private ReservierungService service;

    @BeforeEach
    void setUp() {
        service = new ReservierungService(reservierungPort, radPort, kundePort, unitOfWork,
                Clock.fixed(JETZT, ZoneOffset.UTC));
    }

    @Test
    void reserviertRadUndSpeichertAblaufzeitInDerselbenOperation() {
        RadPort.RadData rad = new RadPort.RadData(4L, "CB-4", "verfuegbar", 2L);
        when(kundePort.finden(9L)).thenReturn(Optional.of(new KundePort.KundeData(9L, "Ada", 0)));
        when(radPort.findenZumSperren(4L)).thenReturn(Optional.of(rad));
        when(reservierungPort.fuerRadFinden(4L)).thenReturn(Optional.empty());
        when(reservierungPort.speichern(any())).thenAnswer(invocation -> {
            ReservierungPort.ReservierungData data = invocation.getArgument(0);
            return new ReservierungPort.ReservierungData(12L, data.kundenId(), data.radId(), data.laeuftAbAm());
        });

        var result = service.reservieren(new ReservierungCommand(9L, 4L));

        assertEquals(12L, result.id());
        assertEquals(JETZT.plusSeconds(15 * 60), result.laeuftAbAm());
        verify(radPort).speichern(new RadPort.RadData(4L, "CB-4", "reserviert", 2L));
    }

    @Test
    void blockiertEineZweiteReservierungVorAblauf() {
        when(kundePort.finden(10L)).thenReturn(Optional.of(new KundePort.KundeData(10L, "Grace", 0)));
        when(radPort.findenZumSperren(4L))
                .thenReturn(Optional.of(new RadPort.RadData(4L, "CB-4", "reserviert", 2L)));
        when(reservierungPort.fuerRadFinden(4L)).thenReturn(Optional.of(
                new ReservierungPort.ReservierungData(12L, 9L, 4L, JETZT.plusSeconds(60))));

        assertThrows(IllegalStateException.class,
                () -> service.reservieren(new ReservierungCommand(10L, 4L)));

        verify(reservierungPort, never()).speichern(any());
    }

    @Test
    void fehlendeKundenIdWirdAlsValidierungsfehlerAbgewiesen() {
        assertThrows(IllegalArgumentException.class,
                () -> service.reservieren(new ReservierungCommand(null, 4L)));

        verifyNoInteractions(kundePort, radPort, reservierungPort);
    }

    @Test
    void ablaufEntferntReservierungUndMachtRadVerfuegbar() {
        var expired = new ReservierungPort.ReservierungData(12L, 9L, 4L, JETZT);
        when(reservierungPort.abgelaufeneFinden(JETZT)).thenReturn(List.of(expired));
        when(radPort.findenZumSperren(4L))
                .thenReturn(Optional.of(new RadPort.RadData(4L, "CB-4", "reserviert", 2L)));
        when(reservierungPort.fuerRadFinden(4L)).thenReturn(Optional.of(expired));

        service.reservierungenAblaufenLassen();

        verify(reservierungPort).loeschen(4L);
        verify(radPort).speichern(new RadPort.RadData(4L, "CB-4", "verfuegbar", 2L));
    }
}
