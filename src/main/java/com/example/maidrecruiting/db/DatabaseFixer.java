package com.example.maidrecruiting.db;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseFixer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseFixer.class);

    private final JdbcTemplate jdbc;

    public DatabaseFixer(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        try {
            String udt = jdbc.queryForObject(
                    "select data_type from information_schema.columns where table_name='notifications' and column_name='type'",
                    String.class);
            String dataType = jdbc.queryForObject(
                    "select data_type from information_schema.columns where table_name='notifications' and column_name='type'",
                    String.class);
            String udtName = jdbc.queryForObject(
                    "select udt_name from information_schema.columns where table_name='notifications' and column_name='type'",
                    String.class);

            log.info("[DatabaseFixer] notifications.type data_type={} udt_name={}", dataType, udtName);

            if (dataType != null && (dataType.equalsIgnoreCase("USER-DEFINED") || (udtName != null && !udtName.toLowerCase().startsWith("varchar")))) {
                log.info("[DatabaseFixer] Converting notifications.type from enum ({}) to varchar...", udtName);
                jdbc.execute("ALTER TABLE notifications ALTER COLUMN type TYPE varchar USING type::text;");
                jdbc.execute("ALTER TABLE notifications ALTER COLUMN type SET NOT NULL;");
                log.info("[DatabaseFixer] Conversion done.");

                // Re-check
                String afterType = jdbc.queryForObject(
                        "select data_type from information_schema.columns where table_name='notifications' and column_name='type'",
                        String.class);
                String afterUdt = jdbc.queryForObject(
                        "select udt_name from information_schema.columns where table_name='notifications' and column_name='type'",
                        String.class);
                log.info("[DatabaseFixer] After conversion notifications.type data_type={} udt_name={}", afterType, afterUdt);
            } else {
                log.info("[DatabaseFixer] notifications.type already varchar (data_type={} udt_name={})", dataType, udtName);
            }
        } catch (Exception ex) {
            System.err.println("[DatabaseFixer] Error checking/updating notifications.type: " + ex.getMessage());
        }
    }
}