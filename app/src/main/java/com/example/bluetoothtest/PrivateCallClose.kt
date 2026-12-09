package com.example.bluetoothtest

/**
 * How the hang-up/decline/cancel writer waits before closing its link. A socket write only reaches
 * the stack's queue: the fixed 400 ms close lost the HANG_UP and ~1.3 s of media behind a 542 ms
 * CoC peer queue (xpair2-s24m31-431d40dc/0002: S24 closed 0.43 s after "control end applied"; the
 * M31 saw "Call link lost: EOFException"). The peer closes only after reading the in-order HANG_UP,
 * so the writer waits for its reader to see that close, capped. GATT closes at once (its writes
 * complete per packet). DEBUG `test_call_close_wait_peer=false` is the fixed-400 ms control arm.
 */
internal data class PrivateCallCloseWait(val waitForPeer: Boolean, val maxMs: Long)

internal const val PRIVATE_CALL_PEER_CLOSE_WAIT_MS = 3_000L
internal const val PRIVATE_CALL_FIXED_CLOSE_DRAIN_MS = 400L

internal fun privateCallCloseWait(
    transport: BluetoothTransportOption,
    waitForPeer: Boolean,
    /** A Wi-Fi socket write does not wait for the peer's close: the fixed drain. */
    carrier: CarrierKind = CarrierKind.BLUETOOTH,
): PrivateCallCloseWait =
    when {
        carrier.isWifi -> PrivateCallCloseWait(waitForPeer = false, maxMs = PRIVATE_CALL_FIXED_CLOSE_DRAIN_MS)
        transport == BluetoothTransportOption.BLE_GATT -> PrivateCallCloseWait(waitForPeer = false, maxMs = 0L)
        waitForPeer -> PrivateCallCloseWait(waitForPeer = true, maxMs = PRIVATE_CALL_PEER_CLOSE_WAIT_MS)
        else -> PrivateCallCloseWait(waitForPeer = false, maxMs = PRIVATE_CALL_FIXED_CLOSE_DRAIN_MS)
    }

internal data class PrivateCallCloseOutcome(val peerClosed: Boolean, val waitedMs: Long)

/** Waits per [wait]; [reader] ends when the peer closes the link. Interruptible like the old sleep. */
internal fun awaitPrivateCallClose(
    reader: Thread?,
    wait: PrivateCallCloseWait,
    nowNs: () -> Long = System::nanoTime,
): PrivateCallCloseOutcome {
    if (wait.maxMs <= 0L) return PrivateCallCloseOutcome(peerClosed = false, waitedMs = 0L)
    val startedNs = nowNs()
    if (wait.waitForPeer && reader != null && reader !== Thread.currentThread()) {
        reader.join(wait.maxMs)
    } else {
        Thread.sleep(wait.maxMs)
    }
    val peerClosed = wait.waitForPeer && reader != null && !reader.isAlive
    return PrivateCallCloseOutcome(peerClosed, (nowNs() - startedNs) / 1_000_000L)
}
