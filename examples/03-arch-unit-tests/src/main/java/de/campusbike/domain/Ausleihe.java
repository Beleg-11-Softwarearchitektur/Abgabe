package de.campusbike.domain;

public record Ausleihe(long id, long kundeId, long radId, int beginn, Integer ende, boolean aktiv) {
    public Ausleihe {
        if (id < 0 || kundeId <= 0 || radId <= 0 || beginn < 0 || beginn >= 1440
                || (ende != null && (ende < beginn || ende >= 1440))) {
            throw new IllegalArgumentException("Ungültige Ausleihdaten.");
        }
        if (aktiv != (ende == null)) {
            throw new IllegalArgumentException("Aktive Ausleihen haben kein Ende; beendete haben eines.");
        }
    }

    public Ausleihe beenden(int jetzt) {
        if (!aktiv || jetzt < beginn || jetzt >= 1440) {
            throw new IllegalStateException("Ungültiger Zeitpunkt oder Ausleihe bereits beendet.");
        }
        return new Ausleihe(id, kundeId, radId, beginn, jetzt, false);
    }
}
