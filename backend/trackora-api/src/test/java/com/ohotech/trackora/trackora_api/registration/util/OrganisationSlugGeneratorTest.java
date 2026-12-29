package com.ohotech.trackora.trackora_api.registration.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrganisationSlugGeneratorTest {

    @Test
    void generatesSlugFromOrganisationName() {
        assertEquals(
                "ohotech-enterprise",
                OrganisationSlugGenerator.generate("OHOTECH Enterprise")
        );
    }

    @Test
    void replacesSpecialCharactersWithHyphens() {
        assertEquals(
                "kamal-infra-renewable-energy",
                OrganisationSlugGenerator.generate(
                        "Kamal Infra & Renewable Energy"
                )
        );
    }

    @Test
    void normalizesAccentedCharacters() {
        assertEquals(
                "cafe-solutions",
                OrganisationSlugGenerator.generate("Café Solutions")
        );
    }

    @Test
    void removesRepeatedSeparators() {
        assertEquals(
                "ohotech-enterprise",
                OrganisationSlugGenerator.generate(
                        "  OHOTECH   ---  Enterprise  "
                )
        );
    }

    @Test
    void returnsFallbackForNamesWithoutAsciiCharacters() {
        assertEquals(
                "organisation",
                OrganisationSlugGenerator.generate("મહાવીર ટ્રસ્ટ")
        );
    }

    @Test
    void rejectsBlankOrganisationName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> OrganisationSlugGenerator.generate("   ")
        );
    }

    @Test
    void rejectsNullOrganisationName() {
        assertThrows(
                NullPointerException.class,
                () -> OrganisationSlugGenerator.generate(null)
        );
    }
}