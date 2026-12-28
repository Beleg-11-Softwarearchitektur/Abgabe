package de.campusbike.adapter.in.web;

import de.campusbike.application.port.in.CampusBikeUseCases;
import org.junit.jupiter.api.Test;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;

class CampusBikeHttpServerTest {
    @Test
    void createsAndListsStationsOverHttp() throws Exception {
        List<Map<String, Object>> stations = new ArrayList<>();
        AtomicLong nextId = new AtomicLong(1);
        CampusBikeUseCases useCases = (CampusBikeUseCases) java.lang.reflect.Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{CampusBikeUseCases.class}, (proxy, method, args) -> {
                    if ("stationAnlegen".equals(method.getName())) {
                        Map<String, Object> station = Map.of("id", nextId.getAndIncrement(), "name", args[0],
                                "kapazitaet", args[1], "freiePlaetze", args[1]);
                        stations.add(station);
                        return station;
                    }
                    if ("stationenAuflisten".equals(method.getName())) return List.copyOf(stations);
                    throw new UnsupportedOperationException(method.getName());
                });

        try (CampusBikeHttpServer server = new CampusBikeHttpServer(0, useCases)) {
            server.start();
            HttpClient client = HttpClient.newHttpClient();
            URI base = URI.create("http://localhost:" + server.port() + "/api/stations");
            HttpResponse<String> created = client.send(HttpRequest.newBuilder(base)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString("{\"name\":\"Campus Mitte\",\"kapazitaet\":12}"))
                    .build(), HttpResponse.BodyHandlers.ofString());
            HttpResponse<String> listed = client.send(HttpRequest.newBuilder(base).GET().build(),
                    HttpResponse.BodyHandlers.ofString());

            assertEquals(201, created.statusCode());
            assertTrue(created.body().contains("\"name\":\"Campus Mitte\""));
            assertEquals(200, listed.statusCode());
            assertTrue(listed.body().contains("\"freiePlaetze\":12"));
        }
    }
}
