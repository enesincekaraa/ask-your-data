package dev.enes.askyourdata;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class AskYourDataApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void shouldConnectToAskYourDataDatabase(
            @Autowired JdbcClient jdbcClient
    ) {
        String databaseName = jdbcClient
                .sql("SELECT current_database()")
                .query(String.class)
                .single();

        assertEquals("ask_your_data", databaseName);
    }

    @Test
    void shouldUseUtf8DatabaseEncoding(
            @Autowired JdbcClient jdbcClient
    ) {
        String encoding = jdbcClient
                .sql("SELECT current_setting('server_encoding')")
                .query(String.class)
                .single();

        assertEquals("UTF8", encoding);
    }
}