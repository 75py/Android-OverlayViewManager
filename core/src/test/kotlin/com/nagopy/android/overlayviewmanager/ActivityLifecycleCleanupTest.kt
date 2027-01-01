/*
 * Copyright 2026 75py
 * Licensed under the Apache License, Version 2.0 (the "License");
 */
package com.nagopy.android.overlayviewmanager

import android.app.Activity
import android.os.Build
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import com.nagopy.android.overlayviewmanager.internal.ActivityOverlayRegistry
import com.nagopy.android.overlayviewmanager.internal.OverlayWindowManager
import com.nagopy.android.overlayviewmanager.internal.PassThroughOpacityRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Robolectric
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSettings
import java.lang.reflect.Field

/**
 * Covers the T08 Activity destruction terminal path (`OverlayViewManager.onActivityDestroyed` via
 * a single process-wide `ActivityLifecycleCallbacks`) and the reference-release audit of
 * `OverlayWindowManager.activityInstances`. Acceptance is the deterministic structural assertions
 * below, per the FROZEN T08 CONTRACT F3 -- registry/instance-map membership, cleared handle
 * references, and the classified diagnostic -- rather than a GC/WeakReference observation, which
 * this suite intentionally omits: Robolectric's own `ActivityController`/shadow activity thread
 * retains additional bookkeeping references to the Activity that this library does not own or
 * control, so a GC-based pass/fail signal would reflect Robolectric's internals rather than this
 * library's cleanup correctness (documented as a known limitation in PR_BODY_T08.md).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [Build.VERSION_CODES.P], manifest = Config.NONE)
class ActivityLifecycleCleanupTest {

    @Before fun setUp() {
        ShadowSettings.setCanDrawOverlays(true)
        clearActivityOverlayRegistry()
        PassThroughOpacityRegistry.resetForTests()
    }

    @After fun tearDown() {
        managerInstanceField().set(null, null)
        clearActivityOverlayRegistry()
        PassThroughOpacityRegistry.resetForTests()
    }

    @Test fun forcedDisposalOfAttachedHandleRemovesExactlyOnceAndClearsEveryReference() {
        val application = RuntimeEnvironment.getApplication()
        OverlayViewManager.init(application)
        val controller = Robolectric.buildActivity(Activity::class.java).create().start().resume()
        val activity = controller.get()
        val backend = RecordingBackend()
        OverlayWindowManager.setActivityInstance(activity, backend)
        val handle = OverlayViewManager.getInstance().newOverlayView(View(activity), activity)

        assertTrue(handle.show().isSuccess)
        assertEquals(OverlayState.ATTACHED, handle.state)
        assertTrue(activityOverlayRegistryContains(activity))
        assertTrue(activityInstancesContains(activity))

        controller.pause().stop().destroy()

        assertEquals(1, backend.hideCalls)
        assertEquals(OverlayState.DISPOSED, handle.state)
        assertNull(handle.lastFailure)
        assertFalse(activityOverlayRegistryContains(activity))
        assertFalse(activityInstancesContains(activity))
        assertNull(privateField(handle, "ownedView"))
        assertNull(privateField(handle, "backend"))
        assertNull(privateField(handle, "detachListener"))
        assertNull(privateField(handle, "onActivityRelease"))
        assertThrows(IllegalStateException::class.java) { handle.view }

        // A repeated forced-disposal callback, a later show(), and a later dispose() are all no-ops
        // that must not call the backend again.
        handle.disposeForActivityDestruction()
        handle.show()
        handle.dispose()
        assertEquals(1, backend.hideCalls)
    }

    @Test fun forcedDisposalOfConfiguredHandleDisposesWithoutABackendCall() {
        val application = RuntimeEnvironment.getApplication()
        OverlayViewManager.init(application)
        val controller = Robolectric.buildActivity(Activity::class.java).create().start().resume()
        val activity = controller.get()
        val backend = RecordingBackend()
        OverlayWindowManager.setActivityInstance(activity, backend)
        val handle = OverlayViewManager.getInstance().newOverlayView(View(activity), activity)
        assertEquals(OverlayState.CONFIGURED, handle.state)

        controller.pause().stop().destroy()

        assertEquals(0, backend.hideCalls)
        assertEquals(OverlayState.DISPOSED, handle.state)
        assertNull(handle.lastFailure)
        assertFalse(activityOverlayRegistryContains(activity))
    }

    @Test fun forcedDisposalClassifiesAFailedRemovalReleasesEveryReferenceAndDoesNotRetainTheException() {
        val application = RuntimeEnvironment.getApplication()
        OverlayViewManager.init(application)
        val controller = Robolectric.buildActivity(Activity::class.java).create().start().resume()
        val activity = controller.get()
        val backend = RecordingBackend(hideFailure = WindowManager.BadTokenException("bad token"))
        OverlayWindowManager.setActivityInstance(activity, backend)
        val handle = OverlayViewManager.getInstance().newOverlayView(View(activity), activity)
        assertTrue(handle.show().isSuccess)

        controller.pause().stop().destroy()

        assertEquals(1, backend.hideCalls)
        assertEquals(OverlayState.DISPOSED, handle.state)
        assertEquals(OverlayFailure.INVALID_WINDOW_TOKEN, handle.lastFailure)
        // Same structural release as the success path: every reference cleared, both registries
        // dropped, and no field on the handle retains the caught Throwable.
        assertFalse(activityOverlayRegistryContains(activity))
        assertFalse(activityInstancesContains(activity))
        assertNull(privateField(handle, "ownedView"))
        assertNull(privateField(handle, "backend"))
        assertNull(privateField(handle, "detachListener"))
        assertNull(privateField(handle, "onActivityRelease"))
        assertThrows(IllegalStateException::class.java) { handle.view }
        assertNoThrowableFieldRetained(handle)
    }

    @Test fun afterForcedDisposalShowAndRepeatedDisposePreserveTheDiagnosticWithoutAFurtherBackendCall() {
        val application = RuntimeEnvironment.getApplication()
        OverlayViewManager.init(application)
        val controller = Robolectric.buildActivity(Activity::class.java).create().start().resume()
        val activity = controller.get()
        val backend = RecordingBackend(hideFailure = IllegalStateException("busy"))
        OverlayWindowManager.setActivityInstance(activity, backend)
        val handle = OverlayViewManager.getInstance().newOverlayView(View(activity), activity)
        handle.show()

        controller.pause().stop().destroy()

        assertEquals(1, backend.hideCalls)
        assertEquals(OverlayFailure.WINDOW_MANAGER_REJECTED, handle.lastFailure)

        val showAfterDisposal = handle.show()
        assertFalse(showAfterDisposal.isSuccess)
        assertEquals(OverlayState.DISPOSED, handle.state)
        assertEquals(OverlayFailure.WINDOW_MANAGER_REJECTED, handle.lastFailure)

        val updateAfterDisposal = handle.update(handle.spec)
        assertFalse(updateAfterDisposal.isSuccess)

        val hideAfterDisposal = handle.hide()
        assertTrue(hideAfterDisposal.isSuccess)
        assertFalse(hideAfterDisposal.changed)

        val repeatedDispose = handle.dispose()
        assertTrue(repeatedDispose.isSuccess)
        assertFalse(repeatedDispose.changed)
        assertEquals(OverlayFailure.WINDOW_MANAGER_REJECTED, handle.lastFailure)

        // None of show/update/hide/dispose after forced disposal may call the backend again.
        assertEquals(1, backend.hideCalls)
    }

    @Test fun showAndUpdateAfterActivityDestructionReportActivityDestroyed() {
        val application = RuntimeEnvironment.getApplication()
        OverlayViewManager.init(application)
        val controller = Robolectric.buildActivity(Activity::class.java).create().start().resume()
        val activity = controller.get()
        val backend = RecordingBackend()
        OverlayWindowManager.setActivityInstance(activity, backend)
        val manager = OverlayViewManager.getInstance()
        val attached = manager.newOverlayView(View(activity), activity)
        val configured = manager.newOverlayView(View(activity), activity)
        assertTrue(attached.show().isSuccess)

        controller.pause().stop().destroy()

        for (handle in listOf(attached, configured)) {
            val shown = handle.show()
            assertEquals(OverlayFailure.ACTIVITY_DESTROYED, shown.failure)
            assertEquals(OverlayState.DISPOSED, shown.state)
            assertEquals(OverlayFailure.ACTIVITY_DESTROYED, handle.update(handle.spec.copy(x = 8)).failure)
            assertNull(handle.lastFailure)
        }
        assertEquals(1, backend.showCalls)
    }

    @Test fun showAfterOrdinaryDisposeKeepsItsClassificationEvenOnceTheActivityIsDestroyed() {
        val application = RuntimeEnvironment.getApplication()
        OverlayViewManager.init(application)
        val controller = Robolectric.buildActivity(Activity::class.java).create().start().resume()
        val activity = controller.get()
        val handle = OverlayViewManager.getInstance().newOverlayView(View(activity), activity)
        assertTrue(handle.dispose().isSuccess)

        assertEquals(OverlayFailure.WINDOW_MANAGER_REJECTED, handle.show().failure)
        assertEquals(OverlayFailure.WINDOW_MANAGER_REJECTED, handle.update(handle.spec.copy(x = 8)).failure)

        controller.pause().stop().destroy()

        assertEquals(OverlayFailure.WINDOW_MANAGER_REJECTED, handle.show().failure)
    }

    @Test fun disposeReenteredDuringForcedDisposalRemovesOnce() {
        val application = RuntimeEnvironment.getApplication()
        OverlayViewManager.init(application)
        val controller = Robolectric.buildActivity(Activity::class.java).create().start().resume()
        val activity = controller.get()
        val backend = RecordingBackend()
        OverlayWindowManager.setActivityInstance(activity, backend)
        val handle = OverlayViewManager.getInstance().newOverlayView(View(activity), activity)
        assertTrue(handle.show().isSuccess)
        backend.onHide = { backend.onHide = null; handle.dispose() }

        controller.pause().stop().destroy()

        assertEquals(1, backend.hideCalls)
        assertEquals(OverlayState.DISPOSED, handle.state)
        assertFalse(activityOverlayRegistryContains(activity))
        assertEquals(OverlayFailure.ACTIVITY_DESTROYED, handle.show().failure)
    }

    @Test fun everyLiveHandleOfTheDestroyedActivityIsDisposed() {
        val application = RuntimeEnvironment.getApplication()
        OverlayViewManager.init(application)
        val controller = Robolectric.buildActivity(Activity::class.java).create().start().resume()
        val activity = controller.get()
        val manager = OverlayViewManager.getInstance()
        val attached = manager.newOverlayView(View(activity), activity)
        val configured = manager.newOverlayView(View(activity), activity)
        assertTrue(attached.show().isSuccess)

        controller.pause().stop().destroy()

        assertEquals(OverlayState.DISPOSED, attached.state)
        assertEquals(OverlayState.DISPOSED, configured.state)
    }

    @Test fun disposingTheLastHandleReleasesTheActivity() {
        OverlayViewManager.init(RuntimeEnvironment.getApplication())
        val activity = Robolectric.buildActivity(Activity::class.java).create().start().resume().get()
        OverlayWindowManager.setActivityInstance(activity, RecordingBackend())
        val manager = OverlayViewManager.getInstance()
        val first = manager.newOverlayView(View(activity), activity)
        val second = manager.newOverlayView(View(activity), activity)

        first.dispose()
        assertTrue(activityOverlayRegistryContains(activity))

        second.dispose()
        assertFalse(activityOverlayRegistryContains(activity))
    }

    @Test fun viewThatAlreadyHasAParentIsRejected() {
        OverlayViewManager.init(RuntimeEnvironment.getApplication())
        val activity = Robolectric.buildActivity(Activity::class.java).create().get()
        val view = View(activity)
        FrameLayout(activity).addView(view)

        assertThrows(IllegalArgumentException::class.java) {
            OverlayViewManager.getInstance().newOverlayView(view, activity)
        }
    }

    @Test fun applicationScopedHandleIsUnaffectedByActivityDestruction() {
        val application = RuntimeEnvironment.getApplication()
        OverlayViewManager.init(application)
        val controller = Robolectric.buildActivity(Activity::class.java).create().start().resume()
        val activity = controller.get()
        val manager = OverlayViewManager.getInstance()
        val appHandle = manager.newOverlayView(View(application))
        assertTrue(appHandle.show().isSuccess)

        controller.pause().stop().destroy()

        assertEquals(OverlayState.ATTACHED, appHandle.state)
        assertTrue(appHandle.dispose().isSuccess)
    }

    @Test fun activityScopedHandleIsNeverInThePassThroughOpacityRegistry() {
        val application = RuntimeEnvironment.getApplication()
        OverlayViewManager.init(application)
        val controller = Robolectric.buildActivity(Activity::class.java).create().start().resume()
        val activity = controller.get()
        val handle = OverlayViewManager.getInstance().newOverlayView(
            View(activity),
            activity,
            OverlaySpec(touchMode = OverlayTouchMode.PASS_THROUGH),
        )
        assertFalse(PassThroughOpacityRegistry.containsForTests(handle))

        assertTrue(handle.show().isSuccess)
        assertFalse(PassThroughOpacityRegistry.containsForTests(handle))

        controller.pause().stop().destroy()

        assertFalse(PassThroughOpacityRegistry.containsForTests(handle))
    }

    private fun privateField(instance: Any, name: String): Any? = instance.javaClass.getDeclaredField(name).let {
        it.isAccessible = true
        it.get(instance)
    }

    private fun managerInstanceField(): Field = OverlayViewManager::class.java.getDeclaredField("instance").also { it.isAccessible = true }

    /** Reflects into `ActivityOverlayRegistry`'s private `handlesByActivity` map (no test accessor exists). */
    private fun activityOverlayRegistryMap(): MutableMap<Activity, *> {
        val field = ActivityOverlayRegistry::class.java.getDeclaredField("handlesByActivity")
        field.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        return field.get(ActivityOverlayRegistry) as MutableMap<Activity, *>
    }

    private fun activityOverlayRegistryContains(activity: Activity): Boolean = activityOverlayRegistryMap().containsKey(activity)

    private fun clearActivityOverlayRegistry() = activityOverlayRegistryMap().clear()

    /**
     * Reflects into the companion property `activityInstances` (no test accessor exists). Its
     * backing field lives on the outer class [OverlayWindowManager], not on
     * `OverlayWindowManager.Companion`, so it is read as a static field (`get(null)`).
     */
    private fun activityInstancesContains(activity: Activity): Boolean {
        val field = OverlayWindowManager::class.java.getDeclaredField("activityInstances")
        field.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        val map = field.get(null) as Map<Activity, *>
        return map.containsKey(activity)
    }

    private fun assertNoThrowableFieldRetained(instance: Any) {
        val retained = instance.javaClass.declaredFields.filter { field ->
            field.isAccessible = true
            field.get(instance) is Throwable
        }
        assertTrue("Expected no field to retain a Throwable, but found: $retained", retained.isEmpty())
    }

    /** Records `hide`/`removeViewImmediate` invocation counts so forced disposal's "exactly once" contract is verifiable. */
    private class RecordingBackend(private val hideFailure: Throwable? = null) : OverlayWindowManager() {
        var showCalls = 0
        var hideCalls = 0
        /** Stands in for a host detach callback running inside `removeViewImmediate`. */
        var onHide: (() -> Unit)? = null
        override fun show(view: View, params: WindowManager.LayoutParams) { showCalls++ }
        override fun update(view: View, params: WindowManager.LayoutParams) = Unit
        override fun hide(view: View) {
            hideCalls++
            onHide?.invoke()
            hideFailure?.let { throw it }
        }
    }
}
