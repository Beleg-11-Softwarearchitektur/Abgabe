package de.campusbike.domain;

public record Station(String name, int kapazitaet) {
    public Station {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Der Stationsname darf nicht leer sein.");
        }
        if (kapazitaet <= 0) {
            throw new IllegalArgumentException("Die Kapazitaet muss groesser als null sein.");
        }
    }

    public int freiePlaetze(int belegtePlaetze) {
        if (belegtePlaetze < 0 || belegtePlaetze > kapazitaet) {
            throw new IllegalArgumentException("Die belegten Plaetze liegen ausserhalb der Kapazitaet.");
        }
        return kapazitaet - belegtePlaetze;
    }
}
