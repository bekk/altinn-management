package no.kartverket.altinnmanagement.client.exception

/** Altinn does not know the organisation number it was sent. */
public class UnknownOrganisationException internal constructor(
    statusCode: Int?,
    responseBody: String?,
) : AltinnManagementException("Altinn Resource Registry does not know the organisation", statusCode, responseBody)
