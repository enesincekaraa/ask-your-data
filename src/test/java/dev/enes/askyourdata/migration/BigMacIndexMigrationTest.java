package dev.enes.askyourdata.migration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class BigMacIndexMigrationTest {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    BigMacIndexMigrationTest(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Test
    void shouldAllowSameMarketOnDifferentDates() {

        LocalDate firstDate = LocalDate.of(2025, 1, 1);
        LocalDate secondDate = LocalDate.of(2025, 7, 1);

        int firstInsert = insertObservation(
                "XAA",
                firstDate,
                new BigDecimal("5.00")
        );

        int secondInsert = insertObservation(
                "XAA",
                secondDate,
                new BigDecimal("6.00")
        );

        assertEquals(1, firstInsert);
        assertEquals(1, secondInsert);
    }

    @Test
    void shouldAllowDifferentMarketsOnSameDate() {

        LocalDate observationDate = LocalDate.of(2025, 1, 1);

        int firstInsert = insertObservation(
                "XAA",
                observationDate,
                new BigDecimal("5.00")
        );

        int secondInsert = insertObservation(
                "XBB",
                observationDate,
                new BigDecimal("7.00")
        );

        assertEquals(1, firstInsert);
        assertEquals(1, secondInsert);
    }

    @Test
    void shouldRejectDuplicateMarketAndObservationDate() {

        LocalDate observationDate = LocalDate.of(2025, 1, 1);

        insertObservation(
                "XAA",
                observationDate,
                new BigDecimal("5.00")
        );

        assertThrows(
                DuplicateKeyException.class,
                () -> insertObservation(
                        "XAA",
                        observationDate,
                        new BigDecimal("8.00")
                )
        );
    }

    private int insertObservation(
            String marketCode,
            LocalDate observationDate,
            BigDecimal price
    ) {

        String sql = """
                INSERT INTO big_mac_index (
                    market_code,
                    observation_date,
                    market_name,
                    currency_code,
                    local_price,
                    local_per_usd,
                    price_usd,
                    index_vs_usd,
                    index_vs_eur,
                    index_vs_gbp,
                    index_vs_jpy,
                    index_vs_cny
                )
                VALUES (
                    ?, ?, 'Test Market', 'USD',
                    ?, 1, ?,
                    0, 0, 0, 0, 0
                )
                """;

        return jdbcTemplate.update(
                sql,
                marketCode,
                observationDate,
                price,
                price
        );
    }
}