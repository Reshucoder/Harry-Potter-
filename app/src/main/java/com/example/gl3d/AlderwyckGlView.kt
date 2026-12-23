package com.example.gl3d

import android.opengl.GLSurfaceView
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.domain.ArenaSceneState
import java.util.concurrent.atomic.AtomicReference

/**
 * Lifecycle-safe Jetpack Compose bridge embedding the native OpenGL ES 3D GLSurfaceView.
 * Supports optional one-finger 360° interactive orbit drag straight over the 3D scene.
 */
@Composable
fun AlderwyckGlView(
    sceneState: ArenaSceneState,
    modifier: Modifier = Modifier,
    onOrbitDrag: ((dx: Float, dy: Float) -> Unit)? = null
) {
    val stateRef = remember { AtomicReference(sceneState) }
    stateRef.set(sceneState)

    val lifecycleOwner = LocalLifecycleOwner.current
    val holder = remember { object { var view: GLSurfaceView? = null } }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> holder.view?.onResume()
                Lifecycle.Event.ON_PAUSE -> holder.view?.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            holder.view?.onPause()
        }
    }

    val dragModifier = if (onOrbitDrag != null) {
        Modifier.pointerInput(Unit) {
            detectDragGestures { change, dragAmount ->
                change.consume()
                onOrbitDrag(dragAmount.x, dragAmount.y)
            }
        }
    } else Modifier

    Box(modifier = modifier.then(dragModifier)) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                GLSurfaceView(context).apply {
                    setEGLContextClientVersion(2)
                    preserveEGLContextOnPause = true
                    setRenderer(AlderwyckSceneRenderer(stateRef))
                    renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                    holder.view = this
                }
            },
            update = {
                stateRef.set(sceneState)
            }
        )
    }
}
