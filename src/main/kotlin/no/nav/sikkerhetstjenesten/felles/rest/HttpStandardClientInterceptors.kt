package no.nav.sikkerhetstjenesten.felles.rest


import org.springframework.beans.factory.ObjectProvider
import org.springframework.http.client.ClientHttpRequestInterceptor
import org.springframework.stereotype.Component
import org.zalando.logbook.spring.LogbookClientHttpRequestInterceptor

@Component
class HttpStandardClientInterceptors(private val logbook: ObjectProvider<LogbookClientHttpRequestInterceptor>) {
    fun configure(interceptors: MutableList<ClientHttpRequestInterceptor>) {
        logbook.ifAvailable { interceptors.add(it) }
    }
}