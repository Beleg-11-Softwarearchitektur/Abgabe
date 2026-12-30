package de.campusbike.application.port.in;

import java.util.List;

public interface RadUseCase {
    List<RadView> alleRaeder(Long stationId, String zustand);

    RadView radAnzeigen(long id);

    RadView radAnlegen(CreateRadCommand command);

    RadView zustandAendern(long id, ChangeRadZustandCommand command);

    record CreateRadCommand(String nummer, Long stationId) {
    }

    record ChangeRadZustandCommand(String zustand) {
    }

    record RadView(long id, String nummer, String zustand, Long stationId) {
    }
}
