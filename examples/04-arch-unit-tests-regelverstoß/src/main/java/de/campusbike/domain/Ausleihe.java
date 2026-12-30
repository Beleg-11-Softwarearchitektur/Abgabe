package de.campusbike.domain;

public record Ausleihe(long kundenId, long radId, int beginn, Integer ende, boolean aktiv) {
    public Ausleihe {
        if (kundenId <= 0 || radId <= 0) {
            throw new IllegalArgumentException("Kunde und Rad muessen gueltige IDs haben.");
        }
        if (beginn < 0 || beginn >= 24 * 60) {
            throw new IllegalArgumentException("Der Beginn muss innerhalb eines Tages liegen.");
        }
        if (aktiv != (ende == null)) {
            throw new IllegalArgumentException("Aktive Ausleihen haben kein Ende; beendete schon.");
        }
        if (ende != null && (ende < beginn || ende >= 24 * 60)) {
            throw new IllegalArgumentException("Das Ende muss nach dem Beginn am selben Tag liegen.");
        }
    }

    public Ausleihe beenden(int jetzt, Station rueckgabe) {
        if (!aktiv) {
            throw new IllegalStateException("Die Ausleihe ist bereits beendet.");
        }
        if (jetzt < beginn || jetzt >= 24 * 60) {
            throw new IllegalArgumentException("Das Ende muss nach dem Beginn am selben Tag liegen.");
        }
        if (rueckgabe == null) {
            throw new IllegalArgumentException("Eine Rueckgabestation ist erforderlich.");
        }
        return new Ausleihe(kundenId, radId, beginn, jetzt, false);
    }
}
