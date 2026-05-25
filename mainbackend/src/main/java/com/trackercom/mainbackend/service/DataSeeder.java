package com.trackercom.mainbackend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final BillingService billingService;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        repairAuthSessionTokenColumn();
        billingService.ensureDefaultPlans();
    }

    private void repairAuthSessionTokenColumn() {
        jdbcTemplate.execute("ALTER TABLE IF EXISTS auth_sessions ALTER COLUMN token TYPE text");
    }
}
