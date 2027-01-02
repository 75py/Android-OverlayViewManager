package com.nagopy.android.overlayviewmanager

import android.os.Build
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import com.nagopy.android.overlayviewmanager.internal.OverlayWindowManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSettings
import java.util.concurrent.atomic.AtomicReference

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [Build.VERSION_CODES.P], manifest = Config.NONE)
class OverlayViewStateMachineTest {
    @Test fun showFailure_keepsConfiguredAndRetainsOnlyFailureEnum() {
        val backend = RecordingBackend(addFailure = SecurityException("denied"))
        val overlay = overlay(backend)
        val result = overlay.show()
        assertFalse(result.isSuccess)
        assertEquals(OverlayFailure.PERMISSION_DENIED, result.failure)
        assertEquals(OverlayState.CONFIGURED, overlay.state)
        assertEquals(OverlayFailure.PERMISSION_DENIED, overlay.lastFailure)
        assertSame(backend.addFailure, result.cause)
    }

    @Test fun retryAfterFailedShow_isSynchronousAndAttachedOnlyAfterAddReturns() {
        val backend = RecordingBackend(addFailure = IllegalStateException("temporary"))
        val overlay = overlay(backend)
        overlay.show()
        backend.addFailure = null
        val retry = overlay.show()
        assertTrue(retry.isSuccess)
        assertTrue(retry.changed)
        assertEquals(2, backend.addCalls)
        assertEquals(OverlayState.ATTACHED, overlay.state)
        assertNull(overlay.lastFailure)
    }

    @Test fun showWithParentedViewFailsBeforeTheBackendIsCalled() {
        val backend = RecordingBackend()
        val view = View(RuntimeEnvironment.getApplication())
        val overlay = OverlayView.create(view, OverlayScope.ACTIVITY, backend, OverlaySpec())
        FrameLayout(view.context).addView(view)

        val result = overlay.show()

        assertEquals(OverlayFailure.ALREADY_HAS_PARENT, result.failure)
        assertEquals(OverlayState.CONFIGURED, overlay.state)
        assertEquals(OverlayFailure.ALREADY_HAS_PARENT, overlay.lastFailure)
        assertEquals(0, backend.addCalls)
    }

    @Test fun badTokenFromShowIsClassifiedWithoutAttaching() {
        val backend = RecordingBackend(addFailure = WindowManager.BadTokenException("bad token"))
        val overlay = overlay(backend)

        val result = overlay.show()

        assertEquals(OverlayFailure.INVALID_WINDOW_TOKEN, result.failure)
        assertSame(backend.addFailure, result.cause)
        assertEquals(OverlayState.CONFIGURED, overlay.state)
        assertEquals(OverlayFailure.INVALID_WINDOW_TOKEN, overlay.lastFailure)
    }

    @Test fun backendErrorPropagatesWithoutClassification() {
        val error = AssertionError("fatal")
        val backend = RecordingBackend(addFailure = error)
        val overlay = overlay(backend)

        assertSame(error, assertThrows(AssertionError::class.java) { overlay.show() })
        assertEquals(1, backend.addCalls)
        assertEquals(OverlayState.CONFIGURED, overlay.state)
        assertNull(overlay.lastFailure)
    }

    @Test fun failedUpdate_keepsLastAppliedSpecAndLayoutSnapshot() {
        val backend = RecordingBackend()
        val overlay = overlay(backend)
        overlay.show()
        val applied = overlay.spec
        backend.updateFailure = IllegalStateException("rejected")
        val result = overlay.update(applied.copy(x = 24, alpha = .5f))
        assertFalse(result.isSuccess)
        assertEquals(applied, overlay.spec)
        assertEquals(applied.x, backend.lastSuccessfulParams!!.x)
        assertEquals(applied.alpha, backend.lastSuccessfulParams!!.alpha, 0f)
    }

    @Test fun equalUpdatesAndRepeatedShowAreNoOps() {
        val backend = RecordingBackend()
        val overlay = overlay(backend)
        overlay.show()
        assertFalse(overlay.show().changed)
        assertFalse(overlay.update(overlay.spec).changed)
        assertEquals(1, backend.addCalls)
        assertEquals(0, backend.updateCalls)
    }

    @Test fun notAttachedHide_reconcilesSuccessfullyAndRetainsDiagnostic() {
        val backend = RecordingBackend(removeFailure = IllegalArgumentException("View not attached"))
        val overlay = overlay(backend)
        overlay.show()
        val result = overlay.hide()
        assertTrue(result.isSuccess)
        assertFalse(result.changed)
        assertEquals(OverlayState.CONFIGURED, overlay.state)
        assertEquals(OverlayFailure.NOT_ATTACHED, overlay.lastFailure)
        assertNull(result.failure)
    }

    @Test fun notAttachedUpdateReconcilesButReportsTheDiagnosticFailure() {
        val backend = RecordingBackend(updateFailure = IllegalArgumentException("View not attached"))
        val overlay = overlay(backend)
        overlay.show()
        assertTrue(privateField(overlay, "detachListener") != null)
        val result = overlay.update(overlay.spec.copy(x = 8))
        assertFalse(result.isSuccess)
        assertEquals(OverlayFailure.NOT_ATTACHED, result.failure)
        assertEquals(OverlayState.CONFIGURED, overlay.state)
        assertEquals(OverlayFailure.NOT_ATTACHED, overlay.lastFailure)
        assertNull(privateField(overlay, "detachListener"))
        assertTrue(overlay.show().isSuccess)
        assertTrue(privateField(overlay, "detachListener") != null)
    }

    @Test fun configuredHideAndDisposeRetainAnExistingDiagnostic() {
        val backend = RecordingBackend(addFailure = SecurityException("denied"))
        val overlay = overlay(backend)
        overlay.show()
        assertEquals(OverlayFailure.PERMISSION_DENIED, overlay.lastFailure)
        assertTrue(overlay.hide().isSuccess)
        assertEquals(OverlayFailure.PERMISSION_DENIED, overlay.lastFailure)
        assertTrue(overlay.dispose().isSuccess)
        assertEquals(OverlayState.DISPOSED, overlay.state)
        assertNull(privateField(overlay, "backend"))
        assertEquals(OverlayFailure.PERMISSION_DENIED, overlay.lastFailure)
        assertFalse(overlay.show().isSuccess)
        assertEquals(OverlayFailure.PERMISSION_DENIED, overlay.lastFailure)
    }

    @Test fun failedDisposeIsRetryableButSuccessfulDisposeReleasesView() {
        val backend = RecordingBackend(removeFailure = IllegalStateException("busy"))
        val overlay = overlay(backend)
        overlay.show()
        assertFalse(overlay.dispose().isSuccess)
        assertEquals(OverlayState.ATTACHED, overlay.state)
        backend.removeFailure = null
        assertTrue(overlay.dispose().isSuccess)
        assertEquals(OverlayState.DISPOSED, overlay.state)
        assertThrows(IllegalStateException::class.java) { overlay.view }
        assertEquals(overlay.spec, overlay.spec)
    }

    @Test fun notAttachedDisposeReconcilesAndReleasesOwnedReferences() {
        val backend = RecordingBackend(removeFailure = IllegalArgumentException("View not attached"))
        val overlay = overlay(backend)
        overlay.show()

        val result = overlay.dispose()

        assertTrue(result.isSuccess)
        assertFalse(result.changed)
        assertNull(result.failure)
        assertEquals(OverlayState.DISPOSED, overlay.state)
        assertEquals(OverlayFailure.NOT_ATTACHED, overlay.lastFailure)
        assertNull(privateField(overlay, "backend"))
        assertNull(privateField(overlay, "ownedView"))
        assertThrows(IllegalStateException::class.java) { overlay.view }
    }

    @Test fun backgroundMutationFailsBeforeCallingTheBackend() {
        val backend = RecordingBackend()
        val overlay = overlay(backend)
        val thrown = AtomicReference<Throwable?>()
        Thread { try { overlay.show() } catch (error: Throwable) { thrown.set(error) } }.apply { start(); join() }
        assertTrue(thrown.get() is IllegalStateException)
        assertEquals(0, backend.addCalls)
        assertEquals(OverlayState.CONFIGURED, overlay.state)
    }

    @Test fun applicationBrightnessIsAppliedUpdatedAndCleared() {
        ShadowSettings.setCanDrawOverlays(true)
        val backend = RecordingBackend()
        val overlay = OverlayView.create(
            View(RuntimeEnvironment.getApplication()), OverlayScope.APPLICATION, backend, OverlaySpec(screenBrightness = .4f),
        )

        assertTrue(overlay.show().isSuccess)
        assertEquals(.4f, backend.lastSuccessfulParams!!.screenBrightness, 0f)

        assertTrue(overlay.update(overlay.spec.copy(screenBrightness = 0f)).isSuccess)
        assertEquals(0f, backend.lastSuccessfulParams!!.screenBrightness, 0f)

        assertTrue(overlay.update(overlay.spec.copy(screenBrightness = null)).isSuccess)
        assertEquals(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE, backend.lastSuccessfulParams!!.screenBrightness, 0f)
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.M], manifest = Config.NONE)
    fun applicationPermissionPreflightPreventsAddAndAllowsRetryWhileActivityScopeWorksDenied() {
        val application = RuntimeEnvironment.getApplication()
        val applicationBackend = RecordingBackend()
        ShadowSettings.setCanDrawOverlays(false)
        val applicationOverlay = OverlayView.create(View(application), OverlayScope.APPLICATION, applicationBackend, OverlaySpec())

        assertEquals(OverlayFailure.PERMISSION_DENIED, applicationOverlay.show().failure)
        assertEquals(0, applicationBackend.addCalls)
        ShadowSettings.setCanDrawOverlays(true)
        assertTrue(applicationOverlay.show().isSuccess)
        assertEquals(1, applicationBackend.addCalls)

        ShadowSettings.setCanDrawOverlays(false)
        val activityBackend = RecordingBackend()
        val activityOverlay = OverlayView.create(View(application), OverlayScope.ACTIVITY, activityBackend, OverlaySpec())
        assertTrue(activityOverlay.show().isSuccess)
        assertEquals(1, activityBackend.addCalls)
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.M], manifest = Config.NONE)
    fun windowTypesAndFlagsUseOnlyAllowedApplicationAndActivityValuesAtApi23Boundary() {
        ShadowSettings.setCanDrawOverlays(true)
        val application = RuntimeEnvironment.getApplication()
        val applicationBackend = RecordingBackend()
        val applicationOverlay = OverlayView.create(View(application), OverlayScope.APPLICATION, applicationBackend, OverlaySpec())
        applicationOverlay.show()
        assertAllowedFlags(applicationBackend.lastSuccessfulParams!!, WindowManager.LayoutParams.TYPE_SYSTEM_ALERT, passThrough = true)
        applicationOverlay.update(applicationOverlay.spec.copy(touchMode = OverlayTouchMode.INTERACTIVE))
        assertAllowedFlags(applicationBackend.lastSuccessfulParams!!, WindowManager.LayoutParams.TYPE_SYSTEM_ALERT, passThrough = false)
        applicationOverlay.update(applicationOverlay.spec.copy(touchMode = OverlayTouchMode.DRAGGABLE))
        assertAllowedFlags(applicationBackend.lastSuccessfulParams!!, WindowManager.LayoutParams.TYPE_SYSTEM_ALERT, passThrough = false)

        val activityBackend = RecordingBackend()
        val activityOverlay = OverlayView.create(View(application), OverlayScope.ACTIVITY, activityBackend, OverlaySpec())
        activityOverlay.show()
        assertAllowedFlags(activityBackend.lastSuccessfulParams!!, WindowManager.LayoutParams.TYPE_APPLICATION, passThrough = true)
        activityOverlay.update(activityOverlay.spec.copy(touchMode = OverlayTouchMode.INTERACTIVE))
        assertAllowedFlags(activityBackend.lastSuccessfulParams!!, WindowManager.LayoutParams.TYPE_APPLICATION, passThrough = false)
        activityOverlay.update(activityOverlay.spec.copy(touchMode = OverlayTouchMode.DRAGGABLE))
        assertAllowedFlags(activityBackend.lastSuccessfulParams!!, WindowManager.LayoutParams.TYPE_APPLICATION, passThrough = false)
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.O], manifest = Config.NONE)
    fun applicationWindowTypeUsesApplicationOverlayFromApi26() {
        ShadowSettings.setCanDrawOverlays(true)
        val backend = RecordingBackend()
        val overlay = OverlayView.create(View(RuntimeEnvironment.getApplication()), OverlayScope.APPLICATION, backend, OverlaySpec())

        assertTrue(overlay.show().isSuccess)
        assertAllowedFlags(backend.lastSuccessfulParams!!, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, passThrough = true)
    }

    @Test fun updateAppliesEveryLayoutFieldAndViewOwnsTheClickListener() {
        val backend = RecordingBackend()
        val view = View(RuntimeEnvironment.getApplication())
        val overlay = OverlayView.create(view, OverlayScope.ACTIVITY, backend, OverlaySpec())
        overlay.show()
        var clicks = 0
        view.setOnClickListener { clicks++ }
        overlay.update(
            overlay.spec.copy(
                width = 240,
                height = 80,
                gravity = android.view.Gravity.BOTTOM,
                x = 12,
                y = 34,
                alpha = .7f,
                horizontalMargin = .2f,
                verticalMargin = .3f,
            ),
        )

        assertEquals(240, overlay.spec.width)
        assertEquals(240, backend.lastSuccessfulParams!!.width)
        assertEquals(80, backend.lastSuccessfulParams!!.height)
        assertEquals(12, backend.lastSuccessfulParams!!.x)
        assertEquals(34, backend.lastSuccessfulParams!!.y)
        assertEquals(.2f, backend.lastSuccessfulParams!!.horizontalMargin, 0f)
        assertEquals(.3f, backend.lastSuccessfulParams!!.verticalMargin, 0f)
        assertEquals(.7f, backend.lastSuccessfulParams!!.alpha, 0f)
        view.performClick()
        assertEquals(1, clicks)
    }

    @Test fun draggableSpecInstallsTheBridgeAndUpdatesOnlyAfterTheListenerRuns() {
        val backend = RecordingBackend()
        val view = View(RuntimeEnvironment.getApplication())
        val overlay = OverlayView.create(view, OverlayScope.ACTIVITY, backend, OverlaySpec(touchMode = OverlayTouchMode.DRAGGABLE))
        overlay.show()
        val slop = android.view.ViewConfiguration.get(view.context).scaledTouchSlop
        val down = android.view.MotionEvent.obtain(0, 0, android.view.MotionEvent.ACTION_DOWN, 12f, 20f, 0)
        view.dispatchTouchEvent(down)
        down.recycle()
        // The bridge installs immediately, but T06 gates the first backend call on touch slop.
        assertEquals(0, backend.updateCalls)
        val move = android.view.MotionEvent.obtain(0, 0, android.view.MotionEvent.ACTION_MOVE, 12f + slop + 10, 20f, 0)
        view.dispatchTouchEvent(move)
        move.recycle()
        assertEquals(1, backend.updateCalls)
        assertEquals(OverlayTouchMode.DRAGGABLE, overlay.spec.touchMode)
    }

    @Test fun failedDraggableUpdateKeepsThePriorEffectiveTouchState() {
        val backend = RecordingBackend()
        val view = View(RuntimeEnvironment.getApplication())
        val overlay = OverlayView.create(view, OverlayScope.ACTIVITY, backend, OverlaySpec(touchMode = OverlayTouchMode.INTERACTIVE))
        overlay.show()
        backend.updateFailure = IllegalStateException("rejected")
        assertFalse(overlay.update(overlay.spec.copy(touchMode = OverlayTouchMode.DRAGGABLE)).isSuccess)
        assertEquals(OverlayTouchMode.INTERACTIVE, overlay.spec.touchMode)
        val down = android.view.MotionEvent.obtain(0, 0, android.view.MotionEvent.ACTION_DOWN, 12f, 20f, 0)
        view.dispatchTouchEvent(down)
        down.recycle()
        assertEquals(1, backend.updateCalls)
    }

    @Test fun disposeReenteredFromHideRemovesOnceAndStaysDisposed() {
        val backend = RecordingBackend()
        val overlay = overlay(backend)
        overlay.show()
        var nested: OverlayResult? = null
        backend.onHide = { backend.onHide = null; nested = overlay.dispose() }

        val result = overlay.hide()

        assertEquals(1, backend.hideCalls)
        assertTrue(nested!!.isSuccess)
        assertEquals(OverlayState.DISPOSED, nested!!.state)
        assertTrue(result.isSuccess)
        assertEquals(OverlayState.DISPOSED, result.state)
        assertEquals(OverlayState.DISPOSED, overlay.state)
        assertNull(privateField(overlay, "ownedView"))
        assertThrows(IllegalStateException::class.java) { overlay.view }
    }

    @Test fun disposeReenteredFromDisposeRemovesOnceAndReleasesOnce() {
        val backend = RecordingBackend()
        var releases = 0
        val overlay = OverlayView.create(
            View(RuntimeEnvironment.getApplication()), OverlayScope.ACTIVITY, backend, OverlaySpec(),
            activityReleaseCallback = { releases++ },
        )
        overlay.show()
        backend.onHide = { backend.onHide = null; overlay.dispose() }

        val result = overlay.dispose()

        assertTrue(result.isSuccess)
        assertEquals(1, backend.hideCalls)
        assertEquals(1, releases)
        assertEquals(OverlayState.DISPOSED, overlay.state)
    }

    @Test fun hideReenteredFromDisposeDoesNotRemoveAgain() {
        val backend = RecordingBackend()
        val overlay = overlay(backend)
        overlay.show()
        backend.onHide = { backend.onHide = null; overlay.hide() }

        val result = overlay.dispose()

        assertTrue(result.isSuccess)
        assertEquals(1, backend.hideCalls)
        assertEquals(OverlayState.DISPOSED, overlay.state)
    }

    @Test fun hideReenteredFromHideDoesNotRemoveAgain() {
        val backend = RecordingBackend()
        val overlay = overlay(backend)
        overlay.show()
        backend.onHide = { backend.onHide = null; overlay.hide() }

        val result = overlay.hide()

        assertTrue(result.isSuccess)
        assertEquals(1, backend.hideCalls)
        assertEquals(OverlayState.CONFIGURED, overlay.state)
    }

    @Test fun removalFailureAfterAReenteredDisposeIsReportedWithoutReopeningTheHandle() {
        val failure = IllegalStateException("busy")
        val backend = RecordingBackend(removeFailure = failure)
        val overlay = overlay(backend)
        overlay.show()
        backend.onHide = { backend.onHide = null; overlay.dispose() }

        val result = overlay.hide()

        assertEquals(OverlayFailure.WINDOW_MANAGER_REJECTED, result.failure)
        assertSame(failure, result.cause)
        assertEquals(OverlayState.DISPOSED, result.state)
        assertEquals(OverlayState.DISPOSED, overlay.state)
        assertEquals(OverlayFailure.WINDOW_MANAGER_REJECTED, overlay.lastFailure)
    }

    @Test fun notAttachedAfterAReenteredDisposeStaysDisposed() {
        val backend = RecordingBackend(removeFailure = IllegalArgumentException("View not attached"))
        val overlay = overlay(backend)
        overlay.show()
        backend.onHide = { backend.onHide = null; overlay.dispose() }

        val result = overlay.hide()

        assertTrue(result.isSuccess)
        assertEquals(OverlayState.DISPOSED, overlay.state)
        assertEquals(OverlayFailure.NOT_ATTACHED, overlay.lastFailure)
    }

    @Test fun failedHideWithoutReentryStaysAttachedAndCanBeRetried() {
        val backend = RecordingBackend(removeFailure = IllegalStateException("busy"))
        val overlay = overlay(backend)
        overlay.show()

        assertFalse(overlay.hide().isSuccess)
        assertEquals(OverlayState.ATTACHED, overlay.state)

        backend.removeFailure = null
        assertTrue(overlay.hide().isSuccess)
        assertEquals(2, backend.hideCalls)
        assertEquals(OverlayState.CONFIGURED, overlay.state)
    }

    @Test fun hostTouchListenerSetAfterInteractiveCreationSurvivesShowAndPositionUpdate() {
        val backend = RecordingBackend()
        val view = View(RuntimeEnvironment.getApplication())
        val overlay = OverlayView.create(view, OverlayScope.ACTIVITY, backend, OverlaySpec(touchMode = OverlayTouchMode.INTERACTIVE))
        var touches = 0
        view.setOnTouchListener { _, _ -> touches++; false }

        overlay.show()
        touch(view)
        overlay.update(overlay.spec.copy(x = 8))
        touch(view)

        assertEquals(2, touches)
    }

    @Test fun hostTouchListenerSetBeforeCreationSurvivesEveryNonDragOperation() {
        val backend = RecordingBackend()
        val view = View(RuntimeEnvironment.getApplication())
        var touches = 0
        view.setOnTouchListener { _, _ -> touches++; false }
        val overlay = OverlayView.create(view, OverlayScope.ACTIVITY, backend, OverlaySpec(touchMode = OverlayTouchMode.INTERACTIVE))

        touch(view)
        overlay.show()
        touch(view)
        overlay.update(overlay.spec.copy(x = 8))
        touch(view)
        overlay.update(overlay.spec.copy(touchMode = OverlayTouchMode.PASS_THROUGH))
        touch(view)
        overlay.hide()
        touch(view)
        overlay.update(overlay.spec.copy(x = 16))
        touch(view)
        overlay.dispose()
        touch(view)

        assertEquals(7, touches)
    }

    @Test fun hostTouchListenerSetAfterLeavingDraggableSurvivesLaterOperations() {
        val backend = RecordingBackend()
        val view = View(RuntimeEnvironment.getApplication())
        val overlay = OverlayView.create(view, OverlayScope.ACTIVITY, backend, OverlaySpec(touchMode = OverlayTouchMode.DRAGGABLE))
        overlay.show()
        overlay.update(overlay.spec.copy(touchMode = OverlayTouchMode.INTERACTIVE))
        var touches = 0
        view.setOnTouchListener { _, _ -> touches++; false }

        overlay.update(overlay.spec.copy(x = 8))
        touch(view)
        overlay.dispose()
        touch(view)

        assertEquals(2, touches)
    }

    @Test fun leavingDraggableRemovesTheLibraryListener() {
        val backend = RecordingBackend()
        val view = View(RuntimeEnvironment.getApplication())
        val overlay = OverlayView.create(view, OverlayScope.ACTIVITY, backend, OverlaySpec(touchMode = OverlayTouchMode.DRAGGABLE))
        overlay.show()
        overlay.update(overlay.spec.copy(touchMode = OverlayTouchMode.INTERACTIVE))
        val updates = backend.updateCalls

        dragPastSlop(view)

        assertEquals(updates, backend.updateCalls)
    }

    @Test fun disposeRemovesTheLibraryListener() {
        val backend = RecordingBackend()
        val view = View(RuntimeEnvironment.getApplication())
        val overlay = OverlayView.create(view, OverlayScope.ACTIVITY, backend, OverlaySpec(touchMode = OverlayTouchMode.DRAGGABLE))
        overlay.show()
        overlay.dispose()

        dragPastSlop(view)

        assertEquals(0, backend.updateCalls)
    }

    @Test fun updateBeforeShowReplacesThePendingConfigurationWithoutABackendCall() {
        val backend = RecordingBackend()
        val overlay = overlay(backend)
        assertFalse(overlay.update(overlay.spec).changed)

        assertTrue(overlay.update(overlay.spec.copy(x = 24)).changed)
        assertEquals(0, backend.updateCalls)

        overlay.show()
        assertEquals(24, backend.lastSuccessfulParams!!.x)
    }

    @Test fun allowOutsideBoundsAddsTheLayoutFlags() {
        val backend = RecordingBackend()
        val overlay = overlay(backend)
        overlay.show()
        val flags = WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
            WindowManager.LayoutParams.FLAG_LAYOUT_INSET_DECOR or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        assertEquals(0, backend.lastSuccessfulParams!!.flags and flags)

        overlay.update(overlay.spec.copy(allowOutsideBounds = true))

        assertEquals(flags, backend.lastSuccessfulParams!!.flags and flags)
    }

    @Test fun illegalArgumentWithoutTheNotAttachedMessageKeepsTheOverlayAttached() {
        val backend = RecordingBackend(updateFailure = IllegalArgumentException("bad size"))
        val overlay = overlay(backend)
        overlay.show()

        assertEquals(OverlayFailure.WINDOW_MANAGER_REJECTED, overlay.update(overlay.spec.copy(x = 8)).failure)
        assertEquals(OverlayState.ATTACHED, overlay.state)
    }

    @Test fun hideAndDisposeReportWhetherTheyChangedTheHandle() {
        val overlay = overlay(RecordingBackend())
        assertFalse(overlay.hide().changed)
        overlay.show()
        assertTrue(overlay.hide().changed)
        overlay.show()
        assertTrue(overlay.dispose().changed)
        assertFalse(overlay.dispose().changed)

        assertTrue(overlay(RecordingBackend()).dispose().changed)
    }

    @Test fun everyMainThreadMemberRejectsABackgroundThread() {
        val overlay = overlay(RecordingBackend())
        overlay.show()
        val spec = overlay.spec
        mapOf<String, () -> Unit>(
            "view" to { overlay.view },
            "spec" to { overlay.spec },
            "update" to { overlay.update(spec.copy(x = 8)) },
            "hide" to { overlay.hide() },
            "dispose" to { overlay.dispose() },
        ).forEach { (name, call) ->
            val thrown = AtomicReference<Throwable?>()
            Thread { try { call() } catch (error: Throwable) { thrown.set(error) } }.apply { start(); join() }
            assertTrue(name, thrown.get() is IllegalStateException)
        }
        assertEquals(spec, overlay.spec)
        assertEquals(OverlayState.ATTACHED, overlay.state)
    }

    private fun touch(view: View) {
        val down = android.view.MotionEvent.obtain(0, 0, android.view.MotionEvent.ACTION_DOWN, 1f, 1f, 0)
        view.dispatchTouchEvent(down)
        down.recycle()
    }

    private fun dragPastSlop(view: View) {
        touch(view)
        val slop = android.view.ViewConfiguration.get(view.context).scaledTouchSlop
        val move = android.view.MotionEvent.obtain(0, 0, android.view.MotionEvent.ACTION_MOVE, 1f + slop + 10, 1f, 0)
        view.dispatchTouchEvent(move)
        move.recycle()
    }

    private fun overlay(backend: RecordingBackend, spec: OverlaySpec = OverlaySpec()): OverlayView<View> = OverlayView.create(
        View(RuntimeEnvironment.getApplication()), OverlayScope.ACTIVITY, backend, spec,
    )

    private fun assertAllowedFlags(params: WindowManager.LayoutParams, type: Int, passThrough: Boolean) {
        assertEquals(type, params.type)
        val expectedFlags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            if (passThrough) WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE else 0
        assertEquals(expectedFlags, params.flags)
        assertFalse(params.type == WindowManager.LayoutParams.TYPE_SYSTEM_ERROR)
        assertFalse(params.type == WindowManager.LayoutParams.TYPE_SYSTEM_OVERLAY)
    }

    private fun privateField(instance: Any, name: String): Any? = instance.javaClass.getDeclaredField(name).let {
        it.isAccessible = true
        it.get(instance)
    }

    private class RecordingBackend(
        var addFailure: Throwable? = null,
        var updateFailure: Throwable? = null,
        var removeFailure: Throwable? = null,
    ) : OverlayWindowManager() {
        var addCalls = 0
        var updateCalls = 0
        var hideCalls = 0
        /** Stands in for a host detach callback running inside `removeViewImmediate`. */
        var onHide: (() -> Unit)? = null
        var lastSuccessfulParams: WindowManager.LayoutParams? = null
        override fun show(view: View, params: WindowManager.LayoutParams) { addCalls++; addFailure?.let { throw it }; lastSuccessfulParams = WindowManager.LayoutParams().also { it.copyFrom(params) } }
        override fun update(view: View, params: WindowManager.LayoutParams) { updateCalls++; updateFailure?.let { throw it }; lastSuccessfulParams = WindowManager.LayoutParams().also { it.copyFrom(params) } }
        override fun hide(view: View) { hideCalls++; onHide?.invoke(); removeFailure?.let { throw it } }
    }
}
