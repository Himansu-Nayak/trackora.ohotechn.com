package com.ohotech.trackora.trackora_api.registration.util;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

public final class OrganisationSlugGenerator {

    private static final Pattern NON_ALPHANUMERIC =
            Pattern.compile("[^a-z0-9]+");

    private static final String FALLBACK_SLUG = "organisation";

    private OrganisationSlugGenerator() {
        // Utility class; prevent instantiation.
    }

    public static String generate(String organisationName) {

        Objects.requireNonNull(
                organisationName,
                "Organisation name must not be null."
        );

        if (organisationName.isBlank()) {
            throw new IllegalArgumentException(
                    "Organisation name must not be blank."
            );
        }

        String normalized = Normalizer.normalize(
                organisationName.strip().toLowerCase(Locale.ROOT),
                Normalizer.Form.NFKD
        );

        // Remove Unicode combining marks.
        normalized = normalized.replaceAll("\\p{M}+", "");

        // Replace punctuation and whitespace with a single hyphen.
        String slug = NON_ALPHANUMERIC
                .matcher(normalized)
                .replaceAll("-");

        // Remove leading and trailing hyphens.
        slug = slug.replaceAll("^-+|-+$", "");

        // Provide a predictable fallback for names without ASCII
        // letters or numbers.
        return slug.isEmpty() ? FALLBACK_SLUG : slug;
    }
}