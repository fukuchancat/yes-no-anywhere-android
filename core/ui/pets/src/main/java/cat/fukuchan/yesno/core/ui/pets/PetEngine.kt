package cat.fukuchan.yesno.core.ui.pets

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.random.Random

enum class PetType {
    Cat,
    Dog,
}

enum class PetState {
    SitIdle,
    WalkRight,
    WalkLeft,
    RunRight,
    RunLeft,
    Chase,
    IdleWithBall,
    Lie,
}

val CAT_COLORS =
    listOf(
        Color(0xFFFF9800), // Orange
        Color(0xFF9E9E9E), // Gray
        Color(0xFF424242), // Black
        Color(0xFFF5F5F5), // White
        Color(0xFFFFCC80), // Cream
    )

val DOG_COLORS =
    listOf(
        Color(0xFF8D6E63), // Brown
        Color(0xFFFFC107), // Golden
        Color(0xFF5D4037), // Chocolate
        Color(0xFFFFE0B2), // Cream
        Color(0xFF37474F), // Dark gray
    )

internal val MOVING_STATES =
    setOf(
        PetState.WalkRight,
        PetState.WalkLeft,
        PetState.RunRight,
        PetState.RunLeft,
        PetState.Chase,
    )

internal val RUNNING_STATES = setOf(PetState.RunRight, PetState.RunLeft, PetState.Chase)

class PetData(
    val id: Int,
    val type: PetType,
    val bodyColor: Color,
    var x: Float,
    var state: PetState = PetState.SitIdle,
    var facingRight: Boolean = Random.nextBoolean(),
    var stateFrames: Int = 0,
    var stateDuration: Int = randomDuration(PetState.SitIdle),
    var animFrame: Int = 0,
) {
    private val speedMultiplier = Random.nextFloat() * 0.4f + 0.8f
    val chaseOffset: Float = (Random.nextFloat() - 0.5f) * 2f // -1.0..1.0

    fun speed(petSize: Float): Float =
        petSize *
            speedMultiplier *
            when (state) {
                PetState.WalkRight,
                PetState.WalkLeft -> 0.02f
                PetState.RunRight,
                PetState.RunLeft -> 0.04f
                PetState.Chase -> 0.045f
                else -> 0f
            }

    val isMoving: Boolean
        get() = state in MOVING_STATES

    val isRunning: Boolean
        get() = state in RUNNING_STATES
}

class BallData {
    var x: Float = 0f
    var y: Float = 0f
    var vx: Float = 0f
    var vy: Float = 0f
    var active: Boolean = false
}

class PetEngine {
    var frameCount by mutableIntStateOf(0)
        private set

    var petCount by mutableIntStateOf(0)
        private set

    val pets = mutableListOf<PetData>()
    val ball = BallData()
    private var nextId = 0
    private var lastSpawnType = PetType.Dog

    fun spawnPet(x: Float, type: PetType? = null) {
        val t = type ?: if (lastSpawnType == PetType.Cat) PetType.Dog else PetType.Cat
        lastSpawnType = t
        val color =
            when (t) {
                PetType.Cat -> CAT_COLORS.random()
                PetType.Dog -> DOG_COLORS.random()
            }
        pets.add(PetData(id = nextId++, type = t, bodyColor = color, x = x))
        petCount = pets.size
    }

    fun clearPets() {
        pets.clear()
        ball.active = false
        petCount = 0
    }

    fun throwBall(startX: Float, startY: Float, vx: Float, vy: Float) {
        ball.x = startX
        ball.y = startY
        ball.vx = (vx / 60f).coerceIn(-35f, 35f)
        ball.vy = (vy / 60f).coerceIn(-35f, 35f)
        ball.active = true
        for (pet in pets) {
            pet.state = PetState.Chase
            pet.stateFrames = 0
            pet.stateDuration = Int.MAX_VALUE
            pet.animFrame = 0
        }
    }

    fun update(width: Float, floorY: Float, petSize: Float) {
        if (ball.active) updateBall(width, floorY, petSize)
        for (pet in pets) updatePet(pet, width, floorY, petSize)
        separatePets(width, petSize)
        frameCount++
    }

    private fun separatePets(width: Float, petSize: Float) {
        val minDist = petSize * 0.55f
        for (i in pets.indices) {
            for (j in i + 1 until pets.size) {
                if (pets[i].state == PetState.Lie && pets[j].state == PetState.Lie) continue
                val dx = pets[j].x - pets[i].x
                if (abs(dx) < minDist) {
                    val overlap = minDist - abs(dx)
                    val sign = if (dx >= 0) 1f else -1f
                    pets[i].x -= sign * overlap * 0.3f
                    pets[j].x += sign * overlap * 0.3f
                    pets[i].x = pets[i].x.coerceIn(0f, width - petSize)
                    pets[j].x = pets[j].x.coerceIn(0f, width - petSize)
                }
            }
        }
    }

    private fun updateBall(width: Float, floorY: Float, petSize: Float) {
        val gravity = 0.4f
        val damping = 0.8f
        val traction = 0.7f
        val r = petSize * 0.1f

        ball.vy += gravity
        ball.x += ball.vx
        ball.y += ball.vy

        if (ball.y >= floorY - r) {
            ball.y = floorY - r
            ball.vy = -ball.vy * damping
            ball.vx *= traction
            if (abs(ball.vy) < 1.5f) ball.vy = 0f
            if (abs(ball.vx) < 0.3f) ball.vx = 0f
        }
        if (ball.x < r) {
            ball.x = r
            ball.vx = abs(ball.vx) * damping
        }
        if (ball.x > width - r) {
            ball.x = width - r
            ball.vx = -abs(ball.vx) * damping
        }
        if (ball.y < r) {
            ball.y = r
            ball.vy = abs(ball.vy) * damping
        }
    }

    private fun updatePet(pet: PetData, width: Float, floorY: Float, petSize: Float) {
        pet.stateFrames++
        pet.animFrame++
        val sp = pet.speed(petSize)

        when (pet.state) {
            PetState.WalkRight,
            PetState.RunRight -> {
                pet.x += sp
                pet.facingRight = true
                if (pet.x > width - petSize) {
                    pet.x = width - petSize
                    transition(pet, PetState.SitIdle)
                    return
                }
            }
            PetState.WalkLeft,
            PetState.RunLeft -> {
                pet.x -= sp
                pet.facingRight = false
                if (pet.x < 0f) {
                    pet.x = 0f
                    transition(pet, PetState.SitIdle)
                    return
                }
            }
            PetState.Chase -> {
                if (!ball.active) {
                    transition(pet, PetState.SitIdle)
                    return
                }
                val targetX = ball.x + pet.chaseOffset * petSize * 0.6f
                val dxTarget = targetX - (pet.x + petSize / 2)
                pet.facingRight = dxTarget > 0
                if (abs(dxTarget) > petSize * 0.15f) pet.x += if (dxTarget > 0) sp else -sp
                val dxBall = ball.x - (pet.x + petSize / 2)
                if (
                    abs(dxBall) < petSize * 0.6f &&
                        ball.y >= floorY - petSize * 1.5f &&
                        abs(ball.vx) < 2f &&
                        abs(ball.vy) < 2f
                ) {
                    ball.active = false
                    transition(pet, PetState.IdleWithBall)
                    pets
                        .filter { it.id != pet.id && it.state == PetState.Chase }
                        .forEach { transition(it, PetState.SitIdle) }
                    return
                }
            }
            else -> {}
        }

        if (pet.stateFrames >= pet.stateDuration) {
            transition(pet, nextState(pet))
        }
    }

    private fun transition(pet: PetData, state: PetState) {
        pet.state = state
        pet.stateFrames = 0
        pet.stateDuration = randomDuration(state)
        pet.animFrame = 0
        when (state) {
            PetState.WalkRight,
            PetState.RunRight -> pet.facingRight = true
            PetState.WalkLeft,
            PetState.RunLeft -> pet.facingRight = false
            else -> {}
        }
    }

    private fun nextState(pet: PetData): PetState {
        val seq = if (pet.type == PetType.Cat) CAT_SEQ else DOG_SEQ
        return (seq[pet.state] ?: listOf(PetState.SitIdle)).random()
    }
}

private fun randomDuration(state: PetState): Int =
    when (state) {
        PetState.SitIdle -> Random.nextInt(120, 300)
        PetState.Lie -> Random.nextInt(180, 480)
        PetState.IdleWithBall -> Random.nextInt(90, 240)
        PetState.WalkRight,
        PetState.WalkLeft -> Random.nextInt(120, 360)
        PetState.RunRight,
        PetState.RunLeft -> Random.nextInt(60, 180)
        PetState.Chase -> Int.MAX_VALUE
    }

private val CAT_SEQ =
    mapOf(
        PetState.SitIdle to
            listOf(PetState.WalkRight, PetState.WalkLeft, PetState.RunRight, PetState.RunLeft),
        PetState.WalkRight to listOf(PetState.WalkLeft, PetState.SitIdle, PetState.RunLeft),
        PetState.WalkLeft to listOf(PetState.WalkRight, PetState.SitIdle, PetState.RunRight),
        PetState.RunRight to listOf(PetState.WalkLeft, PetState.SitIdle),
        PetState.RunLeft to listOf(PetState.WalkRight, PetState.SitIdle),
        PetState.Chase to listOf(PetState.IdleWithBall),
        PetState.IdleWithBall to listOf(PetState.WalkRight, PetState.WalkLeft, PetState.SitIdle),
        PetState.Lie to listOf(PetState.SitIdle),
    )

private val DOG_SEQ =
    mapOf(
        PetState.SitIdle to
            listOf(PetState.WalkRight, PetState.WalkLeft, PetState.RunRight, PetState.Lie),
        PetState.Lie to listOf(PetState.WalkRight, PetState.SitIdle, PetState.RunRight),
        PetState.WalkRight to listOf(PetState.WalkLeft, PetState.SitIdle, PetState.RunLeft),
        PetState.WalkLeft to listOf(PetState.WalkRight, PetState.SitIdle, PetState.RunRight),
        PetState.RunRight to listOf(PetState.WalkLeft, PetState.SitIdle, PetState.Lie),
        PetState.RunLeft to listOf(PetState.WalkRight, PetState.SitIdle, PetState.Lie),
        PetState.Chase to listOf(PetState.IdleWithBall),
        PetState.IdleWithBall to
            listOf(PetState.WalkRight, PetState.WalkLeft, PetState.SitIdle, PetState.Lie),
    )
