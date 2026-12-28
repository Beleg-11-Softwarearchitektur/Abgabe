package de.campusbike.domain;

import org.junit.jupiter.api.Test;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class CampusBikeDomainTest {
    @Test
    void stationRejectsCapacityOverflow() {
        Station station = new Station(1, "Campus Mitte", 1, Set.of(10L));

        assertEquals(0, station.freiePlaetze());
        assertThrows(IllegalStateException.class, () -> station.addRad(11));
    }

    @Test
    void bikeCanOnlyBeRentedFromAnAvailableStation() {
        Rad bike = new Rad(1, "CB-001", RadZustand.verfuegbar, 2L);

        Rad rented = bike.ausleihen();

        assertEquals(RadZustand.ausgeliehen, rented.zustand());
        assertNull(rented.stationId());
        assertThrows(IllegalStateException.class, rented::ausleihen);
    }

    @Test
    void customerTopUpRequiresPositiveAmountAndPreservesCents() {
        Kunde customer = new Kunde(1, "Ada", 125);

        assertEquals(625, customer.aufladen(500).guthaben());
        assertThrows(IllegalArgumentException.class, () -> customer.aufladen(0));
    }

    @Test
    void rentalCannotEndBeforeStartOrTwice() {
        Ausleihe rental = new Ausleihe(1, 2, 3, 540, null, true);

        assertThrows(IllegalStateException.class, () -> rental.beenden(539));
        assertFalse(rental.beenden(600).aktiv());
        assertThrows(IllegalStateException.class, () -> rental.beenden(601).beenden(602));
    }
}
