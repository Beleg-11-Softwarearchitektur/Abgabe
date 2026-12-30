package de.campusbike.adapter.out.persistence;

import de.campusbike.application.port.out.AusleihePort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class AusleihePersistenceAdapter implements AusleihePort {
    private static final RowMapper<AusleiheData> ROW_MAPPER = (rs, rowNum) -> {
        int ende = rs.getInt("end_minute");
        Integer endMinute = rs.wasNull() ? null : ende;
        return new AusleiheData(rs.getLong("id"), rs.getLong("customer_id"),
                rs.getLong("bike_id"), rs.getInt("begin_minute"), endMinute, rs.getBoolean("active"));
    };

    private final JdbcTemplate jdbcTemplate;

    public AusleihePersistenceAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public AusleiheData speichern(AusleiheData ausleihe) {
        if (ausleihe.id() == null) {
            Long id = jdbcTemplate.queryForObject(
                    "INSERT INTO rentals (customer_id, bike_id, begin_minute, end_minute, active) "
                            + "VALUES (?, ?, ?, ?, ?) RETURNING id",
                    Long.class, ausleihe.kundenId(), ausleihe.radId(), ausleihe.beginn(),
                    ausleihe.ende(), ausleihe.aktiv());
            return new AusleiheData(id, ausleihe.kundenId(), ausleihe.radId(),
                    ausleihe.beginn(), ausleihe.ende(), ausleihe.aktiv());
        }
        jdbcTemplate.update("UPDATE rentals SET end_minute = ?, active = ? WHERE id = ?",
                ausleihe.ende(), ausleihe.aktiv(), ausleihe.id());
        return ausleihe;
    }

    @Override
    public Optional<AusleiheData> finden(long id) {
        return queryOne("SELECT id, customer_id, bike_id, begin_minute, end_minute, active "
                + "FROM rentals WHERE id = ?", id);
    }

    @Override
    public Optional<AusleiheData> findenZumSperren(long id) {
        return queryOne("SELECT id, customer_id, bike_id, begin_minute, end_minute, active "
                + "FROM rentals WHERE id = ? FOR UPDATE", id);
    }

    @Override
    public Optional<AusleiheData> aktiveAusleiheFuerRadFinden(long radId) {
        return jdbcTemplate.query("SELECT id, customer_id, bike_id, begin_minute, end_minute, active "
                        + "FROM rentals WHERE bike_id = ? AND active = TRUE",
                ROW_MAPPER, radId).stream().findFirst();
    }

    @Override
    public List<AusleiheData> alleFinden() {
        return jdbcTemplate.query("SELECT id, customer_id, bike_id, begin_minute, end_minute, active "
                + "FROM rentals ORDER BY id", ROW_MAPPER);
    }

    private Optional<AusleiheData> queryOne(String sql, long id) {
        return jdbcTemplate.query(sql, ROW_MAPPER, id).stream().findFirst();
    }
}
