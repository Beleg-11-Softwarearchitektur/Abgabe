package de.campusbike.domain;

public record Kunde(String name, int guthaben) {
    public Kunde {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Der Kundenname darf nicht leer sein.");
        }
        if (guthaben < 0) {
            throw new IllegalArgumentException("Das Guthaben darf nicht negativ sein.");
        }
    }

    public Kunde aufladen(int betrag) {
        if (betrag <= 0) {
            throw new IllegalArgumentException("Der Aufladebetrag muss groesser als null sein.");
        }
        if (betrag > Integer.MAX_VALUE - guthaben) {
            throw new IllegalArgumentException("Das Guthaben ueberschreitet den unterstuetzten Hoechstwert.");
        }
        return new Kunde(name, guthaben + betrag);
    }
}
