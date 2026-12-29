package com.ohotech.trackora.trackora_api.registration.service;

public record PreparedOrganisationRegistration(

        String organisationName,

        String organisationSlug,

        String administratorFullName,

        String administratorEmail,

        String passwordHash

) {

    @Override
    public String toString() {
        return "PreparedOrganisationRegistration[" +
                "organisationName='" + organisationName + '\'' +
                ", organisationSlug='" + organisationSlug + '\'' +
                ", administratorFullName='" + administratorFullName + '\'' +
                ", administratorEmail='" + administratorEmail + '\'' +
                ", passwordHash=[REDACTED]" +
                ']';
    }
}