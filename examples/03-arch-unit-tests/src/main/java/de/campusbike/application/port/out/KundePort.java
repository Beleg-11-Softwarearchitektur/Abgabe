package de.campusbike.application.port.out;

import java.util.Optional;

public interface KundePort {
    KundeData speichern(KundeData kunde);

    Optional<KundeData> finden(long id);

    Optional<KundeData> findenZumSperren(long id);

    record KundeData(Long id, String name, int guthabenCent) {
    }
}
