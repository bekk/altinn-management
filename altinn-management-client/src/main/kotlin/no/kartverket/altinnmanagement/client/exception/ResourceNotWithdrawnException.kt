package no.kartverket.altinnmanagement.client.exception

import no.kartverket.altinnmanagement.client.ResourceId

/** The resource is not withdrawn, so there is nothing to restore. Altinn was not changed. */
public class ResourceNotWithdrawnException internal constructor(
    public val resourceId: ResourceId,
    public val status: String?,
) : AltinnManagementException("The resource $resourceId is not withdrawn, its status is $status")
