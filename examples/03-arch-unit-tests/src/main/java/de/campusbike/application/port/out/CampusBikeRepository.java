package de.campusbike.application.port.out;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

public interface CampusBikeRepository {
    <T> T inTransaction(Supplier<T> operation);
    List<Map<String, Object>> alleStationen();
    Optional<Map<String, Object>> station(long id);
    Map<String, Object> stationSpeichern(Map<String, Object> station);
    void stationLoeschen(long id);
    List<Map<String, Object>> alleRaeder();
    Optional<Map<String, Object>> rad(long id);
    Map<String, Object> radSpeichern(Map<String, Object> rad);
    void radLoeschen(long id);
    List<Map<String, Object>> alleKunden();
    Optional<Map<String, Object>> kunde(long id);
    Map<String, Object> kundeSpeichern(Map<String, Object> kunde);
    List<Map<String, Object>> alleAusleihen();
    Optional<Map<String, Object>> ausleihe(long id);
    Map<String, Object> ausleiheSpeichern(Map<String, Object> ausleihe);
}
