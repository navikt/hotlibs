package no.nav.hjelpemidler.http

import io.github.oshai.kotlinlogging.coroutines.withLoggingContextAsync
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMessage
import io.ktor.http.HttpMessageBuilder
import no.nav.hjelpemidler.configuration.NaisEnvironmentVariable
import org.slf4j.MDC
import java.util.UUID

@Suppress("ConstPropertyName")
object CorrelationHeaders {
    const val NavCallIdKey = "Nav-Call-Id"
    internal const val NavCallIdKeyAlternative = "Nav-CallId"
    const val NavConsumerId = "Nav-Consumer-Id"
}

@Suppress("ConstPropertyName")
object MDCKeys {
    const val CallId = "callId"
    const val CorrelationId = "correlationId"
}

fun currentCallId(): String = MDC.get(MDCKeys.CallId) ?: UUID.randomUUID().toString()
fun currentCorrelationId(): String = MDC.get(MDCKeys.CorrelationId) ?: UUID.randomUUID().toString()

fun HttpMessageBuilder.navCallId(value: String) {
    header(CorrelationHeaders.NavCallIdKey, value)
    header(CorrelationHeaders.NavCallIdKeyAlternative, value)
}

fun HttpMessageBuilder.navConsumerId(value: String = NaisEnvironmentVariable.NAIS_APP_NAME) {
    header(CorrelationHeaders.NavConsumerId, value)
}

fun HttpMessageBuilder.navCorrelationId(value: String) {
    header(HttpHeaders.XCorrelationId, value)
}

fun HttpMessage.navCallId(): String? =
    headers[CorrelationHeaders.NavCallIdKey] ?: headers[CorrelationHeaders.NavCallIdKeyAlternative]
fun HttpMessage.navConsumerId(): String? =
    headers[CorrelationHeaders.NavConsumerId]
fun HttpMessage.navCorrelationId(): String? =
    headers[HttpHeaders.XCorrelationId]

fun HttpMessageBuilder.correlationId(value: String = currentCorrelationId()): String {
    navCallId(value)
    navConsumerId()
    navCorrelationId(value)
    return value
}

suspend fun <T> withCorrelationId(
    vararg pair: Pair<String, String?>,
    body: suspend () -> T,
): T = withLoggingContextAsync(
    *pair,
    MDCKeys.CallId to currentCallId(),
    MDCKeys.CorrelationId to currentCorrelationId(),
    body = body
)
