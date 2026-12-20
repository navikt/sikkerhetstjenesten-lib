package no.nav.sikkerhetstjenesten.felles.rest

import org.slf4j.LoggerFactory
import org.springframework.http.HttpRequest
import org.springframework.http.client.ClientHttpRequestExecution
import org.springframework.http.client.ClientHttpRequestInterceptor
import org.springframework.http.client.ClientHttpResponse
import kotlin.time.TimeSource.Monotonic

class RequestTimingInterceptor(private val backend: String) : ClientHttpRequestInterceptor {

   private val log = LoggerFactory.getLogger(javaClass)

   override fun intercept(req: HttpRequest, body: ByteArray, exec: ClientHttpRequestExecution): ClientHttpResponse {
       val start = Monotonic.markNow()
       return runCatching {
           exec.execute(req, body)
       }.onSuccess {
           log.info("{}-kall {} metode {} svarte med {} etter {}ms",
               backend, req.uri.rawPath, req.method, it.statusCode.value(), start.elapsedNow().inWholeMilliseconds)
       }.onFailure {
           log.info("{}-kall {} metode {} feilet etter {}ms",
               backend, req.uri.rawPath, req.method, start.elapsedNow().inWholeMilliseconds)
       }.getOrThrow()
   }
}