package com.sushilchhetri.livewatchlist.data.util

import kotlin.coroutines.cancellation.CancellationException


internal inline fun <T> suspendRunCatching(block: () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (error: Exception) {
        Result.failure(error)
    }
