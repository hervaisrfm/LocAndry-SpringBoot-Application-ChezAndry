package com.locandry.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseChecker implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseChecker(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("========================================");
        System.out.println("Vérification des tables dans la base de données :");
        System.out.println("========================================");
        
        String sql = "SELECT table_name FROM information_schema.tables WHERE table_schema = 'public' ORDER BY table_name";
        
        jdbcTemplate.query(sql, (rs, rowNum) -> rs.getString("table_name"))
            .forEach(table -> System.out.println("✓ Table : " + table));
        
        System.out.println("========================================");
    }
}