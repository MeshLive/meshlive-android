package com.example.bluetoothtest

/**
 * F15: the dialogs an activity has shown, so an incoming call or the call screen is never left under one. Generic over
 * the dialog: [isShowing] and [dismiss] act on one, [onDismissed] installs the callback it runs when it closes.
 */
internal class ActivityDialogs<D : Any>(
    private val isShowing: (D) -> Boolean,
    private val dismiss: (D) -> Unit,
    private val onDismissed: (dialog: D, untrack: () -> Unit) -> Unit,
) {
    private val openDialogs = LinkedHashSet<D>()

    /** Tracks [dialog], just shown, until it is dismissed; returns it. */
    fun <T : D> track(dialog: T): T {
        openDialogs += dialog
        onDismissed(dialog) { openDialogs -= dialog }
        return dialog
    }

    /** Closes every tracked dialog that is still showing and forgets them all; returns the ones it closed. */
    fun dismissAll(): List<D> {
        val open = openDialogs.filter { isShowing(it) }
        openDialogs.clear()
        open.forEach { runCatching { dismiss(it) } }
        return open
    }
}
