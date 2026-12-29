package com.ohotech.trackora.trackora_api;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("pgtest")
@EnabledIfEnvironmentVariable(named = "DB_PASSWORD", matches = ".+")
class TrackoraApiApplicationTests {

    @Test
    void contextLoads() {
    }
}
