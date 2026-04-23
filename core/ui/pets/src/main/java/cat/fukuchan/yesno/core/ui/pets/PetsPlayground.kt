package cat.fukuchan.yesno.core.ui.pets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withTimeoutOrNull

private const val FLOOR_FRACTION = 0.92f

@Composable
fun PetsPlayground(modifier: Modifier = Modifier) {
    val engine = remember { PetEngine() }
    val dark = isSystemInDarkTheme()
    val density = LocalDensity.current
    val petSizePx = with(density) { 56.dp.toPx() }

    var canvasWidth by remember { mutableFloatStateOf(0f) }
    var canvasHeight by remember { mutableFloatStateOf(0f) }

    // Game loop
    LaunchedEffect(Unit) {
        while (isActive) {
            withFrameNanos {
                if (canvasWidth > 0f) {
                    engine.update(canvasWidth, canvasHeight * FLOOR_FRACTION, petSizePx)
                }
            }
        }
    }

    Canvas(
        modifier =
            modifier
                .fillMaxSize()
                .onSizeChanged {
                    canvasWidth = it.width.toFloat()
                    canvasHeight = it.height.toFloat()
                }
                .pointerInput(engine) {
                    val slop = viewConfiguration.touchSlop
                    val longPressMs = viewConfiguration.longPressTimeoutMillis
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val startPos = down.position
                        val tracker = VelocityTracker()
                        tracker.addPosition(down.uptimeMillis, down.position)
                        var totalDrag = Offset.Zero
                        var wasDrag = false
                        var prevPos = down.position

                        // Race: pointer release / drag vs long press timeout
                        val released =
                            withTimeoutOrNull(longPressMs) {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    if (event.changes.none { it.pressed })
                                        return@withTimeoutOrNull true
                                    for (change in event.changes) {
                                        tracker.addPosition(
                                            change.uptimeMillis,
                                            change.position,
                                        )
                                        val delta = change.position - prevPos
                                        prevPos = change.position
                                        totalDrag += delta
                                        if (totalDrag.getDistance() > slop) {
                                            wasDrag = true
                                            return@withTimeoutOrNull false
                                        }
                                        change.consume()
                                    }
                                }
                                @Suppress("UNREACHABLE_CODE") false
                            }

                        when {
                            released == null -> {
                                // Long press -> clear all pets
                                engine.clearPets()
                                while (true) {
                                    val e = awaitPointerEvent()
                                    e.changes.forEach { it.consume() }
                                    if (e.changes.none { it.pressed }) break
                                }
                            }
                            wasDrag -> {
                                // Drag -> continue tracking then throw ball
                                while (true) {
                                    val e = awaitPointerEvent()
                                    if (e.changes.none { it.pressed }) break
                                    for (c in e.changes) {
                                        tracker.addPosition(c.uptimeMillis, c.position)
                                        c.consume()
                                    }
                                }
                                val v = tracker.calculateVelocity()
                                engine.throwBall(startPos.x, startPos.y, v.x, v.y)
                            }
                            else -> {
                                // Tap -> spawn pet
                                val spawnX =
                                    (startPos.x - petSizePx / 2).coerceIn(
                                        0f,
                                        canvasWidth - petSizePx,
                                    )
                                engine.spawnPet(spawnX)
                            }
                        }
                    }
                },
    ) {
        @Suppress("UNUSED_EXPRESSION") engine.frameCount

        val floorY = size.height * FLOOR_FRACTION

        // Ground
        drawGround(floorY, dark)

        // Pets
        for (pet in engine.pets) {
            drawPet(pet, floorY, petSizePx)
        }

        // Ball
        if (engine.ball.active) {
            drawBall(engine.ball, petSizePx)
        }
    }
}
