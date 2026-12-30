package de.campusbike.application.port.in;

import java.util.List;

public interface StationUseCase {
    List<StationView> alleStationen();

    StationView stationAnzeigen(long id);

    StationView stationAnlegen(CreateStationCommand command);

    record CreateStationCommand(String name, int kapazitaet) {
    }

    record StationView(long id, String name, int kapazitaet, int belegtePlaetze, int freiePlaetze) {
    }
}
