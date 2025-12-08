package com.cse489.landmarkapp

import retrofit2.Call
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Query

interface LandmarkApi {

    // GET all landmarks
    @GET("api.php")
    fun getLandmarks(): Call<List<Landmark>>

    // DELETE one landmark by id: DELETE /api.php?id=ID
    @DELETE("api.php")
    fun deleteLandmark(@Query("id") id: Int): Call<Void>
}
