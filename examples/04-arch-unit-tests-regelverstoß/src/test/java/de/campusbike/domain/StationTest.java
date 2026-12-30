package de.campusbike.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StationTest {
    @Test
    void berechnetFreiePlaetze() {
        assertEquals(3, new Station("Campus", 5).freiePlaetze(2));
    }

    @Test
    void lehntUeberbelegungAb() {
        Station station = new Station("Campus", 2);
        assertThrows(IllegalArgumentException.class, () -> station.freiePlaetze(3));
    }
}
