package dev.enes.askyourdata.config;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.cfg.SchemaToolingSettings;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
class DatabaseConfigTest {

    @Test
    void shouldConfigureHibernateToValidateSchema(
            @Autowired EntityManagerFactory entityManagerFactory
            ){
        Object ddlAuto = entityManagerFactory.getProperties().get(SchemaToolingSettings.HBM2DDL_AUTO);

        assertEquals("validate",ddlAuto);
    }

}