package de.campusbike.domain;

import java.util.HashSet;
import java.util.Set;

public final class Station {
    private final long id;
    private final String name;
    private final int kapazitaet;
    private final Set<Long> radIds;

    public Station(long id, String name, int kapazitaet, Set<Long> radIds) {
        if (id < 0) {
            throw new IllegalArgumentException("Die Stations-ID darf nicht negativ sein.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Der Stationsname darf nicht leer sein.");
        }
        if (kapazitaet < 0 || radIds == null || radIds.size() > kapazitaet) {
            throw new IllegalArgumentException("Ungültige Stationskapazität oder Belegung.");
        }
        this.id = id;
        this.name = name;
        this.kapazitaet = kapazitaet;
        this.radIds = new HashSet<>(radIds);
    }

    public long id() { return id; }
    public String name() { return name; }
    public int kapazitaet() { return kapazitaet; }
    public Set<Long> radIds() { return Set.copyOf(radIds); }
    public int freiePlaetze() { return kapazitaet - radIds.size(); }

    public void addRad(long radId) {
        if (!radIds.contains(radId) && freiePlaetze() == 0) {
            throw new IllegalStateException("Die Station hat keine freien Plätze.");
        }
        radIds.add(radId);
    }

    public void removeRad(long radId) {
        radIds.remove(radId);
    }
}
