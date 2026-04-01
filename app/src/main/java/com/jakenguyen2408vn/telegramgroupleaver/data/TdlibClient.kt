package com.jakenguyen2408vn.telegramgroupleaver.data

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.drinkless.tdlib.Client
import org.drinkless.tdlib.TdApi
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

class TdlibClient(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var client: Client? = null
    private val requestId = AtomicLong(1)
    private val pendingRequests = ConcurrentHashMap<Long, CompletableDeferred<TdApi.Object>>()

    val authStateChannel = Channel<TdApi.AuthorizationState>(Channel.CONFLATED)
    val errorChannel = Channel<String>(Channel.BUFFERED)

    private val updateHandler = Client.ResultHandler { obj ->
        scope.launch {
            when (obj) {
                is TdApi.UpdateAuthorizationState -> {
                    authStateChannel.trySend(obj.authorizationState)
                }
                is TdApi.Error -> {
                    Log.e(TAG, "TDLib error: ${obj.code} ${obj.message}")
                }
                else -> Unit
            }
        }
    }

    fun init(apiId: Int, apiHash: String) {
        Client.setLogVerbosityLevel(0)
        client = Client.create(updateHandler, null, null)
        send(TdApi.SetTdlibParameters().apply {
            this.apiId = apiId
            this.apiHash = apiHash
            databaseDirectory = context.filesDir.absolutePath + "/tdlib"
            useMessageDatabase = false
            useSecretChats = false
            systemLanguageCode = "en"
            deviceModel = "Android"
            applicationVersion = "1.0"
            enableStorageOptimizer = true
        })
    }

    suspend fun send(func: TdApi.Function<*>): TdApi.Object {
        val id = requestId.getAndIncrement()
        val deferred = CompletableDeferred<TdApi.Object>()
        pendingRequests[id] = deferred
        client?.send(func) { result ->
            pendingRequests.remove(id)?.complete(result)
        }
        return withTimeoutOrNull(30_000) { deferred.await() }
            ?: throw Exception("TDLib request timed out")
    }

    fun close() {
        client?.close()
        client = null
    }

    companion object {
        private const val TAG = "TdlibClient"

        init {
            try {
                System.loadLibrary("tdjni")
            } catch (e: UnsatisfiedLinkError) {
                Log.e(TAG, "Failed to load TDLib native library: ${e.message}")
            }
        }
    }
}
