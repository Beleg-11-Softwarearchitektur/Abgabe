package de.campusbike.adapter.out.persistence;

import de.campusbike.application.port.out.RadPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class RadPersistenceAdapter implements RadPort {
    private static final RowMapper<RadData> ROW_MAPPER = (rs, rowNum) -> {
        long stationId = rs.getLong("station_id");
        return new RadData(rs.getLong("id"), rs.getString("number"), rs.getString("bike_state"),
                rs.wasNull() ? null : stationId);
    };

    private final JdbcTemplate jdbcTemplate;

    public RadPersistenceAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public RadData speichern(RadData rad) {
        if (rad.id() == null) {
            Long id = jdbcTemplate.queryForObject(
                    "INSERT INTO bikes (number, bike_state, station_id) VALUES (?, ?, ?) RETURNING id",
                    Long.class, rad.nummer(), rad.zustand(), rad.stationId());
            return new RadData(id, rad.nummer(), rad.zustand(), rad.stationId());
        }
        jdbcTemplate.update("UPDATE bikes SET number = ?, bike_state = ?, station_id = ? WHERE id = ?",
                rad.nummer(), rad.zustand(), rad.stationId(), rad.id());
        return rad;
    }

    @Override
    public Optional<RadData> finden(long id) {
        return queryOne("SELECT id, number, bike_state, station_id FROM bikes WHERE id = ?", id);
    }

    @Override
    public Optional<RadData> findenZumSperren(long id) {
        return queryOne("SELECT id, number, bike_state, station_id FROM bikes WHERE id = ? FOR UPDATE", id);
    }

    @Override
    public List<RadData> alleFinden(Long stationId, String zustand) {
        StringBuilder sql = new StringBuilder("SELECT id, number, bike_state, station_id FROM bikes WHERE 1 = 1");
        List<Object> parameters = new ArrayList<>();
        if (stationId != null) {
            sql.append(" AND station_id = ?");
            parameters.add(stationId);
        }
        if (zustand != null) {
            sql.append(" AND bike_state = ?");
            parameters.add(zustand);
        }
        sql.append(" ORDER BY id");
        return jdbcTemplate.query(sql.toString(), ROW_MAPPER, parameters.toArray());
    }

    @Override
    public int anStationZaehlen(long stationId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM bikes WHERE station_id = ?", Integer.class, stationId);
        return count == null ? 0 : count;
    }

    private Optional<RadData> queryOne(String sql, long id) {
        return jdbcTemplate.query(sql, ROW_MAPPER, id).stream().findFirst();
    }
}
