package com.example.acips.data.remote

import com.example.acips.data.remote.dto.ChatRequest
import com.example.acips.data.remote.dto.ChatResponse
import com.example.acips.data.remote.dto.MisDocumentosResponse
import com.example.acips.data.remote.dto.MisTramitesVirtualesResponse
import com.example.acips.data.remote.dto.SyncUserResponse
import com.example.acips.data.remote.dto.ValidarDocumentoRequest
import com.example.acips.data.remote.dto.ValidarDocumentoResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.POST

interface AcipsApiService {

    @POST("api/v1/chat")
    suspend fun chat(@Body request: ChatRequest): ChatResponse

    @POST("api/v1/validar-documento")
    suspend fun validarDocumento(@Body request: ValidarDocumentoRequest): ValidarDocumentoResponse

    @POST("api/v1/prevalidar-documento")
    suspend fun prevalidarDocumento(@Body request: ValidarDocumentoRequest): ValidarDocumentoResponse

    @POST("api/v1/confirmar-documento")
    suspend fun confirmarDocumento(@Body request: ValidarDocumentoRequest): ValidarDocumentoResponse

    @GET("api/v1/health")
    suspend fun health(): Map<String, String>

    @GET("api/v1/auth/me")
    suspend fun syncUser(): SyncUserResponse

    @GET("api/v1/mis-documentos")
    suspend fun misDocumentos(): MisDocumentosResponse

    @DELETE("api/v1/mis-documentos/{validacionId}")
    suspend fun eliminarDocumento(@Path("validacionId") validacionId: String): Map<String, Any>

    @GET("api/v1/tramites-virtuales/mis-solicitudes")
    suspend fun misTramitesVirtuales(): MisTramitesVirtualesResponse
}
