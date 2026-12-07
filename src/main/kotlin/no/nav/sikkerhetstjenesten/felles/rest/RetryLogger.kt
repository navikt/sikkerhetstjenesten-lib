package no.nav.sikkerhetstjenesten.felles.rest

import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.slf4j.LoggerFactory.getLogger
import org.springframework.context.event.EventListener
import org.springframework.resilience.retry.MethodRetryEvent
import org.springframework.stereotype.Component
import java.util.function.Supplier

@Aspect
@Component
class RetryLogger {

    private val log = getLogger(javaClass)

    @EventListener
    fun onFailure(event: MethodRetryEvent) {
        if (!event.isRetryAborted) {
            FAILURE_COUNT.set(FAILURE_COUNT.get()!! + 1)
        }
        else {
            log.info(("${event.method.name} gir opp etter ${FAILURE_COUNT.get()} forsøk."))
        }
    }

    @Around("@annotation(org.springframework.resilience.annotation.Retryable)")
    @Throws(Throwable::class)
    fun trackSuccessAfterFailures(pjp: ProceedingJoinPoint): Any? {
        FAILURE_COUNT.set(0)
        try {
            val result = pjp.proceed()
            val failures: Int = FAILURE_COUNT.get()!!
            if (failures > 0) {
                log.info(("${pjp.signature.name} var vellykket etter $failures feil."))
            }
            return result
        } finally {
            FAILURE_COUNT.remove()
        }
    }

    companion object {
        private val FAILURE_COUNT: ThreadLocal<Int?> = ThreadLocal.withInitial(Supplier { 0 })
    }
}
