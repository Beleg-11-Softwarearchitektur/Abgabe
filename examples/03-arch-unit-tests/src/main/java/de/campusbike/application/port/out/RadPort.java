package de.campusbike.application.port.out;

import java.util.List;
import java.util.Optional;

public interface RadPort {
    RadData speichern(RadData rad);

    Optional<RadData> finden(long id);

    Optional<RadData> findenZumSperren(long id);

    List<RadData> alleFinden(Long stationId, String zustand);

    int anStationZaehlen(long stationId);

    record RadData(Long id, String nummer, String zustand, Long stationId) {
    }
}
