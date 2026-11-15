package org.bavc.kpm.core.data.network.di

import io.ktor.client.HttpClient
import org.bavc.kpm.core.data.network.HttpClientFactory
import org.koin.dsl.module

val networkModule = module {
    single<HttpClient> {
        HttpClientFactory.create(get())
    }
}