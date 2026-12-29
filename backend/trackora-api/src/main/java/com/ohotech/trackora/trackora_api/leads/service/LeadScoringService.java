package com.ohotech.trackora.trackora_api.leads.service;

import com.ohotech.trackora.trackora_api.leads.entity.Lead;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Set;

@Service
public class LeadScoringService {

    private static final Set<String> FREE_EMAIL_DOMAINS = Set.of(
            "gmail.com", "yahoo.com", "hotmail.com", "outlook.com"
    );

    public int computeScore(Lead lead) {
        int score = 10; // Base score for valid lead capture

        String email = lead.getEmail();
        if (email != null && email.contains("@")) {
            String domain = email.substring(email.indexOf('@') + 1).toLowerCase(Locale.ROOT);
            if (!FREE_EMAIL_DOMAINS.contains(domain)) {
                score += 20;
            }
        }

        if (lead.getPhone() != null && !lead.getPhone().isBlank()) {
            score += 20;
        }

        String plan = lead.getPlanInterest() != null ? lead.getPlanInterest().toLowerCase(Locale.ROOT) : "";
        if (plan.contains("5") || plan.contains("enterprise")) {
            score += 25;
        } else if (plan.contains("1")) {
            score += 15;
        }

        if ("CRITICAL".equalsIgnoreCase(lead.getPriority())) {
            score += 25;
        } else if ("HIGH".equalsIgnoreCase(lead.getPriority())) {
            score += 15;
        }

        if ("QUALIFIED".equalsIgnoreCase(lead.getStatus())
                || "PENDING_APPROVAL".equalsIgnoreCase(lead.getStatus())
                || "APPROVED".equalsIgnoreCase(lead.getStatus())) {
            score += 10;
        }

        return Math.min(100, score);
    }
}
