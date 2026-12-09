package com.example.bluetoothtest

internal fun storeForwardSyncMessage(result: StoreForwardSyncResult): String {
    val received = result.opened.size
    val base = when (result.outcome) {
        StoreForwardSyncOutcome.COMPLETE -> "Messages exchanged"
        StoreForwardSyncOutcome.SUSPENDED_LOCAL, StoreForwardSyncOutcome.SUSPENDED_BY_PEER ->
            "Message exchange paused for a call; it resumes next time"
        else -> "Message exchange interrupted; it resumes next time"
    }
    return "$base (${result.chunksSent} chunks sent, ${result.chunksReceived} received, $received new)"
}

/** What a caller sees when the callee declined with BUSY (F14). */
internal const val BUSY_DECLINE_MESSAGE = "Busy: they are calling someone else or are in another call. Try again in a moment."

/** A stranger's call whose reveal showed a person on this phone's block list (review 2026-10-27, finding 2). */
internal const val BLOCKED_AFTER_REVEAL_MESSAGE = "Call ended: this is someone you blocked."

internal fun privateCallConnectionFailureMessage(
    transport: BluetoothTransportOption,
    detail: String,
    bondFree: Boolean = ClassicFeatures.current.bondFree,
): String = if (transport == BluetoothTransportOption.CLASSIC_RFCOMM) {
    if (bondFree) {
        "Classic call could not reach this phone ($detail). Both phones need Connect without pairing turned " +
            "on, and a phone this one has not met must be visible. Or switch both phones to BLE GATT."
    } else {
        "Classic call could not reach this phone ($detail). Pair the phones once, turn on Connect without " +
            "pairing (Settings > Features) on both phones, or switch both phones to BLE GATT."
    }
} else {
    "Call could not connect: ${plainCallConnectDetail(detail)}"
}

/**
 * The reason a BLE call setup failed, in words a user can act on. GATT status 133 (GATT_ERROR) after the 2M -> 1M retry is
 * what a phone that is restarting, busy in another call or just out of range gives; the raw detail stays in the log.
 */
internal fun plainCallConnectDetail(detail: String): String =
    if (Regex("""status[ =]?133\b""").containsMatchIn(detail)) {
        "their phone did not accept the Bluetooth connection. It may be in another call, restarting the app or " +
            "out of range. Try again in a moment."
    } else {
        detail
    }

/** An unresolved Classic peer explains itself; anything else keeps the transport's message. */
internal fun privateCallConnectionFailureMessage(
    transport: BluetoothTransportOption,
    error: Throwable,
    bondFree: Boolean = ClassicFeatures.current.bondFree,
): String = (error as? ClassicPeerUnresolvedException)?.message
    ?: privateCallConnectionFailureMessage(transport, error.message ?: error.javaClass.simpleName, bondFree)

/**
 * Second record of a call's end, logged from the UI thread after the call has been torn down.
 * The first one ("Private call ended: ...") is logged on the reader/writer thread in the same
 * millisecond as the burst of final reports; on ASUS (Android 11 logd) that window repeatedly lost
 * log lines from several threads at once (calls-noloss-m31asus-51cc8028/0007), although the end had
 * been handled. The text deliberately differs from the first record so it is never counted as a
 * second unexpected termination; the benchmark runner/scorer accept either as the same evidence.
 */
internal fun privateCallEndedUiEvidence(message: String): String =
    "BENCHMARK call ended_ui: message=$message"

/**
 * The first record of a call's end. DEBUG builds append ` | callId=<id>` (the same call ID as the `BENCHMARK call tx/rx`
 * lines), so a run with several calls binds each end to its call; the message itself stays the line's first field.
 */
internal fun privateCallEndedLine(message: String, callId: String?): String =
    "Private call ended: $message" + (callId?.let { " | callId=$it" } ?: "")

/** True once the call state reached ENDED (e.g. the peer's HANG_UP), before finish() has run. */
internal fun privateCallAlreadyEnded(phase: PrivateCallPhase?): Boolean = phase == PrivateCallPhase.ENDED
