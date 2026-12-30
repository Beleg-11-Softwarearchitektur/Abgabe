package de.campusbike.application.port.in;

import java.util.List;

public interface AusleiheUseCase {
    AusleiheView ausleihen(StartAusleiheCommand command);

    AusleiheView zurueckgeben(long id, ReturnAusleiheCommand command);

    AusleiheView ausleiheAnzeigen(long id);

    List<AusleiheView> alleAusleihen();

    record StartAusleiheCommand(Long kundenId, Long radId) {
    }

    record ReturnAusleiheCommand(Long stationId) {
    }

    record AusleiheView(long id, long kundenId, long radId, int beginn, Integer ende, boolean aktiv) {
    }
}
