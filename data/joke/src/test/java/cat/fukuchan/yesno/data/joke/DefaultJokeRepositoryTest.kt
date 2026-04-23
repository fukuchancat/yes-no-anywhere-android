package cat.fukuchan.yesno.data.joke

import cat.fukuchan.yesno.core.domain.Joke
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.random.Random

private class FakeRandom(private val value: Int) : Random() {
    override fun nextBits(bitCount: Int): Int = value.and((1 shl bitCount) - 1)

    override fun nextInt(until: Int): Int = value % until
}

class DefaultJokeRepositoryTest :
    FunSpec({
        test("random returns the joke at the index selected by Random") {
            val repo = DefaultJokeRepository(random = FakeRandom(0))

            repo.random() shouldBe
                Joke(
                    "What's the best thing about a Boolean?",
                    "Even if you're wrong, you're only off by a bit.",
                )
        }
    })
