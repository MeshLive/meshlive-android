package com.example.bluetoothtest

import java.io.IOException

internal fun canStartOutgoingPrivateCall(
    running: Boolean,
    state: PrivateCallState?,
    callRunning: Boolean,
): Boolean = running && state == null && !callRunning

/** Pure gate for the one bounded 1M call-setup retry (adaptive PHY memory). */
internal fun adaptivePhySetupRetryEligible(
    enabled: Boolean,
    running: Boolean,
    le: Boolean,
    direct: Boolean,
    firstOnTwoM: Boolean,
    elapsedMs: Long,
): Boolean = enabled && running && le && direct && firstOnTwoM && elapsedMs in 0..AdaptivePhyMemory.EARLY_LOSS_MS

/**
 * The guarded first 2M attempt is stalled: [stallGuardMs] (0 = guard off) passed since the link opened
 * without hop authentication. Hop authentication on a healthy fresh link takes 0.1-0.3 s.
 */
internal fun adaptivePhySetupStalled(stallGuardMs: Long, authenticated: Boolean, sinceOpenMs: Long): Boolean =
    stallGuardMs > 0L && !authenticated && sinceOpenMs >= stallGuardMs

/**
 * AP7 F2 (`test_stall_slow_auth_ms`, Experimental, 0 = off): a hop authentication that finished on 2M no sooner than
 * [thresholdMs] after the link opened is a setup stall even though it succeeded. Only the guarded first 2M attempt passes
 * a non-zero threshold; the 1M retry and the no-guard control arm never take it.
 */
internal fun slowAuthStall(thresholdMs: Long, hopAuthMs: Long, onTwoM: Boolean): Boolean =
    thresholdMs > 0L && onTwoM && hopAuthMs >= thresholdMs

/** A fresh advertisement is the same call peer (same node prefix and route cost) for the 1M retry. */
internal fun matchesRediscoveredPeer(prefix: ByteArray, routeCost: Int, announcement: DiscoveryAnnouncement): Boolean =
    announcement.routeCost == routeCost && announcement.nodeIdPrefix.contentEquals(prefix)

/**
 * The 1M retry rescans only for a direct offer (route cost 0): its advertiser is the callee itself, so
 * the node prefix names the hop and the end-to-end handshake verifies it. A relayed offer's advertiser
 * is a relay that carries the far callee's prefix; any other relay at the same cost advertises the
 * same announcement, so a rescan could silently swap the requested parent. It keeps the original relay.
 */
internal fun adaptivePhyRetryRediscovers(guardOn: Boolean, routeCost: Int): Boolean = guardOn && routeCost == 0

/** The guarded first 2M attempt was closed before its hop authentication finished. */
internal class CallSetupStalledException(message: String, cause: Throwable? = null) : IOException(message, cause)

/** The answerer kept the link open and never finished the hop handshake ([CallSetupDeadlines.HOP_AUTH_MS]). */
internal class CallHandshakeTimeoutException(message: String, cause: Throwable? = null) : IOException(message, cause)

/** The answerer closed the link before the hop handshake finished (for example a refused old-style handshake). */
internal class CallHandshakeClosedException(message: String, cause: Throwable? = null) : IOException(message, cause)

/**
 * Who owns a guarded setup attempt: the setup thread when hop authentication finishes (or the attempt
 * ends) first, the stall guard when its deadline claims the still-pending attempt first. Exactly one
 * side wins, so a handshake completing just after the deadline is either kept whole or closed and
 * retried, never both, and an attempt that already ended is never logged as stalled.
 */
internal class CallSetupStallState {
    private val state = java.util.concurrent.atomic.AtomicInteger(PENDING)

    /** Hop authentication finished; false when the guard already closed the link. */
    fun authenticated(): Boolean = state.compareAndSet(PENDING, AUTHENTICATED) || state.get() == AUTHENTICATED

    /** The setup thread left establish (success or failure) without authentication. */
    fun ended() {
        state.compareAndSet(PENDING, ENDED)
    }

    /** The guard deadline passed: true only when the attempt was still pending (the guard closes it). */
    fun claimStall(): Boolean = state.compareAndSet(PENDING, STALLED)

    /** The hop-handshake deadline of an unguarded attempt passed: true only when it was still pending. */
    fun claimTimeout(): Boolean = state.compareAndSet(PENDING, TIMED_OUT)

    val stalled: Boolean get() = state.get() == STALLED

    val timedOut: Boolean get() = state.get() == TIMED_OUT

    /** Neither authenticated nor claimed by a guard nor ended: the hop handshake is still open (or just failed). */
    val pending: Boolean get() = state.get() == PENDING

    private companion object {
        const val PENDING = 0
        const val AUTHENTICATED = 1
        const val STALLED = 2
        const val ENDED = 3
        const val TIMED_OUT = 4
    }
}

/** The link ran on 2M: confirmed by the stack, or 2M was requested and no other PHY was ever reported. */
internal fun linkWasTwoM(phySummary: String, requestedTwoM: Boolean): Boolean =
    "TX 2M" in phySummary ||
        (requestedTwoM && "TX 1M" !in phySummary && "Coded" !in phySummary)

/**
 * When a call link stopped making progress: the earlier of the last received record and the last
 * writer flush that returned (a dead link stops both; a one-way stall stops one), never after [nowNs].
 */
internal fun callLinkStalledAtNs(lastReadNs: Long, lastSendNs: Long, nowNs: Long): Long {
    val known = listOf(lastReadNs, lastSendNs).filter { it > 0 }
    return (known.minOrNull() ?: nowNs).coerceAtMost(nowNs)
}

/** Early-loss window start: when the call became ACTIVE, or authentication while it has not. */
internal fun callEarlyLossWindowStartNs(authenticatedAtNs: Long, activeAtNs: Long): Long =
    if (activeAtNs > 0) activeAtNs else authenticatedAtNs
