package com.sushilchhetri.livewatchlist.data.remote.stream

import android.util.Log
import com.sushilchhetri.livewatchlist.data.MarketConfig
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.io.IOException
import javax.inject.Inject

interface MarketStreamDataSource {
    fun stream(symbols: List<String>): Flow<StreamEvent>
}

class BinanceStreamDataSource @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val parser: BinanceStreamParser,
    private val backoffPolicy: BackoffPolicy,
    private val config: MarketConfig,
) : MarketStreamDataSource {

    override fun stream(symbols: List<String>): Flow<StreamEvent> = flow {
        val url = buildUrl(symbols)
        var attempt = 0
        emit(StreamEvent.Connecting)

        while (true) {
            try {
                connectOnce(url).collect { event ->
                    if (event == StreamEvent.Connected) attempt = 0
                    emit(event)
                    Log.d("find_error", "stream:=====> 1.  ${event}")
                }
            } catch (networkError: IOException) {
            }
            attempt++
            Log.d("find_error", "stream: ${attempt}")
            val delayMillis = backoffPolicy.delayFor(attempt)
            emit(StreamEvent.Reconnecting(attempt, delayMillis))
            delay(delayMillis)
        }
    }

    private fun connectOnce(url: String): Flow<StreamEvent> = callbackFlow {
        val listener = object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                trySend(StreamEvent.Connected)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                parser.parse(text)?.let { trySend(StreamEvent.Tick(it)) }
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(NORMAL_CLOSURE, null)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                close(IOException("Stream closed by server ($code)"))
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                close(t as? IOException ?: IOException(t))
            }
        }

        val socket = okHttpClient.newWebSocket(Request.Builder().url(url).build(), listener)
        awaitClose { socket.close(NORMAL_CLOSURE, null) }
    }
        .buffer(capacity = TICK_BUFFER, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    private fun buildUrl(symbols: List<String>): String {
        val streams = symbols.joinToString(separator = "/") { symbol ->
            val lower = symbol.lowercase()
            "$lower@${BinanceStreamParser.STREAM_AGG_TRADE}/$lower@${BinanceStreamParser.STREAM_MINI_TICKER}"
        }
//        Log.d("find_error", "buildUrl: ${streams} //// ${symbols}")
        return "${config.streamBaseUrl}?streams=$streams"
    }

    private companion object {
        const val NORMAL_CLOSURE = 1000
        const val TICK_BUFFER = 512
    }
}
