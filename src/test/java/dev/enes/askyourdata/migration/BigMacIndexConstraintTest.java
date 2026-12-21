package dev.enes.askyourdata.migration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.postgresql.util.PSQLException;
import org.postgresql.util.ServerErrorMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class BigMacIndexConstraintTest {

    private static final String MARKET_CODE = "XAA";

    private static final LocalDate OBSERVATION_DATE =
            LocalDate.of(2025, 1, 1);

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    BigMacIndexConstraintTest(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @BeforeEach
    void setUp() {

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
                    ?, ?, 'Test Market', ?,
                    ?, 1, ?,
                    0, 0, 0, 0, 0
                )
                """;

        int insertedRows = jdbcTemplate.update(
                sql,
                MARKET_CODE,
                OBSERVATION_DATE,
                "USD",
                new BigDecimal("5.00"),
                new BigDecimal("5.00")
        );

        assertEquals(1, insertedRows);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "-0.01"})
    void shouldRejectInvalidLocalPrice(String price) {

        String sql = """
                UPDATE big_mac_index
                SET local_price = ?
                WHERE market_code = ?
                  AND observation_date = ?
                """;

        assertCheckViolation(
                sql,
                new BigDecimal(price),
                "chk_big_mac_index_local_price"
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "-0.01"})
    void shouldRejectInvalidExchangeRate(String exchangeRate) {

        String sql = """
                UPDATE big_mac_index
                SET local_per_usd = ?
                WHERE market_code = ?
                  AND observation_date = ?
                """;

        assertCheckViolation(
                sql,
                new BigDecimal(exchangeRate),
                "chk_big_mac_index_local_per_usd"
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "-0.01"})
    void shouldRejectInvalidDollarPrice(String price) {

        String sql = """
                UPDATE big_mac_index
                SET price_usd = ?
                WHERE market_code = ?
                  AND observation_date = ?
                """;

        assertCheckViolation(
                sql,
                new BigDecimal(price),
                "chk_big_mac_index_price_usd"
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"tur", "TR", "T12"})
    void shouldRejectInvalidMarketCode(String marketCode) {

        String sql = """
                UPDATE big_mac_index
                SET market_code = ?
                WHERE market_code = ?
                  AND observation_date = ?
                """;

        assertCheckViolation(
                sql,
                marketCode,
                "chk_big_mac_index_market_code"
        );
    }

    private void assertCheckViolation(
            String sql,
            Object invalidValue,
            String expectedConstraint
    ) {

        DataIntegrityViolationException exception =
                assertThrows(
                        DataIntegrityViolationException.class,
                        () -> jdbcTemplate.update(
                                sql,
                                invalidValue,
                                MARKET_CODE,
                                OBSERVATION_DATE
                        )
                );

        PSQLException postgresException = assertInstanceOf(
                PSQLException.class,
                exception.getMostSpecificCause()
        );

        assertEquals(
                "23514",
                postgresException.getSQLState()
        );

        ServerErrorMessage serverError =
                postgresException.getServerErrorMessage();

        assertNotNull(serverError);

        assertEquals(
                expectedConstraint,
                serverError.getConstraint()
        );
    }
}