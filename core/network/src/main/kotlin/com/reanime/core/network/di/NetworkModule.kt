package com.reanime.core.network.di

import com.reanime.core.network.KtorNetworkClient
import com.reanime.core.network.NetworkClient
import com.reanime.core.network.createHttpClient
import io.ktor.client.HttpClient
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.dsl.onClose

/** Separate instances make ownership explicit and prevent future credential/context sharing. */
fun networkModule(userAgent: String): Module = module {
    single<HttpClient>(catalogueClientQualifier) {
        createHttpClient(userAgent)
    } onClose { it?.close() }
    single<HttpClient>(artworkClientQualifier) {
        createHttpClient(userAgent)
    } onClose { it?.close() }
    single<NetworkClient> { KtorNetworkClient(get(catalogueClientQualifier)) }
}
