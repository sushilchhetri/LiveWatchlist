package com.sushilchhetri.livewatchlist.domain.model

sealed interface ConnectionStatus {
    data object Connecting : ConnectionStatus
    data object Live : ConnectionStatus
    data class Reconnecting(val attempt: Int, val retryInMillis: Long) : ConnectionStatus
    data object Offline : ConnectionStatus
}
