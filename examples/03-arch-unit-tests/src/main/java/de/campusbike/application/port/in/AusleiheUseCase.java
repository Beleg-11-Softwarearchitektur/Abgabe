package de.campusbike.application.port.in;

import java.util.List;

public interface AusleiheUseCase {
    AusleiheView ausleihen(StartAusleiheCommand command);

    AusleiheView zurueckgeben(long id, ReturnAusleiheCommand command);

    AusleiheView ausleiheAnzeigen(long id);

    List<AusleiheView> alleAusleihen();

    record StartAusleiheCommand(long kundenId, long radId) {
    }

    record ReturnAusleiheCommand(long stationId) {
    }

    record AusleiheView(long id, long kundenId, long radId, int beginn, Integer ende, boolean aktiv) {
    }
}
