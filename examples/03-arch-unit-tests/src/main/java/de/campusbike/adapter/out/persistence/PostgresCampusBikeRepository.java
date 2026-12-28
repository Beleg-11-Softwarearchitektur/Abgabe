package de.campusbike.adapter.out.persistence;

import de.campusbike.application.port.out.CampusBikeRepository;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.*;
import java.util.function.Supplier;

public final class PostgresCampusBikeRepository implements CampusBikeRepository {
    private final String url;
    private final String user;
    private final String password;
    private final ThreadLocal<Connection> transactionConnection = new ThreadLocal<>();

    public PostgresCampusBikeRepository(String url, String user, String password) {
        this.url = Objects.requireNonNull(url);
        this.user = Objects.requireNonNull(user);
        this.password = Objects.requireNonNull(password);
    }

    public void initializeSchema() {
        try (InputStream input = getClass().getResourceAsStream("/schema.sql")) {
            if (input == null) throw new IllegalStateException("schema.sql fehlt im Klassenpfad.");
            String[] statements = new String(input.readAllBytes(), StandardCharsets.UTF_8).split(";");
            withConnection(connection -> {
                try (Statement statement = connection.createStatement()) {
                    for (String sql : statements) {
                        if (!sql.isBlank()) statement.execute(sql);
                    }
                }
                return null;
            });
        } catch (IOException exception) {
            throw new IllegalStateException("Datenbankschema konnte nicht gelesen werden.", exception);
        }
    }

    @Override public <T> T inTransaction(Supplier<T> operation) {
        if (transactionConnection.get() != null) return operation.get();
        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            connection.setAutoCommit(false);
            transactionConnection.set(connection);
            try {
                T result = operation.get();
                connection.commit();
                return result;
            } catch (RuntimeException | Error failure) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackFailure) {
                    failure.addSuppressed(rollbackFailure);
                }
                throw failure;
            } finally {
                transactionConnection.remove();
            }
        } catch (SQLException exception) {
            throw databaseError(exception);
        }
    }

    @Override public List<Map<String, Object>> alleStationen() {
        return withConnection(connection -> {
            List<Map<String, Object>> stations = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement("SELECT id, name, kapazitaet FROM station ORDER BY id");
                 ResultSet rows = statement.executeQuery()) {
                while (rows.next()) stations.add(readStation(connection, rows.getLong("id"), rows.getString("name"), rows.getInt("kapazitaet")));
            }
            return List.copyOf(stations);
        });
    }

    @Override public Optional<Map<String, Object>> station(long id) {
        return withConnection(connection -> {
            String sql = "SELECT id, name, kapazitaet FROM station WHERE id = ?" +
                    (transactionConnection.get() == null ? "" : " FOR UPDATE");
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, id);
                try (ResultSet row = statement.executeQuery()) {
                    return row.next() ? Optional.of(readStation(connection, row.getLong("id"), row.getString("name"), row.getInt("kapazitaet"))) : Optional.empty();
                }
            }
        });
    }

    @Override public Map<String, Object> stationSpeichern(Map<String, Object> station) {
        return withConnection(connection -> {
            long id = number(station, "id");
            String name = (String) station.get("name");
            int capacity = integer(station, "kapazitaet");
            if (id == 0) {
                try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO station(name, kapazitaet) VALUES (?, ?) RETURNING id")) {
                    statement.setString(1, name);
                    statement.setInt(2, capacity);
                    try (ResultSet row = statement.executeQuery()) { row.next(); id = row.getLong(1); }
                }
            } else {
                try (PreparedStatement statement = connection.prepareStatement("UPDATE station SET name = ?, kapazitaet = ? WHERE id = ?")) {
                    statement.setString(1, name);
                    statement.setInt(2, capacity);
                    statement.setLong(3, id);
                    if (statement.executeUpdate() == 0) throw new NoSuchElementException("Station " + id + " wurde nicht gefunden.");
                }
            }
            return readStation(connection, id, name, capacity);
        });
    }

    @Override public void stationLoeschen(long id) {
        withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement("DELETE FROM station WHERE id = ?")) {
                statement.setLong(1, id);
                if (statement.executeUpdate() == 0) throw new NoSuchElementException("Station " + id + " wurde nicht gefunden.");
            }
            return null;
        });
    }

    @Override public List<Map<String, Object>> alleRaeder() {
        return withConnection(connection -> {
            List<Map<String, Object>> result = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement("SELECT id, nummer, zustand, station_id FROM rad ORDER BY id");
                 ResultSet rows = statement.executeQuery()) {
                while (rows.next()) result.add(readRad(rows));
            }
            return List.copyOf(result);
        });
    }

    @Override public Optional<Map<String, Object>> rad(long id) {
        return withConnection(connection -> {
            String sql = "SELECT id, nummer, zustand, station_id FROM rad WHERE id = ?" +
                    (transactionConnection.get() == null ? "" : " FOR UPDATE");
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, id);
                try (ResultSet row = statement.executeQuery()) { return row.next() ? Optional.of(readRad(row)) : Optional.empty(); }
            }
        });
    }

    @Override public Map<String, Object> radSpeichern(Map<String, Object> rad) {
        return withConnection(connection -> {
            long id = number(rad, "id");
            String number = (String) rad.get("nummer");
            String state = (String) rad.get("zustand");
            Long stationId = (Long) rad.get("stationId");
            if (id == 0) {
                try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO rad(nummer, zustand, station_id) VALUES (?, ?, ?) RETURNING id")) {
                    statement.setString(1, number);
                    statement.setString(2, state);
                    setNullableLong(statement, 3, stationId);
                    try (ResultSet row = statement.executeQuery()) {
                        row.next();
                        return rowMap("id", row.getLong(1), "nummer", number, "zustand", state, "stationId", stationId);
                    }
                }
            }
            try (PreparedStatement statement = connection.prepareStatement("UPDATE rad SET nummer = ?, zustand = ?, station_id = ? WHERE id = ?")) {
                statement.setString(1, number);
                statement.setString(2, state);
                setNullableLong(statement, 3, stationId);
                statement.setLong(4, id);
                if (statement.executeUpdate() == 0) throw new NoSuchElementException("Rad " + id + " wurde nicht gefunden.");
            }
            return rad;
        });
    }

    @Override public void radLoeschen(long id) {
        withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement("DELETE FROM rad WHERE id = ?")) {
                statement.setLong(1, id);
                if (statement.executeUpdate() == 0) throw new NoSuchElementException("Rad " + id + " wurde nicht gefunden.");
            }
            return null;
        });
    }

    @Override public List<Map<String, Object>> alleKunden() {
        return withConnection(connection -> {
            List<Map<String, Object>> result = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement("SELECT id, name, guthaben FROM kunde ORDER BY id");
                 ResultSet rows = statement.executeQuery()) {
                while (rows.next()) result.add(readKunde(rows));
            }
            return List.copyOf(result);
        });
    }

    @Override public Optional<Map<String, Object>> kunde(long id) {
        return withConnection(connection -> {
            String sql = "SELECT id, name, guthaben FROM kunde WHERE id = ?" +
                    (transactionConnection.get() == null ? "" : " FOR UPDATE");
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, id);
                try (ResultSet row = statement.executeQuery()) { return row.next() ? Optional.of(readKunde(row)) : Optional.empty(); }
            }
        });
    }

    @Override public Map<String, Object> kundeSpeichern(Map<String, Object> kunde) {
        return withConnection(connection -> {
            long id = number(kunde, "id");
            String name = (String) kunde.get("name");
            int balance = integer(kunde, "guthaben");
            if (id == 0) {
                try (PreparedStatement statement = connection.prepareStatement("INSERT INTO kunde(name, guthaben) VALUES (?, ?) RETURNING id")) {
                    statement.setString(1, name);
                    statement.setInt(2, balance);
                    try (ResultSet row = statement.executeQuery()) { row.next(); return rowMap("id", row.getLong(1), "name", name, "guthaben", balance); }
                }
            }
            try (PreparedStatement statement = connection.prepareStatement("UPDATE kunde SET name = ?, guthaben = ? WHERE id = ?")) {
                statement.setString(1, name);
                statement.setInt(2, balance);
                statement.setLong(3, id);
                if (statement.executeUpdate() == 0) throw new NoSuchElementException("Kunde " + id + " wurde nicht gefunden.");
            }
            return kunde;
        });
    }

    @Override public List<Map<String, Object>> alleAusleihen() {
        return withConnection(connection -> {
            List<Map<String, Object>> result = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement("SELECT id, kunde_id, rad_id, beginn, ende, aktiv FROM ausleihe ORDER BY id");
                 ResultSet rows = statement.executeQuery()) {
                while (rows.next()) result.add(readAusleihe(rows));
            }
            return List.copyOf(result);
        });
    }

    @Override public Optional<Map<String, Object>> ausleihe(long id) {
        return withConnection(connection -> {
            String sql = "SELECT id, kunde_id, rad_id, beginn, ende, aktiv FROM ausleihe WHERE id = ?" +
                    (transactionConnection.get() == null ? "" : " FOR UPDATE");
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, id);
                try (ResultSet row = statement.executeQuery()) { return row.next() ? Optional.of(readAusleihe(row)) : Optional.empty(); }
            }
        });
    }

    @Override public Map<String, Object> ausleiheSpeichern(Map<String, Object> rental) {
        return withConnection(connection -> {
            long id = number(rental, "id");
            long customerId = number(rental, "kundeId");
            long bikeId = number(rental, "radId");
            int start = integer(rental, "beginn");
            Integer end = (Integer) rental.get("ende");
            boolean active = (Boolean) rental.get("aktiv");
            if (id == 0) {
                try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO ausleihe(kunde_id, rad_id, beginn, ende, aktiv) VALUES (?, ?, ?, ?, ?) RETURNING id")) {
                    statement.setLong(1, customerId);
                    statement.setLong(2, bikeId);
                    statement.setInt(3, start);
                    setNullableInteger(statement, 4, end);
                    statement.setBoolean(5, active);
                    try (ResultSet row = statement.executeQuery()) {
                        row.next();
                        return rowMap("id", row.getLong(1), "kundeId", customerId, "radId", bikeId,
                                "beginn", start, "ende", end, "aktiv", active);
                    }
                }
            }
            try (PreparedStatement statement = connection.prepareStatement("UPDATE ausleihe SET ende = ?, aktiv = ? WHERE id = ?")) {
                setNullableInteger(statement, 1, end);
                statement.setBoolean(2, active);
                statement.setLong(3, id);
                if (statement.executeUpdate() == 0) throw new NoSuchElementException("Ausleihe " + id + " wurde nicht gefunden.");
            }
            return rental;
        });
    }

    private Map<String, Object> readStation(Connection connection, long id, String name, int capacity) throws SQLException {
        Set<Long> radIds = new HashSet<>();
        try (PreparedStatement statement = connection.prepareStatement("SELECT id FROM rad WHERE station_id = ?")) {
            statement.setLong(1, id);
            try (ResultSet rows = statement.executeQuery()) { while (rows.next()) radIds.add(rows.getLong(1)); }
        }
        return rowMap("id", id, "name", name, "kapazitaet", capacity, "radIds", radIds);
    }

    private static Map<String, Object> readRad(ResultSet row) throws SQLException {
        long stationId = row.getLong("station_id");
        boolean noStation = row.wasNull();
        return rowMap("id", row.getLong("id"), "nummer", row.getString("nummer"), "zustand", row.getString("zustand"),
                "stationId", noStation ? null : stationId);
    }

    private static Map<String, Object> readKunde(ResultSet row) throws SQLException {
        return rowMap("id", row.getLong("id"), "name", row.getString("name"), "guthaben", row.getInt("guthaben"));
    }

    private static Map<String, Object> readAusleihe(ResultSet row) throws SQLException {
        int end = row.getInt("ende");
        Integer nullableEnd = row.wasNull() ? null : end;
        return rowMap("id", row.getLong("id"), "kundeId", row.getLong("kunde_id"), "radId", row.getLong("rad_id"),
                "beginn", row.getInt("beginn"), "ende", nullableEnd, "aktiv", row.getBoolean("aktiv"));
    }

    private static Map<String, Object> rowMap(Object... values) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (int i = 0; i < values.length; i += 2) result.put((String) values[i], values[i + 1]);
        return result;
    }

    private static long number(Map<String, Object> data, String key) {
        return ((Number) data.get(key)).longValue();
    }

    private static int integer(Map<String, Object> data, String key) {
        return ((Number) data.get(key)).intValue();
    }

    private static void setNullableLong(PreparedStatement statement, int index, Long value) throws SQLException {
        if (value == null) statement.setNull(index, Types.BIGINT); else statement.setLong(index, value);
    }

    private static void setNullableInteger(PreparedStatement statement, int index, Integer value) throws SQLException {
        if (value == null) statement.setNull(index, Types.INTEGER); else statement.setInt(index, value);
    }

    private <T> T withConnection(SqlOperation<T> operation) {
        Connection transaction = transactionConnection.get();
        if (transaction != null) {
            try { return operation.apply(transaction); }
            catch (SQLException exception) { throw databaseError(exception); }
        }
        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            return operation.apply(connection);
        } catch (SQLException exception) {
            throw databaseError(exception);
        }
    }

    private static RuntimeException databaseError(SQLException exception) {
        if (exception.getSQLState() != null && exception.getSQLState().startsWith("23")) {
            return new IllegalStateException("Datenbankbedingung verletzt: " + exception.getMessage(), exception);
        }
        return new RuntimeException("Datenbankoperation fehlgeschlagen: " + exception.getMessage(), exception);
    }

    @FunctionalInterface
    private interface SqlOperation<T> {
        T apply(Connection connection) throws SQLException;
    }
}
