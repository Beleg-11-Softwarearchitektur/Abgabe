package de.campusbike.domain;

public record Rad(long id, String nummer, RadZustand zustand, Long stationId) {
    public Rad {
        if (id < 0 || (stationId != null && stationId <= 0)) {
            throw new IllegalArgumentException("Ungültige Rad- oder Stations-ID.");
        }
        if (nummer == null || nummer.isBlank()) {
            throw new IllegalArgumentException("Die Radnummer darf nicht leer sein.");
        }
        if (zustand == null) {
            throw new IllegalArgumentException("Der Radzustand muss angegeben werden.");
        }
        if ((zustand == RadZustand.ausgeliehen) != (stationId == null)) {
            throw new IllegalArgumentException("Ausgeliehene Räder dürfen keiner Station zugeordnet sein.");
        }
    }

    public Rad ausleihen() {
        if (zustand != RadZustand.verfuegbar || stationId == null) {
            throw new IllegalStateException("Das Rad ist nicht verfügbar.");
        }
        return new Rad(id, nummer, RadZustand.ausgeliehen, null);
    }

    public Rad zurueckgeben(long rueckgabeStationId) {
        if (zustand != RadZustand.ausgeliehen || rueckgabeStationId <= 0) {
            throw new IllegalStateException("Das Rad kann nicht zurückgegeben werden.");
        }
        return new Rad(id, nummer, RadZustand.verfuegbar, rueckgabeStationId);
    }

    public Rad statusAendern(RadZustand neuerZustand) {
        if (zustand == RadZustand.ausgeliehen || neuerZustand == RadZustand.ausgeliehen) {
            throw new IllegalStateException("Der Ausleihstatus wird nur über Ausleihen geändert.");
        }
        return new Rad(id, nummer, neuerZustand, stationId);
    }
}
