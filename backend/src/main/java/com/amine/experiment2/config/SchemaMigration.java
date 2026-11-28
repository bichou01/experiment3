package com.amine.experiment2.config;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.jdbc.core.JdbcTemplate;

/** Additive, repeatable upgrade for the existing Experiment 2 database. */
@Component
public class SchemaMigration implements InitializingBean {
    private final JdbcTemplate jdbc;
    public SchemaMigration(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    @Override public void afterPropertiesSet() {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='products' AND column_name='image_url'", Integer.class);
        if (count != null && count == 0) jdbc.execute("ALTER TABLE products ADD COLUMN image_url VARCHAR(2048) NULL");
    }
}
