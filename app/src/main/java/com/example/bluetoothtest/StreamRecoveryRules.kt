package com.example.bluetoothtest

import java.util.Locale

internal fun classicTargetMatches(
    deviceName: String?,
    deviceAddress: String,
    requestedTarget: String,
): Boolean = deviceName?.trim().equals(requestedTarget.trim(), ignoreCase = true) ||
    deviceAddress.equals(requestedTarget, ignoreCase = true)

internal fun debugTransportOverride(requested: String?): BluetoothTransportOption? = when (requested) {
    "classic" -> BluetoothTransportOption.CLASSIC_RFCOMM
    "ble" -> BluetoothTransportOption.BLE_L2CAP
    "gatt" -> BluetoothTransportOption.BLE_GATT
    else -> null
}

/**
 * Suffix for every visible-continuity line: when the first frame reached this surface, as the
 * startup time and its age at this report. A report that survives device log loss then still proves
 * and dates the first surface; nothing is printed before a frame reached the surface.
 */
internal fun continuityFirstSurfaceSuffix(snapshot: RenderedFrameContinuitySnapshot): String {
    val startupMs = snapshot.startupMs ?: return ""
    val agoMs = snapshot.firstFrameAgoMs ?: return ""
    if (snapshot.renderedFrames <= 0L) return ""
    return " | first surface %.1f ms after start, %.1f ms ago".format(Locale.US, startupMs, agoMs)
}

internal fun streamRouteSuppressionDeadline(existingDeadlineMs: Long?, requestedDeadlineMs: Long): Long =
    maxOf(existingDeadlineMs ?: 0L, requestedDeadlineMs)

private val UNEXPECTED_LOSS_RETRY_DELAYS_MS = longArrayOf(0L, 1_000L, 2_000L, 4_000L, 8_000L)

/**
 * Backoff before retrying the same authenticated route after an active stream was lost.
 * A direct viewer's only route is its source, so a fixed 8 s cooldown made recovery
 * exceed the 5 s target by construction; repeated failures still back off to 8 s.
 */
internal fun unexpectedLossRetryDelayMs(consecutiveFailures: Int): Long =
    UNEXPECTED_LOSS_RETRY_DELAYS_MS[(consecutiveFailures - 1).coerceIn(0, UNEXPECTED_LOSS_RETRY_DELAYS_MS.lastIndex)]

internal fun recoveryParentAfterRouteFailure(existing: ByteArray?, wasActive: Boolean, failedParent: ByteArray): ByteArray? =
    existing ?: failedParent.copyOf().takeIf { wasActive }

internal fun streamCapacityGenerationAdvanced(previous: Int, current: Int): Boolean =
    ((current - previous) and DiscoveryAnnouncement.SEQUENCE_GENERATION_MASK) in 1..63

internal fun streamCapacityWithdrawalNotice(routeCost: Int?): String = when (routeCost) {
    0 -> "No free connection slot on this source. Finding another route..."
    null -> "The parent stopped forwarding. Finding another route..."
    else -> "The relay connection became unstable. Finding another route..."
}

internal data class StreamReconnectTarget(
    val sourcePrefix: String,
    val streamToken: Int,
    val transport: BluetoothTransportOption,
) {
    fun matches(announcement: DiscoveryAnnouncement): Boolean =
        sourcePrefix == announcement.nodeIdPrefix.toHexKey() &&
            streamToken == announcement.streamToken &&
            transport == announcement.transportOption()

    companion object {
        fun from(peer: BleL2capPeer): StreamReconnectTarget = StreamReconnectTarget(
            peer.announcement.nodeIdPrefix.toHexKey(),
            peer.announcement.streamToken,
            peer.announcement.transportOption(),
        )
    }
}
