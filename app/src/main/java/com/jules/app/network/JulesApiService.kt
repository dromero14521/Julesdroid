package com.jules.app.network

import com.jules.app.network.model.*
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface JulesApiService {

    @GET("v1alpha/sources")
    suspend fun getSources(
        @Header("X-Goog-Api-Key") apiKey: String,
        @Query("pageSize") pageSize: Int = 50
    ): SourceList

    @POST("v1alpha/sessions")
    suspend fun createSession(
        @Header("X-Goog-Api-Key") apiKey: String,
        @Body request: CreateSessionRequest
    ): Session

    @GET("v1alpha/sessions")
    suspend fun getSessions(
        @Header("X-Goog-Api-Key") apiKey: String,
        @Query("pageSize") pageSize: Int = 100
    ): SessionList

    @GET("v1alpha/sessions/{sessionId}/activities")
    suspend fun getActivities(
        @Header("X-Goog-Api-Key") apiKey: String,
        @Path("sessionId") sessionId: String,
        @Query("pageSize") pageSize: Int = 100
    ): ActivityList

    @POST("v1alpha/sessions/{sessionId}:sendMessage")
    suspend fun sendMessage(
        @Header("X-Goog-Api-Key") apiKey: String,
        @Path("sessionId") sessionId: String,
        @Body request: SendMessageRequest
    ) // Response is empty

    @POST("v1alpha/sessions/{sessionId}:approvePlan")
    suspend fun approvePlan(
        @Header("X-Goog-Api-Key") apiKey: String,
        @Path("sessionId") sessionId: String
    ) // Response is empty
}