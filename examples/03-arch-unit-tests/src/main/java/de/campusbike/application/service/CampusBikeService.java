package de.campusbike.application.service;

import de.campusbike.application.port.in.CampusBikeUseCases;
import de.campusbike.application.port.out.CampusBikeRepository;
import de.campusbike.domain.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

public final class CampusBikeService implements CampusBikeUseCases {
    private final CampusBikeRepository repository;

    public CampusBikeService(CampusBikeRepository repository) {
        this.repository = repository;
    }

    @Override public Map<String, Object> stationAnlegen(String name, int kapazitaet) {
        return repository.inTransaction(() -> stationView(station(repository.stationSpeichern(stationMap(new Station(0, name, kapazitaet, Set.of()))))));
    }

    @Override public List<Map<String, Object>> stationenAuflisten() {
        return repository.alleStationen().stream().map(CampusBikeService::station).map(CampusBikeService::stationView).toList();
    }

    @Override public Map<String, Object> stationAbrufen(long id) {
        return stationView(station(require(repository.station(id), "Station", id)));
    }

    @Override public Map<String, Object> stationAendern(long id, String name, int kapazitaet) {
        return repository.inTransaction(() -> {
            Station old = station(require(repository.station(id), "Station", id));
            return stationView(station(repository.stationSpeichern(stationMap(new Station(id, name, kapazitaet, old.radIds())))));
        });
    }

    @Override public void stationLoeschen(long id) {
        repository.inTransaction(() -> {
            Station station = station(require(repository.station(id), "Station", id));
            if (!station.radIds().isEmpty()) throw new IllegalStateException("Eine belegte Station kann nicht gelöscht werden.");
            repository.stationLoeschen(id);
            return null;
        });
    }

    @Override public Map<String, Object> radAnlegen(String nummer, long stationId) {
        return repository.inTransaction(() -> {
            Station station = station(require(repository.station(stationId), "Station", stationId));
            Rad rad = rad(repository.radSpeichern(radMap(new Rad(0, nummer, RadZustand.verfuegbar, station.id()))));
            station.addRad(rad.id());
            repository.stationSpeichern(stationMap(station));
            return radView(rad);
        });
    }

    @Override public List<Map<String, Object>> raederAuflisten() {
        return repository.alleRaeder().stream().map(CampusBikeService::rad).map(CampusBikeService::radView).toList();
    }

    @Override public Map<String, Object> radAbrufen(long id) {
        return radView(rad(require(repository.rad(id), "Rad", id)));
    }

    @Override public Map<String, Object> radStatusAendern(long id, String zustand) {
        RadZustand neuerZustand;
        try {
            neuerZustand = RadZustand.valueOf(zustand);
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new IllegalArgumentException("Unbekannter Radzustand: " + zustand, exception);
        }
        return repository.inTransaction(() -> radView(rad(repository.radSpeichern(
                radMap(rad(require(repository.rad(id), "Rad", id)).statusAendern(neuerZustand))))));
    }

    @Override public void radLoeschen(long id) {
        repository.inTransaction(() -> {
            Rad rad = rad(require(repository.rad(id), "Rad", id));
            if (rad.zustand() == RadZustand.ausgeliehen) throw new IllegalStateException("Ein ausgeliehenes Rad kann nicht gelöscht werden.");
            Station station = station(require(repository.station(rad.stationId()), "Station", rad.stationId()));
            station.removeRad(id);
            repository.stationSpeichern(stationMap(station));
            repository.radLoeschen(id);
            return null;
        });
    }

    @Override public Map<String, Object> kundeAnlegen(String name, int guthaben) {
        return kundeView(kunde(repository.inTransaction(() -> repository.kundeSpeichern(kundeMap(new Kunde(0, name, guthaben))))));
    }

    @Override public List<Map<String, Object>> kundenAuflisten() {
        return repository.alleKunden().stream().map(CampusBikeService::kunde).map(CampusBikeService::kundeView).toList();
    }

    @Override public Map<String, Object> kundeAbrufen(long id) {
        return kundeView(kunde(require(repository.kunde(id), "Kunde", id)));
    }

    @Override public Map<String, Object> guthabenAufladen(long id, int betrag) {
        return repository.inTransaction(() -> kundeView(kunde(repository.kundeSpeichern(
                kundeMap(kunde(require(repository.kunde(id), "Kunde", id)).aufladen(betrag))))));
    }

    @Override public Map<String, Object> ausleiheStarten(long kundeId, long radId, int beginn) {
        return repository.inTransaction(() -> {
            kunde(require(repository.kunde(kundeId), "Kunde", kundeId));
            Rad rad = rad(require(repository.rad(radId), "Rad", radId));
            Rad ausgeliehen = rad.ausleihen();
            Station station = station(require(repository.station(rad.stationId()), "Station", rad.stationId()));
            Ausleihe ausleihe = ausleihe(repository.ausleiheSpeichern(ausleiheMap(new Ausleihe(0, kundeId, radId, beginn, null, true))));
            station.removeRad(radId);
            repository.stationSpeichern(stationMap(station));
            repository.radSpeichern(radMap(ausgeliehen));
            return ausleiheView(ausleihe);
        });
    }

    @Override public List<Map<String, Object>> ausleihenAuflisten() {
        return repository.alleAusleihen().stream().map(CampusBikeService::ausleihe).map(CampusBikeService::ausleiheView).toList();
    }

    @Override public Map<String, Object> ausleiheBeenden(long id, long stationId, int jetzt) {
        return repository.inTransaction(() -> {
            Ausleihe ausleihe = ausleihe(require(repository.ausleihe(id), "Ausleihe", id));
            Station station = station(require(repository.station(stationId), "Station", stationId));
            Rad rad = rad(require(repository.rad(ausleihe.radId()), "Rad", ausleihe.radId()));
            Ausleihe beendet = ausleihe(repository.ausleiheSpeichern(ausleiheMap(ausleihe.beenden(jetzt))));
            station.addRad(rad.id());
            repository.stationSpeichern(stationMap(station));
            repository.radSpeichern(radMap(rad.zurueckgeben(station.id())));
            return ausleiheView(beendet);
        });
    }

    private static <T> T require(java.util.Optional<T> value, String type, long id) {
        return value.orElseThrow(() -> new NoSuchElementException(type + " " + id + " wurde nicht gefunden."));
    }

    private static Map<String, Object> stationView(Station station) {
        return Map.of("id", station.id(), "name", station.name(), "kapazitaet", station.kapazitaet(),
                "freiePlaetze", station.freiePlaetze());
    }

    private static Map<String, Object> radView(Rad rad) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", rad.id());
        result.put("nummer", rad.nummer());
        result.put("zustand", rad.zustand());
        result.put("stationId", rad.stationId());
        return result;
    }

    private static Map<String, Object> kundeView(Kunde kunde) {
        return Map.of("id", kunde.id(), "name", kunde.name(), "guthaben", kunde.guthaben());
    }

    private static Map<String, Object> ausleiheView(Ausleihe ausleihe) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", ausleihe.id());
        result.put("kundeId", ausleihe.kundeId());
        result.put("radId", ausleihe.radId());
        result.put("beginn", ausleihe.beginn());
        result.put("ende", ausleihe.ende());
        result.put("aktiv", ausleihe.aktiv());
        return result;
    }

    private static Map<String, Object> stationMap(Station station) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", station.id()); data.put("name", station.name()); data.put("kapazitaet", station.kapazitaet());
        data.put("radIds", station.radIds());
        return data;
    }

    private static Station station(Map<String, Object> data) {
        @SuppressWarnings("unchecked")
        Set<Long> radIds = (Set<Long>) data.get("radIds");
        return new Station(number(data, "id"), (String) data.get("name"), integer(data, "kapazitaet"), radIds);
    }

    private static Map<String, Object> radMap(Rad rad) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", rad.id()); data.put("nummer", rad.nummer()); data.put("zustand", rad.zustand().name());
        data.put("stationId", rad.stationId());
        return data;
    }

    private static Rad rad(Map<String, Object> data) {
        return new Rad(number(data, "id"), (String) data.get("nummer"),
                RadZustand.valueOf((String) data.get("zustand")), (Long) data.get("stationId"));
    }

    private static Map<String, Object> kundeMap(Kunde kunde) {
        return Map.of("id", kunde.id(), "name", kunde.name(), "guthaben", kunde.guthaben());
    }

    private static Kunde kunde(Map<String, Object> data) {
        return new Kunde(number(data, "id"), (String) data.get("name"), integer(data, "guthaben"));
    }

    private static Map<String, Object> ausleiheMap(Ausleihe ausleihe) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", ausleihe.id()); data.put("kundeId", ausleihe.kundeId()); data.put("radId", ausleihe.radId());
        data.put("beginn", ausleihe.beginn()); data.put("ende", ausleihe.ende()); data.put("aktiv", ausleihe.aktiv());
        return data;
    }

    private static Ausleihe ausleihe(Map<String, Object> data) {
        return new Ausleihe(number(data, "id"), number(data, "kundeId"), number(data, "radId"),
                integer(data, "beginn"), (Integer) data.get("ende"), (Boolean) data.get("aktiv"));
    }

    private static long number(Map<String, Object> data, String key) {
        return ((Number) data.get(key)).longValue();
    }

    private static int integer(Map<String, Object> data, String key) {
        return ((Number) data.get(key)).intValue();
    }
}
