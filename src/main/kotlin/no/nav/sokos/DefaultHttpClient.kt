package no.nav.sokos

import io.ktor.client.HttpClient
import io.ktor.client.engine.apache5.Apache5
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.jackson3.jackson
import org.apache.hc.client5.http.impl.routing.SystemDefaultRoutePlanner
import tools.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES
import tools.jackson.databind.ObjectMapper
import tools.jackson.databind.cfg.DateTimeFeature
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinModule
import java.net.ProxySelector

fun JsonMapper.Builder.customConfig(): JsonMapper.Builder = apply {
    addModule(KotlinModule.Builder().build())
    configure(FAIL_ON_UNKNOWN_PROPERTIES, false)
    configure(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS, false)
}

val jsonMapper: ObjectMapper = JsonMapper.builder().customConfig().build()

val defaultHttpClient = HttpClient(Apache5) {
    install(ContentNegotiation){
        jackson {
            customConfig()
        }
    }
    install(HttpRequestRetry){
        retryOnException(maxRetries = 5)
        delayMillis { retry -> retry * 500L }
    }
    engine { customizeClient { setRoutePlanner(SystemDefaultRoutePlanner(ProxySelector.getDefault())) } }
}

