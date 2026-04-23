package cat.fukuchan.yesno.core.domain

interface JokeRepository {
    fun random(): Joke?
}
