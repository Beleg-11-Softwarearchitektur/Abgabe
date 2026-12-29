package de.campusbike.domain.domainservice;

import de.campusbike.domain.Ausleihe;
import de.campusbike.domain.Rad;

public class AusleihRegeln {
    public StartResult beginnen(long kundenId, long radId, Rad rad, int beginn) {
        Rad ausgeliehenesRad = rad.ausleihen();
        Ausleihe ausleihe = new Ausleihe(kundenId, radId, beginn, null, true);
        return new StartResult(ausleihe, ausgeliehenesRad);
    }

    public record StartResult(Ausleihe ausleihe, Rad rad) {
    }
}
