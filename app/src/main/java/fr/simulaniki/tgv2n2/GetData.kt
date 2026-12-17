package fr.simulaniki.tgv2n2

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import java.net.ConnectException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException

object NetworkClient {
    val json =
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }

    val httpClient: HttpClient by lazy {
        HttpClient(Android) {
            install(ContentNegotiation) {
                json(json)
            }
            install(HttpTimeout) {
                connectTimeoutMillis = 3_000
                socketTimeoutMillis = 3_000
                requestTimeoutMillis = 5_000
            }
        }
    }
}

class GetLHData(
    rawUrl: String,
    private val client: HttpClient = NetworkClient.httpClient,
) {
    private val baseUrl: String = rawUrl.trim().trimEnd('/')

    suspend fun getData(): ApiResult<Root> {
        if (baseUrl.isBlank()) {
            return ApiResult(code = 400)
        }

        val endpoint = "$baseUrl/api/getAll"

        return try {
            val response = client.get(endpoint)
            when (response.status.value) {
                200 -> {
                    ApiResult(
                        code = 200,
                        data = response.body(),
                    )
                }

                429 -> {
                    ApiResult(
                        code = 429,
                        retryAfter = response.headers["Retry-After"]?.toLongOrNull(),
                    )
                }

                else -> {
                    ApiResult(
                        code = response.status.value,
                    )
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: ConnectTimeoutException) {
            Log.e("SERVER_REQUEST_EXPIRED", "Délai de connexion dépassé pour $endpoint.", e)
            ApiResult(code = 503)
        } catch (e: SocketTimeoutException) {
            Log.e("SERVER_SOCKET_TIMEOUT", "Délai de réponse dépassé pour $endpoint.", e)
            ApiResult(code = 504)
        } catch (e: UnknownHostException) {
            Log.e("UNKNOWN_HOST", "Hôte introuvable pour $endpoint.", e)
            ApiResult(code = 503)
        } catch (e: ConnectException) {
            Log.e("SERVER_REQUEST_FAILED", "Le serveur n'a pas pu être contacté ($endpoint).", e)
            ApiResult(code = 503)
        } catch (e: SSLHandshakeException) {
            Log.e("REQUEST_GOES_WILD", "Erreur SSL/TLS sur $endpoint.", e)
            Log.w(
                "REQUEST_SUGGESTION",
                "Si l'URL définie utilise HTTPS au lieu de HTTP, vérifiez le certificat ou le protocole.",
            )
            ApiResult(code = 525)
        } catch (e: Exception) {
            Log.e("NETWORK_UNEXPECTED_ERROR", "Erreur réseau ou de décodage sur $endpoint.", e)
            ApiResult(code = 500)
        }
    }
}
