package de.campusbike.domain;

public record Kunde(long id, String name, int guthaben) {
    public Kunde {
        if (id < 0) {
            throw new IllegalArgumentException("Die Kunden-ID darf nicht negativ sein.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Der Kundenname darf nicht leer sein.");
        }
        if (guthaben < 0) {
            throw new IllegalArgumentException("Das Guthaben darf nicht negativ sein.");
        }
    }

    public Kunde aufladen(int betrag) {
        if (betrag <= 0) {
            throw new IllegalArgumentException("Der Aufladebetrag muss positiv sein.");
        }
        try {
            return new Kunde(id, name, Math.addExact(guthaben, betrag));
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Das Guthaben überschreitet den unterstützten Wertebereich.", exception);
        }
    }
}
