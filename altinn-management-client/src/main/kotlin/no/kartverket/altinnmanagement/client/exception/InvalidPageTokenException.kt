package no.kartverket.altinnmanagement.client.exception

/** Altinn will not take the page token, since it cannot read it or the list has changed since it was given. */
public class InvalidPageTokenException internal constructor(
    statusCode: Int?,
    responseBody: String?,
) : AltinnManagementException("Altinn Resource Registry will not take the page token", statusCode, responseBody)
