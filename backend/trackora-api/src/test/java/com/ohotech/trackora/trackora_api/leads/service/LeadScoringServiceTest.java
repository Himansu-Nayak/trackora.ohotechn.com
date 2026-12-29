package com.ohotech.trackora.trackora_api.leads.service;

import com.ohotech.trackora.trackora_api.leads.entity.Lead;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LeadScoringServiceTest {

    private final LeadScoringService scoringService = new LeadScoringService();

    @Test
    void shouldScoreEnterpriseCorporateLeadHigherThanFreeEmailLead() {
        Lead enterprise = new Lead(
                "PRICING_INQUIRY", "Acme Corp", "Himansu", "cto@acmecorp.com",
                "+91-9800000000", "5-plus-1-year", "Need 100 seats", "QUALIFIED"
        );
        enterprise.setPriority("HIGH");

        Lead basic = new Lead(
                "CONTACT_FORM", "Personal", "Test", "user@gmail.com",
                null, null, "Just checking", "NEW"
        );

        int enterpriseScore = scoringService.computeScore(enterprise);
        int basicScore = scoringService.computeScore(basic);

        assertEquals(100, enterpriseScore);
        assertEquals(10, basicScore);
        assertTrue(enterpriseScore > basicScore);
    }
}
