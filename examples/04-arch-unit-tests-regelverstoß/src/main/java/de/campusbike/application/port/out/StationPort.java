package de.campusbike.application.port.out;

import java.util.List;
import java.util.Optional;

public interface StationPort {
    StationData speichern(StationData station);

    Optional<StationData> finden(long id);

    Optional<StationData> findenZumSperren(long id);

    List<StationData> alleFinden();

    record StationData(Long id, String name, int kapazitaet) {
    }
}
