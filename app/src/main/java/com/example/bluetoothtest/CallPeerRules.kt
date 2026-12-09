package com.example.bluetoothtest

internal fun shouldRevealPrivateCallRemotePreview(
    isCallScreen: Boolean,
    remoteVideoStarted: Boolean,
): Boolean = isCallScreen && remoteVideoStarted

internal const val PRIVATE_CALL_PEER_STALE_MS = 12_000L

internal fun privateCallPeerIsFresh(lastSeenMs: Long, nowMs: Long): Boolean =
    nowMs - lastSeenMs <= PRIVATE_CALL_PEER_STALE_MS

internal fun privateCallPeerWasRefreshed(observedAtMs: Long, selectedAtMs: Long): Boolean =
    observedAtMs >= selectedAtMs
