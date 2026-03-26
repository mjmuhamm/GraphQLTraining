package com.example.graphqltraining

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.network.okHttpClient
import com.apollographql.apollo.network.ws.GraphQLWsProtocol
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

object GraphQLClient {
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    // Snowtooth Ski Resort Api Endpoints
    private const val BASE_URL = "https://snowtooth.moonhighway.com"
    private const val WS_URL = "wss://snowtooth.moonhighway.com"

    val apolloClient = ApolloClient.Builder()
        .serverUrl(BASE_URL)
        .webSocketServerUrl(WS_URL)
        .wsProtocol(GraphQLWsProtocol.Factory())
        .okHttpClient(okHttpClient)
        .build()
}