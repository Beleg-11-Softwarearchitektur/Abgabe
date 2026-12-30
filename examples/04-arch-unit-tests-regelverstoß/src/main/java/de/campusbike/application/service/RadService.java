package de.campusbike.application.service;

import de.campusbike.application.port.in.RadUseCase;
import de.campusbike.application.port.out.AusleihePort;
import de.campusbike.application.port.out.RadPort;
import de.campusbike.application.port.out.ReservierungPort;
import de.campusbike.application.port.out.StationPort;
import de.campusbike.application.port.out.UnitOfWorkPort;
import de.campusbike.domain.Rad;
import de.campusbike.domain.RadZustand;
import de.campusbike.domain.Station;

import java.util.List;
import java.util.NoSuchElementException;

public class RadService implements RadUseCase {
    private final RadPort radPort;
    private final StationPort stationPort;
    private final AusleihePort ausleihePort;
    private final ReservierungPort reservierungPort;
    private final UnitOfWorkPort unitOfWork;

    public RadService(RadPort radPort, StationPort stationPort, AusleihePort ausleihePort,
                      ReservierungPort reservierungPort, UnitOfWorkPort unitOfWork) {
        this.radPort = radPort;
        this.stationPort = stationPort;
        this.ausleihePort = ausleihePort;
        this.reservierungPort = reservierungPort;
        this.unitOfWork = unitOfWork;
    }

    @Override
    public List<RadView> alleRaeder(Long stationId, String zustand) {
        String filterZustand = zustand == null ? null : parseZustand(zustand).name();
        return radPort.alleFinden(stationId, filterZustand).stream().map(RadService::view).toList();
    }

    @Override
    public RadView radAnzeigen(long id) {
        return view(finden(id));
    }

    @Override
    public RadView radAnlegen(CreateRadCommand command) {
        return unitOfWork.ausfuehren(() -> {
            Long stationId = command.stationId();
            if (stationId != null) {
                StationPort.StationData station = findenUndSperren(stationId);
                pruefeFreienPlatz(station);
            }
            Rad rad = new Rad(command.nummer(), RadZustand.verfuegbar);
            return view(radPort.speichern(
                    new RadPort.RadData(null, rad.nummer(), rad.zustand().name(), stationId)));
        });
    }

    @Override
    public RadView zustandAendern(long id, ChangeRadZustandCommand command) {
        RadZustand neuerZustand = parseZustand(command.zustand());
        if (neuerZustand != RadZustand.verfuegbar
                && neuerZustand != RadZustand.defekt
                && neuerZustand != RadZustand.wartung) {
            throw new IllegalArgumentException("Der Zustand kann nur auf verfuegbar, defekt oder wartung gesetzt werden.");
        }
        return unitOfWork.ausfuehren(() -> {
            RadPort.RadData data = radPort.findenZumSperren(id)
                    .orElseThrow(() -> new NoSuchElementException("Rad " + id + " wurde nicht gefunden."));
            if (ausleihePort.aktiveAusleiheFuerRadFinden(id).isPresent()) {
                throw new IllegalStateException("Der Zustand eines ausgeliehenen Rads kann nicht geaendert werden.");
            }
            if (reservierungPort.fuerRadFinden(id).isPresent()) {
                throw new IllegalStateException("Der Zustand eines reservierten Rads kann nicht geaendert werden.");
            }
            Rad rad = new Rad(data.nummer(), RadZustand.valueOf(data.zustand()));
            if (neuerZustand == RadZustand.verfuegbar && data.stationId() == null) {
                throw new IllegalStateException("Ein verfuegbares Rad muss an einer Station stehen.");
            }
            Rad geaendertesRad = rad.zustandSetzen(neuerZustand);
            return view(radPort.speichern(new RadPort.RadData(
                    data.id(), geaendertesRad.nummer(), geaendertesRad.zustand().name(), data.stationId())));
        });
    }

    private static RadZustand parseZustand(String zustand) {
        if (zustand == null || zustand.isBlank()) {
            throw new IllegalArgumentException("Der Radzustand muss angegeben werden.");
        }
        return RadZustand.valueOf(zustand);
    }

    private StationPort.StationData findenUndSperren(long id) {
        return stationPort.findenZumSperren(id)
                .orElseThrow(() -> new NoSuchElementException("Station " + id + " wurde nicht gefunden."));
    }

    private void pruefeFreienPlatz(StationPort.StationData data) {
        Station station = new Station(data.name(), data.kapazitaet());
        int belegt = radPort.anStationZaehlen(data.id());
        if (station.freiePlaetze(belegt) == 0) {
            throw new IllegalStateException("Die Station hat keine freien Plaetze.");
        }
    }

    private RadPort.RadData finden(long id) {
        return radPort.finden(id)
                .orElseThrow(() -> new NoSuchElementException("Rad " + id + " wurde nicht gefunden."));
    }

    private static RadView view(RadPort.RadData data) {
        return new RadView(data.id(), data.nummer(), data.zustand(), data.stationId());
    }
}
