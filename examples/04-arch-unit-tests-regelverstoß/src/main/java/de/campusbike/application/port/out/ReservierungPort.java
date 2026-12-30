package de.campusbike.application.port.out;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ReservierungPort {
    ReservierungData speichern(ReservierungData reservierung);

    Optional<ReservierungData> fuerRadFinden(long radId);

    List<ReservierungData> abgelaufeneFinden(Instant zeitpunkt);

    void loeschen(long radId);

    record ReservierungData(Long id, long kundenId, long radId, Instant laeuftAbAm) {
    }
}
