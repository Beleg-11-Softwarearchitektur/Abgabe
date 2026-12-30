package de.campusbike.domain;

public record Rad(String nummer, RadZustand zustand) {
    public Rad {
        if (nummer == null || nummer.isBlank()) {
            throw new IllegalArgumentException("Die Radnummer darf nicht leer sein.");
        }
        if (zustand == null) {
            throw new IllegalArgumentException("Der Radzustand muss angegeben werden.");
        }
    }

    public Rad ausleihen() {
        if (zustand != RadZustand.verfuegbar && zustand != RadZustand.reserviert) {
            throw new IllegalStateException("Nur verfuegbare oder reservierte Raeder koennen ausgeliehen werden.");
        }
        return new Rad(nummer, RadZustand.ausgeliehen);
    }

    public Rad zurueckgeben() {
        if (zustand != RadZustand.ausgeliehen) {
            throw new IllegalStateException("Nur ausgeliehene Raeder koennen zurueckgegeben werden.");
        }
        return new Rad(nummer, RadZustand.verfuegbar);
    }

    public Rad zustandSetzen(RadZustand neuerZustand) {
        return new Rad(nummer, neuerZustand);
    }
}
