package de.campusbike.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AusleiheTest {
    @Test
    void beendetAktiveAusleiheAnDerRueckgabestation() {
        Ausleihe ausleihe = new Ausleihe(1, 2, 100, null, true);

        Ausleihe beendet = ausleihe.beenden(120, new Station("Campus", 10));

        assertFalse(beendet.aktiv());
        assertEquals(120, beendet.ende());
    }

    @Test
    void erlaubtKeineRueckgabeVorDemBeginn() {
        Ausleihe ausleihe = new Ausleihe(1, 2, 100, null, true);

        assertThrows(IllegalArgumentException.class,
                () -> ausleihe.beenden(99, new Station("Campus", 10)));
    }
}
