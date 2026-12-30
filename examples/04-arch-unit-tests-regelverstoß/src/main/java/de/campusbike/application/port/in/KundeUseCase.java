package de.campusbike.application.port.in;

public interface KundeUseCase {
    KundeView kundeAnlegen(CreateKundeCommand command);

    KundeView kundeAnzeigen(long id);

    KundeView guthabenAufladen(long id, TopUpCommand command);

    record CreateKundeCommand(String name) {
    }

    record TopUpCommand(int betragCent) {
    }

    record KundeView(long id, String name, int guthabenCent) {
    }
}
