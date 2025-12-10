package com.financia.mobile.data.api

import retrofit2.http.*

interface ApiService {
    @GET("test")
    suspend fun test(): String
}
