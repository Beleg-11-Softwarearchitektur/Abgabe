package de.campusbike.adapter.out.persistence;

import de.campusbike.application.port.out.StationPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class StationPersistenceAdapter implements StationPort {
    private static final RowMapper<StationData> ROW_MAPPER = (rs, rowNum) ->
            new StationData(rs.getLong("id"), rs.getString("name"), rs.getInt("capacity"));

    private final JdbcTemplate jdbcTemplate;

    public StationPersistenceAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public StationData speichern(StationData station) {
        if (station.id() == null) {
            Long id = jdbcTemplate.queryForObject(
                    "INSERT INTO stations (name, capacity) VALUES (?, ?) RETURNING id",
                    Long.class, station.name(), station.kapazitaet());
            return new StationData(id, station.name(), station.kapazitaet());
        }
        jdbcTemplate.update("UPDATE stations SET name = ?, capacity = ? WHERE id = ?",
                station.name(), station.kapazitaet(), station.id());
        return station;
    }

    @Override
    public Optional<StationData> finden(long id) {
        return queryOne("SELECT id, name, capacity FROM stations WHERE id = ?", id);
    }

    @Override
    public Optional<StationData> findenZumSperren(long id) {
        return queryOne("SELECT id, name, capacity FROM stations WHERE id = ? FOR UPDATE", id);
    }

    @Override
    public List<StationData> alleFinden() {
        return jdbcTemplate.query("SELECT id, name, capacity FROM stations ORDER BY id", ROW_MAPPER);
    }

    private Optional<StationData> queryOne(String sql, long id) {
        return jdbcTemplate.query(sql, ROW_MAPPER, id).stream().findFirst();
    }
}
