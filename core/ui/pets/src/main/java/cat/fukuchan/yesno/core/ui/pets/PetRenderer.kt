package cat.fukuchan.yesno.core.ui.pets

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.sin

private val BALL_COLOR = Color(0xFF66BB6A)

fun DrawScope.drawGround(floorY: Float, dark: Boolean) {
    val fill = if (dark) Color(0xFF2E7D32) else Color(0xFF81C784)
    val edge = if (dark) Color(0xFF1B5E20) else Color(0xFF4CAF50)
    drawRect(fill, topLeft = Offset(0f, floorY), size = Size(size.width, size.height - floorY))
    drawLine(edge, Offset(0f, floorY), Offset(size.width, floorY), strokeWidth = 2f)
}

fun DrawScope.drawPet(pet: PetData, floorY: Float, petSize: Float) {
    val bob =
        if (pet.isMoving) {
            val freq = if (pet.isRunning) 0.5f else 0.3f
            sin(pet.animFrame * freq) * petSize * 0.02f
        } else 0f

    withTransform({
        translate(left = pet.x, top = floorY - petSize + bob)
        if (!pet.facingRight) {
            scale(scaleX = -1f, scaleY = 1f, pivot = Offset(petSize / 2f, petSize / 2f))
        }
    }) {
        when (pet.type) {
            PetType.Cat -> drawCat(petSize, pet.bodyColor, pet.state, pet.animFrame)
            PetType.Dog -> drawDog(petSize, pet.bodyColor, pet.state, pet.animFrame)
        }
    }
}

fun DrawScope.drawBall(ball: BallData, petSize: Float) {
    val r = petSize * 0.1f
    drawCircle(Color.Black.copy(alpha = 0.1f), r, Offset(ball.x + 2f, ball.y + 2f))
    drawCircle(BALL_COLOR, r, Offset(ball.x, ball.y))
    drawCircle(
        Color.White.copy(alpha = 0.35f),
        r * 0.35f,
        Offset(ball.x - r * 0.3f, ball.y - r * 0.3f),
    )
}

// --- Cat drawing (faces right in local coords, 0..petSize bounding box) ---

private fun DrawScope.drawCat(s: Float, color: Color, state: PetState, anim: Int) {
    if (state == PetState.Lie) {
        drawCatLying(s, color, anim)
        return
    }

    val legAnim = if (state in MOVING_STATES) sin(anim * 0.3f) * s * 0.03f else 0f

    // Tail
    val tailWag = sin(anim * 0.15f) * s * 0.06f
    val tailPath = Path().apply {
        moveTo(s * 0.18f, s * 0.62f)
        cubicTo(
            s * 0.08f, s * 0.5f,
            s * 0.04f + tailWag, s * 0.35f,
            s * 0.08f + tailWag, s * 0.28f,
        )
    }
    drawPath(tailPath, color, style = Stroke(s * 0.04f, cap = StrokeCap.Round))

    // Legs
    val legW = s * 0.055f
    val legH = s * 0.16f
    val legY = s * 0.84f
    drawRoundRect(color, Offset(s * 0.24f + legAnim, legY), Size(legW, legH), CornerRadius(legW / 2))
    drawRoundRect(color, Offset(s * 0.35f - legAnim, legY), Size(legW, legH), CornerRadius(legW / 2))
    drawRoundRect(color, Offset(s * 0.50f - legAnim, legY), Size(legW, legH), CornerRadius(legW / 2))
    drawRoundRect(color, Offset(s * 0.61f + legAnim, legY), Size(legW, legH), CornerRadius(legW / 2))

    // Body
    drawRoundRect(color, Offset(s * 0.2f, s * 0.58f), Size(s * 0.48f, s * 0.28f), CornerRadius(s * 0.12f))

    // Head
    val hx = s * 0.73f
    val hy = s * 0.46f
    val hr = s * 0.15f
    drawCircle(color, hr, Offset(hx, hy))

    // Ears
    drawCatEars(hx, hy, hr, color)

    // Eyes
    val eyeR = s * 0.022f
    val eyeY = hy - hr * 0.05f
    drawCircle(Color.White, eyeR * 1.8f, Offset(hx - hr * 0.35f, eyeY))
    drawCircle(Color.White, eyeR * 1.8f, Offset(hx + hr * 0.35f, eyeY))
    drawCircle(Color(0xFF333333), eyeR, Offset(hx - hr * 0.33f, eyeY))
    drawCircle(Color(0xFF333333), eyeR, Offset(hx + hr * 0.33f, eyeY))

    // Nose
    drawCircle(Color(0xFFFF8A80), s * 0.016f, Offset(hx + hr * 0.2f, hy + hr * 0.3f))

    // Whiskers (front)
    val wx = hx + hr * 0.2f
    val wy = hy + hr * 0.4f
    val wLen = hr * 0.7f
    val whiskerColor = Color(0xFF9E9E9E)
    drawLine(whiskerColor, Offset(wx, wy - s * 0.012f), Offset(wx + wLen, wy - s * 0.035f), s * 0.007f, cap = StrokeCap.Round)
    drawLine(whiskerColor, Offset(wx, wy), Offset(wx + wLen * 1.05f, wy), s * 0.007f, cap = StrokeCap.Round)
    drawLine(whiskerColor, Offset(wx, wy + s * 0.012f), Offset(wx + wLen, wy + s * 0.035f), s * 0.007f, cap = StrokeCap.Round)
    // Whiskers (back)
    val wx2 = hx - hr * 0.2f
    drawLine(whiskerColor, Offset(wx2, wy - s * 0.012f), Offset(wx2 - wLen, wy - s * 0.035f), s * 0.007f, cap = StrokeCap.Round)
    drawLine(whiskerColor, Offset(wx2, wy), Offset(wx2 - wLen * 1.05f, wy), s * 0.007f, cap = StrokeCap.Round)
    drawLine(whiskerColor, Offset(wx2, wy + s * 0.012f), Offset(wx2 - wLen, wy + s * 0.035f), s * 0.007f, cap = StrokeCap.Round)

    // Small ball next to pet if idle with ball
    if (state == PetState.IdleWithBall) {
        val bx = hx + hr * 1.0f
        val by = s * 0.92f
        drawCircle(BALL_COLOR, s * 0.045f, Offset(bx, by))
    }
}

private fun DrawScope.drawCatEars(hx: Float, hy: Float, hr: Float, color: Color) {
    val earInner = Color(0xFFFFAB91)
    // Left ear
    val ear1 = Path().apply {
        moveTo(hx - hr * 0.7f, hy - hr * 0.4f)
        lineTo(hx - hr * 0.55f, hy - hr * 1.45f)
        lineTo(hx - hr * 0.05f, hy - hr * 0.7f)
        close()
    }
    drawPath(ear1, color)
    val ear1i = Path().apply {
        moveTo(hx - hr * 0.6f, hy - hr * 0.55f)
        lineTo(hx - hr * 0.52f, hy - hr * 1.2f)
        lineTo(hx - hr * 0.15f, hy - hr * 0.72f)
        close()
    }
    drawPath(ear1i, earInner)
    // Right ear
    val ear2 = Path().apply {
        moveTo(hx + hr * 0.05f, hy - hr * 0.7f)
        lineTo(hx + hr * 0.55f, hy - hr * 1.45f)
        lineTo(hx + hr * 0.7f, hy - hr * 0.4f)
        close()
    }
    drawPath(ear2, color)
    val ear2i = Path().apply {
        moveTo(hx + hr * 0.15f, hy - hr * 0.72f)
        lineTo(hx + hr * 0.52f, hy - hr * 1.2f)
        lineTo(hx + hr * 0.6f, hy - hr * 0.55f)
        close()
    }
    drawPath(ear2i, earInner)
}

private fun DrawScope.drawCatLying(s: Float, color: Color, anim: Int) {
    // Body flat
    drawRoundRect(color, Offset(s * 0.15f, s * 0.72f), Size(s * 0.55f, s * 0.18f), CornerRadius(s * 0.08f))

    // Head
    val hx = s * 0.72f
    val hy = s * 0.72f
    val hr = s * 0.12f
    drawCircle(color, hr, Offset(hx, hy))

    // Ears (smaller)
    val ear1 = Path().apply {
        moveTo(hx - hr * 0.65f, hy - hr * 0.4f)
        lineTo(hx - hr * 0.5f, hy - hr * 1.3f)
        lineTo(hx - hr * 0.05f, hy - hr * 0.65f)
        close()
    }
    drawPath(ear1, color)
    val ear2 = Path().apply {
        moveTo(hx + hr * 0.05f, hy - hr * 0.65f)
        lineTo(hx + hr * 0.5f, hy - hr * 1.3f)
        lineTo(hx + hr * 0.65f, hy - hr * 0.4f)
        close()
    }
    drawPath(ear2, color)

    // Closed eyes
    drawLine(Color(0xFF616161), Offset(hx - hr * 0.35f, hy), Offset(hx - hr * 0.1f, hy), s * 0.015f, cap = StrokeCap.Round)
    drawLine(Color(0xFF616161), Offset(hx + hr * 0.1f, hy), Offset(hx + hr * 0.35f, hy), s * 0.015f, cap = StrokeCap.Round)

    // Tail
    val tailWag = sin(anim * 0.08f) * s * 0.03f
    val tailPath = Path().apply {
        moveTo(s * 0.15f, s * 0.78f)
        quadraticTo(s * 0.07f + tailWag, s * 0.7f, s * 0.05f + tailWag, s * 0.65f)
    }
    drawPath(tailPath, color, style = Stroke(s * 0.035f, cap = StrokeCap.Round))
}

// --- Dog drawing ---

private fun DrawScope.drawDog(s: Float, color: Color, state: PetState, anim: Int) {
    if (state == PetState.Lie) {
        drawDogLying(s, color, anim)
        return
    }

    val legAnim = if (state in MOVING_STATES) sin(anim * 0.3f) * s * 0.03f else 0f

    // Tail (wagging)
    val tailWag = sin(anim * 0.25f) * s * 0.08f
    val tailPath = Path().apply {
        moveTo(s * 0.15f, s * 0.58f)
        quadraticTo(s * 0.08f + tailWag, s * 0.45f, s * 0.12f + tailWag, s * 0.35f)
    }
    drawPath(tailPath, color, style = Stroke(s * 0.045f, cap = StrokeCap.Round))

    // Legs
    val legW = s * 0.058f
    val legH = s * 0.17f
    val legY = s * 0.83f
    drawRoundRect(color, Offset(s * 0.22f + legAnim, legY), Size(legW, legH), CornerRadius(legW / 2))
    drawRoundRect(color, Offset(s * 0.34f - legAnim, legY), Size(legW, legH), CornerRadius(legW / 2))
    drawRoundRect(color, Offset(s * 0.50f - legAnim, legY), Size(legW, legH), CornerRadius(legW / 2))
    drawRoundRect(color, Offset(s * 0.62f + legAnim, legY), Size(legW, legH), CornerRadius(legW / 2))

    // Body
    drawRoundRect(color, Offset(s * 0.18f, s * 0.55f), Size(s * 0.5f, s * 0.3f), CornerRadius(s * 0.12f))

    // Head
    val hx = s * 0.74f
    val hy = s * 0.43f
    val hr = s * 0.16f
    drawCircle(color, hr, Offset(hx, hy))

    // Snout
    val snoutColor = color.copy(
        red = (color.red + 0.1f).coerceAtMost(1f),
        green = (color.green + 0.08f).coerceAtMost(1f),
        blue = (color.blue + 0.06f).coerceAtMost(1f),
    )
    drawOval(snoutColor, Offset(hx + hr * 0.15f, hy + hr * 0.05f), Size(hr * 0.7f, hr * 0.55f))

    // Floppy ears
    val earColor = color.copy(
        red = color.red * 0.8f,
        green = color.green * 0.8f,
        blue = color.blue * 0.8f,
    )
    drawOval(earColor, Offset(hx - hr * 0.95f, hy - hr * 0.15f), Size(hr * 0.55f, hr * 1.1f))
    drawOval(earColor, Offset(hx + hr * 0.5f, hy - hr * 0.15f), Size(hr * 0.55f, hr * 1.1f))

    // Eyes
    val eyeR = s * 0.022f
    val eyeY = hy - hr * 0.1f
    drawCircle(Color.White, eyeR * 1.8f, Offset(hx - hr * 0.3f, eyeY))
    drawCircle(Color.White, eyeR * 1.8f, Offset(hx + hr * 0.3f, eyeY))
    drawCircle(Color(0xFF333333), eyeR, Offset(hx - hr * 0.28f, eyeY))
    drawCircle(Color(0xFF333333), eyeR, Offset(hx + hr * 0.28f, eyeY))

    // Nose
    drawCircle(Color(0xFF333333), s * 0.022f, Offset(hx + hr * 0.55f, hy + hr * 0.2f))

    // Tongue out when running
    if (state in RUNNING_STATES) {
        drawRoundRect(
            Color(0xFFFF8A80),
            Offset(hx + hr * 0.4f, hy + hr * 0.5f),
            Size(s * 0.03f, s * 0.05f),
            CornerRadius(s * 0.015f),
        )
    }

    if (state == PetState.IdleWithBall) {
        drawCircle(BALL_COLOR, s * 0.045f, Offset(hx + hr * 1.0f, s * 0.92f))
    }
}

private fun DrawScope.drawDogLying(s: Float, color: Color, anim: Int) {
    // Body flat
    drawRoundRect(color, Offset(s * 0.12f, s * 0.72f), Size(s * 0.58f, s * 0.18f), CornerRadius(s * 0.08f))

    // Head
    val hx = s * 0.73f
    val hy = s * 0.7f
    val hr = s * 0.13f
    drawCircle(color, hr, Offset(hx, hy))

    // Floppy ears resting
    val earColor = color.copy(
        red = color.red * 0.8f,
        green = color.green * 0.8f,
        blue = color.blue * 0.8f,
    )
    drawOval(earColor, Offset(hx - hr * 0.85f, hy), Size(hr * 0.5f, hr * 0.9f))
    drawOval(earColor, Offset(hx + hr * 0.5f, hy), Size(hr * 0.5f, hr * 0.9f))

    // Closed eyes
    drawLine(Color(0xFF616161), Offset(hx - hr * 0.3f, hy), Offset(hx - hr * 0.05f, hy), s * 0.015f, cap = StrokeCap.Round)
    drawLine(Color(0xFF616161), Offset(hx + hr * 0.05f, hy), Offset(hx + hr * 0.3f, hy), s * 0.015f, cap = StrokeCap.Round)

    // Nose
    drawCircle(Color(0xFF333333), s * 0.018f, Offset(hx + hr * 0.5f, hy + hr * 0.2f))

    // Tail
    val tailWag = sin(anim * 0.06f) * s * 0.02f
    drawLine(color, Offset(s * 0.12f, s * 0.78f), Offset(s * 0.04f + tailWag, s * 0.72f), s * 0.04f, cap = StrokeCap.Round)
}
