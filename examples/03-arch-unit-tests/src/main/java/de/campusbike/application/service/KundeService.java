package de.campusbike.application.service;

import de.campusbike.application.port.in.KundeUseCase;
import de.campusbike.application.port.out.KundePort;
import de.campusbike.application.port.out.UnitOfWorkPort;
import de.campusbike.domain.Kunde;

import java.util.NoSuchElementException;

public class KundeService implements KundeUseCase {
    private final KundePort kundePort;
    private final UnitOfWorkPort unitOfWork;

    public KundeService(KundePort kundePort, UnitOfWorkPort unitOfWork) {
        this.kundePort = kundePort;
        this.unitOfWork = unitOfWork;
    }

    @Override
    public KundeView kundeAnlegen(CreateKundeCommand command) {
        return unitOfWork.ausfuehren(() -> {
            Kunde kunde = new Kunde(command.name(), 0);
            return view(kundePort.speichern(new KundePort.KundeData(null, kunde.name(), kunde.guthaben())));
        });
    }

    @Override
    public KundeView kundeAnzeigen(long id) {
        return view(finden(id));
    }

    @Override
    public KundeView guthabenAufladen(long id, TopUpCommand command) {
        return unitOfWork.ausfuehren(() -> {
            KundePort.KundeData data = kundePort.findenZumSperren(id)
                    .orElseThrow(() -> new NoSuchElementException("Kunde " + id + " wurde nicht gefunden."));
            Kunde kunde = new Kunde(data.name(), data.guthabenCent()).aufladen(command.betragCent());
            return view(kundePort.speichern(
                    new KundePort.KundeData(data.id(), kunde.name(), kunde.guthaben())));
        });
    }

    private KundePort.KundeData finden(long id) {
        return kundePort.finden(id)
                .orElseThrow(() -> new NoSuchElementException("Kunde " + id + " wurde nicht gefunden."));
    }

    private static KundeView view(KundePort.KundeData data) {
        return new KundeView(data.id(), data.name(), data.guthabenCent());
    }
}
