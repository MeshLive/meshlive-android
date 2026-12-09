package com.example.bluetoothtest

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * F15: every dialog the activity shows is closed when a call rings or the call screen opens, and a dialog the person
 * already closed is not touched again.
 */
class ActivityDialogsTest {
    private class FakeDialog {
        var showing = true
        var dismissals = 0
        var failsToDismiss = false
        var onDismiss: (() -> Unit)? = null

        fun dismiss() {
            dismissals++
            if (failsToDismiss) throw IllegalStateException("window already gone")
            if (showing) {
                showing = false
                onDismiss?.invoke()
            }
        }
    }

    private val dialogs = ActivityDialogs<FakeDialog>(
        isShowing = { it.showing },
        dismiss = { it.dismiss() },
        onDismissed = { dialog, untrack -> dialog.onDismiss = untrack },
    )

    @Test
    fun aRingingCallClosesEveryDialogStillOnScreen() {
        val question = FakeDialog()
        val shown = dialogs.track(question)
        val settings = dialogs.track(FakeDialog())

        assertSame("the shown dialog is handed back to its caller", question, shown)
        assertEquals(listOf(question, settings), dialogs.dismissAll())
        assertFalse(question.showing)
        assertFalse(settings.showing)
        assertEquals("a second call finds nothing left to close", emptyList<FakeDialog>(), dialogs.dismissAll())
    }

    @Test
    fun aDialogThePersonClosedIsNoLongerTracked() {
        val answered = dialogs.track(FakeDialog())
        val open = dialogs.track(FakeDialog())

        answered.dismiss()

        assertEquals(listOf(open), dialogs.dismissAll())
        assertEquals("the closed dialog is not dismissed twice", 1, answered.dismissals)
    }

    @Test
    fun aDialogNoLongerShowingIsForgottenWithoutBeingDismissed() {
        val hidden = dialogs.track(FakeDialog())
        hidden.showing = false

        assertEquals(emptyList<FakeDialog>(), dialogs.dismissAll())
        assertEquals(0, hidden.dismissals)
        hidden.showing = true
        assertEquals("forgotten once dismiss-all ran", emptyList<FakeDialog>(), dialogs.dismissAll())
    }

    @Test
    fun oneDialogThatFailsToCloseDoesNotKeepTheOthersOpen() {
        val broken = dialogs.track(FakeDialog().apply { failsToDismiss = true })
        val healthy = dialogs.track(FakeDialog())

        assertEquals(listOf(broken, healthy), dialogs.dismissAll())
        assertFalse(healthy.showing)
        assertTrue(broken.showing)
        assertEquals("the failed one is not retried later", emptyList<FakeDialog>(), dialogs.dismissAll())
    }
}
