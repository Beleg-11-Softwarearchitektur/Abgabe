package de.campusbike.adapter.out.persistence;

import de.campusbike.application.port.out.KundePort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class KundePersistenceAdapter implements KundePort {
    private static final RowMapper<KundeData> ROW_MAPPER = (rs, rowNum) ->
            new KundeData(rs.getLong("id"), rs.getString("name"), rs.getInt("balance_cents"));

    private final JdbcTemplate jdbcTemplate;

    public KundePersistenceAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public KundeData speichern(KundeData kunde) {
        if (kunde.id() == null) {
            Long id = jdbcTemplate.queryForObject(
                    "INSERT INTO bike_customers (name, balance_cents) VALUES (?, ?) RETURNING id",
                    Long.class, kunde.name(), kunde.guthabenCent());
            return new KundeData(id, kunde.name(), kunde.guthabenCent());
        }
        jdbcTemplate.update("UPDATE bike_customers SET name = ?, balance_cents = ? WHERE id = ?",
                kunde.name(), kunde.guthabenCent(), kunde.id());
        return kunde;
    }

    @Override
    public Optional<KundeData> finden(long id) {
        return queryOne("SELECT id, name, balance_cents FROM bike_customers WHERE id = ?", id);
    }

    @Override
    public Optional<KundeData> findenZumSperren(long id) {
        return queryOne("SELECT id, name, balance_cents FROM bike_customers WHERE id = ? FOR UPDATE", id);
    }

    private Optional<KundeData> queryOne(String sql, long id) {
        return jdbcTemplate.query(sql, ROW_MAPPER, id).stream().findFirst();
    }
}
