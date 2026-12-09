package com.example.bluetoothtest

import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.TimeUnit

/**
 * Experimental call-link pacing applies to socket transports only: a GATT call write already blocks
 * for its own transmission, so its backlog is visible in the app queue without a pacer.
 */
internal fun callLinkPaced(
    transport: BluetoothTransportOption,
    callLinkPacing: Boolean,
    linkPacing: Boolean,
    /** A Wi-Fi carrier is not paced: it has no Bluetooth airtime to conserve. */
    carrier: CarrierKind = CarrierKind.BLUETOOTH,
): Boolean = callLinkPacing && linkPacing && !carrier.isWifi && transport != BluetoothTransportOption.BLE_GATT

/**
 * Send-queue room reserved for call audio: 3 s of 20 ms packets. A large video frame blocks the
 * call writer for its whole air time; in calls-noloss-m31asus-51cc8028/0002 (GATT) audio waited up
 * to 646 ms behind one write while queued video was at most 57 ms old, so 33 slots sized for 500 ms
 * of audio plus video filled with audio alone. The overflow then dropped every queued video frame
 * and forced a keyframe, whose own long write repeated the cycle (8, 60 and 15 frames dropped within
 * 4.2 s; 104 such recoveries in the 46 no-loss calls of calls-noloss-*-51cc8028). Dropping video
 * cannot shorten the write the audio waits for.
 */
internal fun privateCallAudioHeadroomPackets(
    @Suppress("UNUSED_PARAMETER") carrier: CarrierKind = CarrierKind.BLUETOOTH,
): Int = 150

/** True when queued non-audio records already fill [videoCapacity] (audio is not counted). */
internal fun <T> privateCallVideoBudgetFull(queue: Collection<T>, videoCapacity: Int, isAudio: (T) -> Boolean): Boolean =
    queue.size >= videoCapacity && queue.count { !isAudio(it) } >= videoCapacity

/** The oldest queued audio record, if any (the call writer is the only remover besides overflow). */
internal fun <T> takePrivateCallAudio(
    queue: ArrayBlockingQueue<T>,
    isAudio: (T) -> Boolean,
): T? {
    val waitingAudio = queue.firstOrNull(isAudio) ?: return null
    return if (queue.remove(waitingAudio)) waitingAudio else null
}

internal fun <T> pollNextPrivateCallMedia(
    queue: ArrayBlockingQueue<T>,
    timeoutMs: Long,
    isAudio: (T) -> Boolean,
): T? {
    val waitingAudio = queue.firstOrNull(isAudio)
    return if (waitingAudio != null && queue.remove(waitingAudio)) {
        waitingAudio
    } else {
        queue.poll(timeoutMs, TimeUnit.MILLISECONDS)
    }
}
