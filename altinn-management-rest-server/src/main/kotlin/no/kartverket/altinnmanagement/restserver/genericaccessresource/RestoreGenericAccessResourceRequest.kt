package no.kartverket.altinnmanagement.restserver.genericaccessresource

import io.ktor.openapi.JsonSchema
import kotlinx.serialization.Serializable

@Serializable
@JsonSchema.Required("delegable")
@JsonSchema.Description(
    "What a withdrawn GenericAccessResource gets back. Withdrawing made it not `delegable`, and Altinn keeps no record " +
        "of whether it was.",
)
data class RestoreGenericAccessResourceRequest(
    @JsonSchema.Description(
        "Required. If `true`, organisations can delegate the resource to others in Altinn. Altinn then needs the " +
            "resource's `delegationDescription` in `en`, `nb` and `nn`.",
    )
    @Serializable(with = StrictBooleanSerializer::class)
    val delegable: Boolean? = null,
)
