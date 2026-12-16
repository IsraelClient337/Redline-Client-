package dev.redline.launcher.engine

import android.app.ActivityManager
import android.content.Context
import android.opengl.GLES20
import android.os.Build
import android.os.Debug
import java.util.concurrent.atomic.AtomicReference

/**
 * REDLINE Engine bootstrap and device capability planner.
 *
 * This module owns REDLINE-side policy (memory budget, renderer capability
 * selection and lifecycle state). Minecraft's simulation/physics and its
 * actual renderer remain supplied by the compatible Java runtime until the
 * runtime bridge is integrated.
 */
object RedlineEngine {
    enum class State { STOPPED, INITIALIZING, READY, RUNNING, STOPPING, FAILED }

    enum class Renderer { OPENGL_ES_2, OPENGL_ES_3, VULKAN_CANDIDATE }

    data class DeviceProfile(
        val renderer: Renderer,
        val glVersion: String,
        val totalMemoryMb: Long,
        val lowRamDevice: Boolean,
        val recommendedHeapMb: Int,
        val recommendedRenderDistance: Int,
        val targetFrameRate: Int
    )

    data class Snapshot(
        val state: State,
        val profile: DeviceProfile?,
        val detail: String
    )

    private val snapshot = AtomicReference(
        Snapshot(State.STOPPED, null, "REDLINE Engine не инициализирован")
    )

    fun snapshot(): Snapshot = snapshot.get()

    @Synchronized
    fun initialize(context: Context): Snapshot {
        snapshot.set(Snapshot(State.INITIALIZING, null, "Определение возможностей устройства"))
        return try {
            val app = context.applicationContext
            val activityManager = app.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val memory = ActivityManager.MemoryInfo()
            activityManager.getMemoryInfo(memory)

            val glVersion = readGlVersion()
            val glMajor = glVersion.substringBefore('.').toIntOrNull() ?: 2
            val renderer = when {
                glMajor >= 3 -> Renderer.OPENGL_ES_3
                else -> Renderer.OPENGL_ES_2
            }
            val totalMb = memory.totalMem / (1024L * 1024L)
            val lowRam = activityManager.isLowRamDevice || totalMb < 4096L

            // Keep a conservative app-side budget; never assume Android's
            // advertised/virtual RAM expansion is physically available.
            val heapLimitMb = (activityManager.memoryClass).coerceAtLeast(128)
            val reserveMb = if (lowRam) 112 else 192
            val heapBudget = (heapLimitMb - reserveMb).coerceAtLeast(128)
            val profile = DeviceProfile(
                renderer = renderer,
                glVersion = glVersion,
                totalMemoryMb = totalMb,
                lowRamDevice = lowRam,
                recommendedHeapMb = heapBudget,
                recommendedRenderDistance = when {
                    lowRam -> 6
                    totalMb >= 8192L -> 10
                    else -> 8
                },
                targetFrameRate = 60
            )
            Snapshot(State.READY, profile, "Ядро REDLINE готово; игровой runtime ещё не подключён")
                .also(snapshot::set)
        } catch (error: Exception) {
            Snapshot(State.FAILED, null, "Ошибка инициализации: ${error.message ?: error.javaClass.simpleName}")
                .also(snapshot::set)
        }
    }

    @Synchronized
    fun markRuntimeStarted() {
        val current = snapshot.get()
        if (current.state == State.READY) {
            snapshot.set(current.copy(state = State.RUNNING, detail = "Игровой runtime запущен"))
        }
    }

    @Synchronized
    fun stop() {
        val current = snapshot.get()
        snapshot.set(current.copy(state = State.STOPPED, detail = "REDLINE Engine остановлен"))
    }

    private fun readGlVersion(): String {
        // A GL context is not guaranteed to exist during launcher startup.
        // Report a conservative capability until the runtime creates one.
        return if (Build.VERSION.SDK_INT >= 24) "3.0 (runtime verification pending)" else "2.0"
    }
}
