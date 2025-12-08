package com.cse489.landmarkapp

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

    // MUST end with a trailing slash /
    private const val BASE_URL = "https://labs.anontech.info/cse489/t3/"

    val api: LandmarkApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(LandmarkApi::class.java)
    }
}
