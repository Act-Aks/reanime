package com.reanime.core.network.di

import org.koin.core.qualifier.named

val artworkClientQualifier = named("reanime-artwork")

internal val catalogueClientQualifier = named("reanime-catalogue")
