package de.campusbike.adapter.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import de.campusbike.application.port.in.CampusBikeUseCases;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.NoSuchElementException;

public final class CampusBikeHttpServer implements AutoCloseable {
    private final HttpServer server;
    private final CampusBikeUseCases useCases;
    private final ObjectMapper json = new ObjectMapper();

    public CampusBikeHttpServer(int port, CampusBikeUseCases useCases) throws IOException {
        this.useCases = useCases;
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api", this::handle);
        server.setExecutor(null);
    }

    public void start() { server.start(); }
    public int port() { return server.getAddress().getPort(); }
    @Override public void close() { server.stop(0); }

    private void handle(HttpExchange exchange) throws IOException {
        try {
            Object response = dispatch(exchange);
            if (response == null) send(exchange, 204, null);
            else send(exchange, response instanceof Created<?> ? 201 : 200,
                    response instanceof Created<?> created ? created.value() : response);
        } catch (NoSuchElementException exception) {
            sendError(exchange, 404, exception.getMessage());
        } catch (IllegalArgumentException exception) {
            sendError(exchange, 400, exception.getMessage());
        } catch (IllegalStateException exception) {
            sendError(exchange, 409, exception.getMessage());
        } catch (IOException exception) {
            sendError(exchange, 400, "Ungültiger JSON-Request.");
        } catch (RuntimeException exception) {
            sendError(exchange, 500, "Interner Fehler.");
            throw exception;
        } finally {
            exchange.close();
        }
    }

    private Object dispatch(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();
        String[] parts = path.split("/");
        if ("/api/health".equals(path) && "GET".equals(method)) return Map.of("status", "ok");
        if (parts.length < 3 || !"api".equals(parts[1])) throw new NoSuchElementException("API-Endpunkt nicht gefunden.");
        String resource = parts[2];
        if (parts.length == 3) {
            return switch (resource) {
                case "stations" -> switch (method) {
                    case "GET" -> useCases.stationenAuflisten();
                    case "POST" -> {
                        StationRequest request = body(exchange, StationRequest.class);
                        yield new Created<>(useCases.stationAnlegen(request.name(), request.kapazitaet()));
                    }
                    default -> throw new NoSuchElementException("API-Endpunkt nicht gefunden.");
                };
                case "bikes" -> switch (method) {
                    case "GET" -> useCases.raederAuflisten();
                    case "POST" -> {
                        RadRequest request = body(exchange, RadRequest.class);
                        yield new Created<>(useCases.radAnlegen(request.nummer(), request.stationId()));
                    }
                    default -> throw new NoSuchElementException("API-Endpunkt nicht gefunden.");
                };
                case "customers" -> switch (method) {
                    case "GET" -> useCases.kundenAuflisten();
                    case "POST" -> {
                        KundeRequest request = body(exchange, KundeRequest.class);
                        yield new Created<>(useCases.kundeAnlegen(request.name(), request.guthaben()));
                    }
                    default -> throw new NoSuchElementException("API-Endpunkt nicht gefunden.");
                };
                case "rentals" -> "GET".equals(method) ? useCases.ausleihenAuflisten()
                        : "POST".equals(method) ? new Created<>(rentalStart(exchange))
                        : notFound();
                default -> throw new NoSuchElementException("API-Endpunkt nicht gefunden.");
            };
        }
        long id;
        try { id = Long.parseLong(parts[3]); }
        catch (NumberFormatException exception) { throw new IllegalArgumentException("Ungültige ID."); }
        if (parts.length == 4) {
            return switch (resource) {
                case "stations" -> switch (method) {
                    case "GET" -> useCases.stationAbrufen(id);
                    case "PUT" -> {
                        StationRequest request = body(exchange, StationRequest.class);
                        yield useCases.stationAendern(id, request.name(), request.kapazitaet());
                    }
                    case "DELETE" -> { useCases.stationLoeschen(id); yield null; }
                    default -> notFound();
                };
                case "bikes" -> switch (method) {
                    case "GET" -> useCases.radAbrufen(id);
                    case "DELETE" -> { useCases.radLoeschen(id); yield null; }
                    case "PATCH" -> useCases.radStatusAendern(id, body(exchange, StatusRequest.class).zustand());
                    default -> notFound();
                };
                case "customers" -> switch (method) {
                    case "GET" -> useCases.kundeAbrufen(id);
                    case "PATCH" -> useCases.guthabenAufladen(id, body(exchange, GuthabenRequest.class).betrag());
                    default -> notFound();
                };
                default -> notFound();
            };
        }
        if (parts.length == 5 && "rentals".equals(resource) && "return".equals(parts[4]) && "POST".equals(method)) {
            RueckgabeRequest request = body(exchange, RueckgabeRequest.class);
            return useCases.ausleiheBeenden(id, request.stationId(), request.jetzt());
        }
        throw new NoSuchElementException("API-Endpunkt nicht gefunden.");
    }

    private <T> T body(HttpExchange exchange, Class<T> type) throws IOException {
        return json.readValue(exchange.getRequestBody(), type);
    }

    private Object rentalStart(HttpExchange exchange) throws IOException {
        AusleiheRequest request = body(exchange, AusleiheRequest.class);
        return useCases.ausleiheStarten(request.kundeId(), request.radId(), request.beginn());
    }

    private static Object notFound() {
        throw new NoSuchElementException("API-Endpunkt nicht gefunden.");
    }

    private void sendError(HttpExchange exchange, int status, String message) throws IOException {
        send(exchange, status, Map.of("error", message == null ? "Anfrage fehlgeschlagen." : message));
    }

    private void send(HttpExchange exchange, int status, Object body) throws IOException {
        if (status == 204) {
            exchange.sendResponseHeaders(status, -1);
            return;
        }
        byte[] bytes = json.writeValueAsString(body).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
    }

    private record Created<T>(T value) {}
    private record StationRequest(String name, int kapazitaet) {}
    private record RadRequest(String nummer, long stationId) {}
    private record KundeRequest(String name, int guthaben) {}
    private record AusleiheRequest(long kundeId, long radId, int beginn) {}
    private record RueckgabeRequest(long stationId, int jetzt) {}
    private record StatusRequest(String zustand) {}
    private record GuthabenRequest(int betrag) {}
}
