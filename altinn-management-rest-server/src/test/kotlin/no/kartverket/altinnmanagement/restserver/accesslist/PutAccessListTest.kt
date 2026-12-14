package no.kartverket.altinnmanagement.restserver.accesslist

import io.ktor.client.request.header
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.ApplicationTestBuilder
import no.kartverket.altinnmanagement.client.http.HttpMethod
import no.kartverket.altinnmanagement.client.http.OutgoingHttpClient
import no.kartverket.altinnmanagement.client.http.OutgoingRequest
import no.kartverket.altinnmanagement.client.support.response
import no.kartverket.altinnmanagement.restserver.assertProblem
import no.kartverket.altinnmanagement.restserver.etagOf
import no.kartverket.altinnmanagement.restserver.problem.ErrorResponse
import no.kartverket.altinnmanagement.restserver.problem.FieldError
import no.kartverket.altinnmanagement.restserver.problem.ProblemType
import no.kartverket.altinnmanagement.restserver.problem.STALE_ETAG
import no.kartverket.altinnmanagement.restserver.problem.ValidationCode
import no.kartverket.altinnmanagement.restserver.testServer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PutAccessListTest {

    private val sent = mutableListOf<OutgoingRequest>()

    private val current = altinnList("acme-liste", "Gammel")

    private val currentETag = etagOf(accessList("acme-liste", "Gammel"))

    /** Altinn that has [list], or none when it is null, and answers a PUT with [putStatus]. */
    private fun altinn(list: String? = current, putStatus: Int = 200) = OutgoingHttpClient { request ->
        sent += request
        when {
            request.method == HttpMethod.PUT && putStatus == 200 -> response(200, "application/json", altinnList("acme-liste", "Ny"))
            request.method == HttpMethod.PUT -> response(putStatus, "application/json", "")
            list == null -> response(404, "application/json", """{"title":"Not Found","status":404}""")
            else -> response(200, "application/json", list)
        }
    }

    private val puts get() = sent.filter { it.method == HttpMethod.PUT }

    private suspend fun ApplicationTestBuilder.put(id: String, body: String, ifMatch: String? = currentETag) =
        client.put("/api/accesslists/$id") {
            contentType(ContentType.Application.Json)
            ifMatch?.let { header(HttpHeaders.IfMatch, it) }
            setBody(body)
        }

    @Test
    fun `changes the list in Altinn, only if Acme has it, and answers with it`() = testServer(altinn()) {
        val response = put("acme-liste", """{"accessListId":"acme-liste","name":"Ny"}""")

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(accessList("acme-liste", "Ny"), response.accessList())
        val (get, put) = sent
        assertEquals(HttpMethod.GET, get.method)
        assertEquals("$ALTINN_LISTS/acme-liste", get.url.toString())
        assertEquals(HttpMethod.PUT, put.method)
        assertEquals("$ALTINN_LISTS/acme-liste", put.url.toString())
        assertEquals("*", put.headers["If-Match"])
        assertEquals("""{"name":"Ny","description":""}""", put.body!!.decodeToString())
    }

    @Test
    fun `answers with the ETag of the list Altinn gives back`() = testServer(altinn()) {
        val response = put("acme-liste", """{"name":"Ny"}""")

        assertEquals(etagOf(response.accessList()), response.headers[HttpHeaders.ETag])
    }

    @Test
    fun `gives 404 when Acme has no list with the id, without writing to Altinn`() = testServer(altinn(list = null)) {
        put("acme-finnes-ikke", """{"name":"Ny"}""").assertProblem(accessListNotFound)

        assertTrue(puts.isEmpty(), "A list was put: $puts")
    }

    @Test
    fun `gives 404 when the list is deleted after the check, which Altinn does not create`() = testServer(altinn(putStatus = 412)) {
        put("acme-liste", """{"name":"Ny"}""").assertProblem(accessListNotFound)

        assertEquals("*", puts.single().headers["If-Match"])
    }

    @Test
    fun `gives 412 when the list has changed since its ETag, without writing to Altinn`() =
        testServer(altinn(list = current.replace("2026-11-21T08:00:00+00:00", "2026-12-01T09:00:00+00:00"))) {
            put("acme-liste", """{"name":"Ny"}""").assertProblem(
                ErrorResponse.of(ProblemType.PRECONDITION_FAILED, HttpStatusCode.PreconditionFailed, STALE_ETAG),
            )

            assertTrue(puts.isEmpty(), "A list was put: $puts")
        }

    @Test
    fun `gives 400 for an id with a colon or capital letters, without asking Altinn`() = testServer(altinn()) {
        for (id in listOf("acme:liste", "ACME-LISTE")) put(id, """{"name":"Ny"}""").assertProblem(invalidId("id"))

        assertTrue(sent.isEmpty(), "Altinn was called: $sent")
    }

    @Test
    fun `gives 400 when the name is missing or the body has another id, without asking Altinn`() = testServer(altinn()) {
        put("acme-liste", """{"accessListId":"acme-annen"}""").assertProblem(
            ErrorResponse.of(
                ProblemType.VALIDATION_ERROR,
                HttpStatusCode.BadRequest,
                errors = listOf(
                    FieldError("accessListId", ValidationCode.INVALID_FORMAT, "accessListId must be the id in the path"),
                    FieldError("name", ValidationCode.MISSING, "name is required"),
                ),
            ),
        )

        assertTrue(sent.isEmpty(), "Altinn was called: $sent")
    }
}
