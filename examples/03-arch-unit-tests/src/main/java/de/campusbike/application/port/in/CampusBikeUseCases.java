package de.campusbike.application.port.in;

import java.util.List;
import java.util.Map;

public interface CampusBikeUseCases {
    Map<String, Object> stationAnlegen(String name, int kapazitaet);
    List<Map<String, Object>> stationenAuflisten();
    Map<String, Object> stationAbrufen(long id);
    Map<String, Object> stationAendern(long id, String name, int kapazitaet);
    void stationLoeschen(long id);
    Map<String, Object> radAnlegen(String nummer, long stationId);
    List<Map<String, Object>> raederAuflisten();
    Map<String, Object> radAbrufen(long id);
    Map<String, Object> radStatusAendern(long id, String zustand);
    void radLoeschen(long id);
    Map<String, Object> kundeAnlegen(String name, int guthaben);
    List<Map<String, Object>> kundenAuflisten();
    Map<String, Object> kundeAbrufen(long id);
    Map<String, Object> guthabenAufladen(long id, int betrag);
    Map<String, Object> ausleiheStarten(long kundeId, long radId, int beginn);
    List<Map<String, Object>> ausleihenAuflisten();
    Map<String, Object> ausleiheBeenden(long id, long stationId, int jetzt);
}
