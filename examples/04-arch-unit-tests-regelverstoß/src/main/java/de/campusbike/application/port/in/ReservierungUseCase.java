package de.campusbike.application.port.in;

import java.time.Instant;

public interface ReservierungUseCase {
    ReservierungView reservieren(ReservierungCommand command);

    void reservierungenAblaufenLassen();

    record ReservierungCommand(Long kundenId, Long radId) {
    }

    record ReservierungView(long id, long kundenId, long radId, Instant laeuftAbAm) {
    }
}
