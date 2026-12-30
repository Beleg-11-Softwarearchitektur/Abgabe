package de.campusbike.application.service;

import de.campusbike.application.port.in.ReservierungUseCase;
import de.campusbike.application.port.out.KundePort;
import de.campusbike.application.port.out.RadPort;
import de.campusbike.application.port.out.ReservierungPort;
import de.campusbike.application.port.out.UnitOfWorkPort;
import de.campusbike.domain.RadZustand;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.NoSuchElementException;

public class ReservierungService implements ReservierungUseCase {
    private static final Duration RESERVIERUNGSDAUER = Duration.ofMinutes(15);

    private final ReservierungPort reservierungPort;
    private final RadPort radPort;
    private final KundePort kundePort;
    private final UnitOfWorkPort unitOfWork;
    private final Clock clock;

    public ReservierungService(ReservierungPort reservierungPort, RadPort radPort, KundePort kundePort,
                               UnitOfWorkPort unitOfWork, Clock clock) {
        this.reservierungPort = reservierungPort;
        this.radPort = radPort;
        this.kundePort = kundePort;
        this.unitOfWork = unitOfWork;
        this.clock = clock;
    }

    @Override
    public ReservierungView reservieren(ReservierungCommand command) {
        pruefeCommand(command);
        return unitOfWork.ausfuehren(() -> {
            long kundenId = command.kundenId();
            long radId = command.radId();
            kundePort.finden(kundenId)
                    .orElseThrow(() -> new NoSuchElementException("Kunde " + kundenId + " wurde nicht gefunden."));
            RadPort.RadData rad = radPort.findenZumSperren(radId)
                    .orElseThrow(() -> new NoSuchElementException("Rad " + radId + " wurde nicht gefunden."));
            Instant jetzt = clock.instant();

            ReservierungPort.ReservierungData vorhandene = reservierungPort.fuerRadFinden(radId).orElse(null);
            if (vorhandene != null && vorhandene.laeuftAbAm().isAfter(jetzt)) {
                throw new IllegalStateException("Das Rad ist bereits reserviert.");
            }
            if (vorhandene != null) {
                reservierungPort.loeschen(radId);
                rad = verfuegbarSetzenFallsNoetig(rad);
            }
            if (!RadZustand.verfuegbar.name().equals(rad.zustand())) {
                throw new IllegalStateException("Nur verfuegbare Raeder koennen reserviert werden.");
            }
            if (rad.stationId() == null) {
                throw new IllegalStateException("Das Rad steht an keiner Station.");
            }

            Instant laeuftAbAm = jetzt.plus(RESERVIERUNGSDAUER);
            ReservierungPort.ReservierungData gespeichert = reservierungPort.speichern(
                    new ReservierungPort.ReservierungData(null, kundenId, radId, laeuftAbAm));
            radPort.speichern(new RadPort.RadData(
                    rad.id(), rad.nummer(), RadZustand.reserviert.name(), rad.stationId()));
            return view(gespeichert);
        });
    }

    @Override
    @Scheduled(fixedDelay = 30_000)
    public void reservierungenAblaufenLassen() {
        unitOfWork.ausfuehren(() -> {
            Instant jetzt = clock.instant();
            for (ReservierungPort.ReservierungData abgelaufen : reservierungPort.abgelaufeneFinden(jetzt)) {
                RadPort.RadData rad = radPort.findenZumSperren(abgelaufen.radId()).orElse(null);
                if (rad == null) {
                    throw new IllegalStateException("Das Rad " + abgelaufen.radId()
                            + " einer Reservierung wurde nicht gefunden.");
                }
                ReservierungPort.ReservierungData aktuell =
                        reservierungPort.fuerRadFinden(abgelaufen.radId()).orElse(null);
                if (aktuell != null && aktuell.id().equals(abgelaufen.id())
                        && !aktuell.laeuftAbAm().isAfter(jetzt)) {
                    reservierungPort.loeschen(abgelaufen.radId());
                    verfuegbarSetzenFallsNoetig(rad);
                }
            }
            return null;
        });
    }

    private RadPort.RadData verfuegbarSetzenFallsNoetig(RadPort.RadData rad) {
        if (RadZustand.reserviert.name().equals(rad.zustand())) {
            RadPort.RadData verfuegbar = new RadPort.RadData(
                    rad.id(), rad.nummer(), RadZustand.verfuegbar.name(), rad.stationId());
            radPort.speichern(verfuegbar);
            return verfuegbar;
        }
        return rad;
    }

    private static void pruefeCommand(ReservierungCommand command) {
        if (command == null || command.kundenId() == null || command.kundenId() <= 0
                || command.radId() == null || command.radId() <= 0) {
            throw new IllegalArgumentException("Kunden-ID und Rad-ID muessen positive Werte sein.");
        }
    }

    private static ReservierungView view(ReservierungPort.ReservierungData data) {
        return new ReservierungView(data.id(), data.kundenId(), data.radId(), data.laeuftAbAm());
    }
}
