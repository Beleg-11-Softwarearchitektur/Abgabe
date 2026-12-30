package de.campusbike.application.port.out;

import java.util.List;
import java.util.Optional;

public interface AusleihePort {
    AusleiheData speichern(AusleiheData ausleihe);

    Optional<AusleiheData> finden(long id);

    Optional<AusleiheData> findenZumSperren(long id);

    Optional<AusleiheData> aktiveAusleiheFuerRadFinden(long radId);

    List<AusleiheData> alleFinden();

    record AusleiheData(Long id, long kundenId, long radId, int beginn, Integer ende, boolean aktiv) {
    }
}
