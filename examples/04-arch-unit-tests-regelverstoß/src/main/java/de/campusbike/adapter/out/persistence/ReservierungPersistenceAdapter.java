package de.campusbike.adapter.out.persistence;

import de.campusbike.application.port.out.ReservierungPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public class ReservierungPersistenceAdapter implements ReservierungPort {
    private static final RowMapper<ReservierungData> ROW_MAPPER = (rs, rowNum) ->
            new ReservierungData(rs.getLong("id"), rs.getLong("customer_id"),
                    rs.getLong("bike_id"), rs.getTimestamp("expires_at").toInstant());

    private final JdbcTemplate jdbcTemplate;

    public ReservierungPersistenceAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public ReservierungData speichern(ReservierungData reservierung) {
        Long id = jdbcTemplate.queryForObject(
                "INSERT INTO bike_reservations (customer_id, bike_id, expires_at) "
                        + "VALUES (?, ?, ?) RETURNING id",
                Long.class, reservierung.kundenId(), reservierung.radId(),
                Timestamp.from(reservierung.laeuftAbAm()));
        return new ReservierungData(id, reservierung.kundenId(), reservierung.radId(),
                reservierung.laeuftAbAm());
    }

    @Override
    public Optional<ReservierungData> fuerRadFinden(long radId) {
        return jdbcTemplate.query("SELECT id, customer_id, bike_id, expires_at "
                        + "FROM bike_reservations WHERE bike_id = ?",
                ROW_MAPPER, radId).stream().findFirst();
    }

    @Override
    public List<ReservierungData> abgelaufeneFinden(Instant zeitpunkt) {
        return jdbcTemplate.query("SELECT id, customer_id, bike_id, expires_at "
                        + "FROM bike_reservations WHERE expires_at <= ? ORDER BY bike_id",
                ROW_MAPPER, Timestamp.from(zeitpunkt));
    }

    @Override
    public void loeschen(long radId) {
        jdbcTemplate.update("DELETE FROM bike_reservations WHERE bike_id = ?", radId);
    }
}
