package de.campusbike.application.service;

import de.campusbike.application.port.in.StationUseCase;
import de.campusbike.application.port.out.RadPort;
import de.campusbike.application.port.out.StationPort;
import de.campusbike.application.port.out.UnitOfWorkPort;
import de.campusbike.domain.Station;

import java.util.List;
import java.util.NoSuchElementException;

public class StationService implements StationUseCase {
    private final StationPort stationPort;
    private final RadPort radPort;
    private final UnitOfWorkPort unitOfWork;

    public StationService(StationPort stationPort, RadPort radPort, UnitOfWorkPort unitOfWork) {
        this.stationPort = stationPort;
        this.radPort = radPort;
        this.unitOfWork = unitOfWork;
    }

    @Override
    public List<StationView> alleStationen() {
        return stationPort.alleFinden().stream().map(this::view).toList();
    }

    @Override
    public StationView stationAnzeigen(long id) {
        return view(finden(id));
    }

    @Override
    public StationView stationAnlegen(CreateStationCommand command) {
        return unitOfWork.ausfuehren(() -> {
            Station station = new Station(command.name(), command.kapazitaet());
            return view(stationPort.speichern(
                    new StationPort.StationData(null, station.name(), station.kapazitaet())));
        });
    }

    private StationPort.StationData finden(long id) {
        return stationPort.finden(id)
                .orElseThrow(() -> new NoSuchElementException("Station " + id + " wurde nicht gefunden."));
    }

    private StationView view(StationPort.StationData data) {
        int belegt = radPort.anStationZaehlen(data.id());
        Station station = new Station(data.name(), data.kapazitaet());
        return new StationView(data.id(), data.name(), data.kapazitaet(), belegt, station.freiePlaetze(belegt));
    }
}
