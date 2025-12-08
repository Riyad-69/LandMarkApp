package com.cse489.landmarkapp

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.DELETE
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Field
import retrofit2.http.Part
import retrofit2.http.Query


interface LandmarkApi {

    // GET https://labs.anontech.info/cse489/t3/api.php
    @GET("api.php")
    fun getLandmarks(): Call<List<Landmark>>

    // DELETE https://labs.anontech.info/cse489/t3/api.php?id=ID
    @DELETE("api.php")
    fun deleteLandmark(@Query("id") id: Int): Call<Void>

    // POST https://labs.anontech.info/cse489/t3/api.php
    @Multipart
    @POST("api.php")
    fun createLandmark(
        @Part("title") title: RequestBody,
        @Part("lat") lat: RequestBody,
        @Part("lon") lon: RequestBody,
        @Part image: MultipartBody.Part? // optional for now
    ): Call<Void>

    // PUT https://labs.anontech.info/cse489/t3/api.php
    // x-www-form-urlencoded: id, title, lat, lon
    @FormUrlEncoded
    @PUT("api.php")
    fun updateLandmark(
        @Field("id") id: Int,
        @Field("title") title: String,
        @Field("lat") lat: String,
        @Field("lon") lon: String
        // image is optional, we skip it for now
    ): Call<Void>
}
