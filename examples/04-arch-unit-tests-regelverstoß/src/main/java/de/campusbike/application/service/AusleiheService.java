package de.campusbike.application.service;

import de.campusbike.application.port.in.AusleiheUseCase;
import de.campusbike.application.port.out.AusleihePort;
import de.campusbike.application.port.out.KundePort;
import de.campusbike.application.port.out.RadPort;
import de.campusbike.application.port.out.ReservierungPort;
import de.campusbike.application.port.out.StationPort;
import de.campusbike.application.port.out.UnitOfWorkPort;
import de.campusbike.domain.Ausleihe;
import de.campusbike.domain.Kunde;
import de.campusbike.domain.Rad;
import de.campusbike.domain.RadZustand;
import de.campusbike.domain.Station;
import de.campusbike.domain.domainservice.AusleihRegeln;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalTime;
import java.util.List;
import java.util.NoSuchElementException;

public class AusleiheService implements AusleiheUseCase {
    private final AusleihePort ausleihePort;
    private final RadPort radPort;
    private final KundePort kundePort;
    private final ReservierungPort reservierungPort;
    private final StationPort stationPort;
    private final UnitOfWorkPort unitOfWork;
    private final Clock clock;
    private final AusleihRegeln ausleihRegeln;

    public AusleiheService(AusleihePort ausleihePort, RadPort radPort, KundePort kundePort,
                           ReservierungPort reservierungPort, StationPort stationPort,
                           UnitOfWorkPort unitOfWork, Clock clock) {
        this.ausleihePort = ausleihePort;
        this.radPort = radPort;
        this.kundePort = kundePort;
        this.reservierungPort = reservierungPort;
        this.stationPort = stationPort;
        this.unitOfWork = unitOfWork;
        this.clock = clock;
        this.ausleihRegeln = new AusleihRegeln();
    }

    @Override
    public AusleiheView ausleihen(StartAusleiheCommand command) {
        pruefeAusleiheCommand(command);
        return unitOfWork.ausfuehren(() -> {
            KundePort.KundeData kundeData = kundePort.finden(command.kundenId())
                    .orElseThrow(() -> new NoSuchElementException(
                            "Kunde " + command.kundenId() + " wurde nicht gefunden."));
            Kunde kunde = new Kunde(kundeData.name(), kundeData.guthabenCent());
            RadPort.RadData radData = radPort.findenZumSperren(command.radId())
                    .orElseThrow(() -> new NoSuchElementException("Rad " + command.radId() + " wurde nicht gefunden."));
            Instant jetzt = clock.instant();
            ReservierungPort.ReservierungData reservierung =
                    reservierungPort.fuerRadFinden(command.radId()).orElse(null);
            if (reservierung != null && !reservierung.laeuftAbAm().isAfter(jetzt)) {
                reservierungPort.loeschen(command.radId());
                if (RadZustand.reserviert.name().equals(radData.zustand())) {
                    radData = new RadPort.RadData(radData.id(), radData.nummer(),
                            RadZustand.verfuegbar.name(), radData.stationId());
                    radPort.speichern(radData);
                }
                reservierung = null;
            }
            if (reservierung != null && reservierung.kundenId() != command.kundenId()) {
                throw new IllegalStateException("Das Rad ist fuer einen anderen Kunden reserviert.");
            }
            Rad rad = new Rad(radData.nummer(), RadZustand.valueOf(radData.zustand()));
            if (rad.zustand() == RadZustand.reserviert && reservierung == null) {
                throw new IllegalStateException("Das Rad ist bereits reserviert.");
            }
            if (radData.stationId() == null) {
                throw new IllegalStateException("Das Rad steht an keiner Station.");
            }
            if (ausleihePort.aktiveAusleiheFuerRadFinden(command.radId()).isPresent()) {
                throw new IllegalStateException("Das Rad ist bereits ausgeliehen.");
            }
            int beginMinute = minutenSeitTagesbeginn();
            AusleihRegeln.StartResult start = ausleihRegeln.beginnen(
                    kundeData.id(), radData.id(), rad, beginMinute);
            Ausleihe ausleihe = start.ausleihe();
            Rad ausgeliehenesRad = start.rad();
            AusleihePort.AusleiheData gespeichert = ausleihePort.speichern(
                    new AusleihePort.AusleiheData(null, kundeData.id(), radData.id(),
                            ausleihe.beginn(), null, true));
            if (reservierung != null) {
                reservierungPort.loeschen(command.radId());
            }
            radPort.speichern(new RadPort.RadData(
                    radData.id(), ausgeliehenesRad.nummer(), ausgeliehenesRad.zustand().name(), null));
            return view(gespeichert);
        });
    }

    @Override
    public AusleiheView zurueckgeben(long id, ReturnAusleiheCommand command) {
        if (command == null || command.stationId() == null || command.stationId() <= 0) {
            throw new IllegalArgumentException("Die Stations-ID muss ein positiver Wert sein.");
        }
        return unitOfWork.ausfuehren(() -> {
            AusleihePort.AusleiheData data = ausleihePort.findenZumSperren(id)
                    .orElseThrow(() -> new NoSuchElementException("Ausleihe " + id + " wurde nicht gefunden."));
            Ausleihe ausleihe = new Ausleihe(data.kundenId(), data.radId(), data.beginn(), data.ende(), data.aktiv());
            RadPort.RadData radData = radPort.findenZumSperren(data.radId())
                    .orElseThrow(() -> new NoSuchElementException("Rad " + data.radId() + " wurde nicht gefunden."));
            StationPort.StationData stationData = stationPort.findenZumSperren(command.stationId())
                    .orElseThrow(() -> new NoSuchElementException(
                            "Station " + command.stationId() + " wurde nicht gefunden."));
            Station station = new Station(stationData.name(), stationData.kapazitaet());
            int belegt = radPort.anStationZaehlen(stationData.id());
            if (station.freiePlaetze(belegt) == 0) {
                throw new IllegalStateException("Die Rueckgabestation hat keine freien Plaetze.");
            }
            Ausleihe beendeteAusleihe = ausleihe.beenden(minutenSeitTagesbeginn(), station);
            Rad zurueckgegebenesRad = new Rad(radData.nummer(), RadZustand.valueOf(radData.zustand())).zurueckgeben();
            AusleihePort.AusleiheData gespeichert = ausleihePort.speichern(new AusleihePort.AusleiheData(
                    data.id(), beendeteAusleihe.kundenId(), beendeteAusleihe.radId(),
                    beendeteAusleihe.beginn(), beendeteAusleihe.ende(), beendeteAusleihe.aktiv()));
            radPort.speichern(new RadPort.RadData(
                    radData.id(), zurueckgegebenesRad.nummer(), zurueckgegebenesRad.zustand().name(),
                    stationData.id()));
            return view(gespeichert);
        });
    }

    @Override
    public AusleiheView ausleiheAnzeigen(long id) {
        return view(ausleihePort.finden(id)
                .orElseThrow(() -> new NoSuchElementException("Ausleihe " + id + " wurde nicht gefunden.")));
    }

    @Override
    public List<AusleiheView> alleAusleihen() {
        return ausleihePort.alleFinden().stream().map(AusleiheService::view).toList();
    }

    private int minutenSeitTagesbeginn() {
        return LocalTime.now(clock).toSecondOfDay() / 60;
    }

    private static void pruefeAusleiheCommand(StartAusleiheCommand command) {
        if (command == null || command.kundenId() == null || command.kundenId() <= 0
                || command.radId() == null || command.radId() <= 0) {
            throw new IllegalArgumentException("Kunden-ID und Rad-ID muessen positive Werte sein.");
        }
    }

    private static AusleiheView view(AusleihePort.AusleiheData data) {
        return new AusleiheView(data.id(), data.kundenId(), data.radId(),
                data.beginn(), data.ende(), data.aktiv());
    }
}
