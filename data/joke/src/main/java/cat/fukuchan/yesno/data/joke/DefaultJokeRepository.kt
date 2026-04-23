package cat.fukuchan.yesno.data.joke

import cat.fukuchan.yesno.core.domain.Joke
import cat.fukuchan.yesno.core.domain.JokeRepository
import kotlin.random.Random
import org.koin.core.annotation.Singleton

@Singleton(binds = [JokeRepository::class])
internal class DefaultJokeRepository(
    private val random: Random = Random,
) : JokeRepository {

    override fun random(): Joke? = jokes.randomOrNull(random)

    private val jokes = listOf(
        Joke("What's the best thing about a Boolean?", "Even if you're wrong, you're only off by a bit."),
        Joke("What's the object-oriented way to become wealthy?", "Inheritance"),
        Joke("Where do programmers like to hangout?", "The Foo Bar."),
        Joke("Why did the programmer quit his job?", "Because he didn't get arrays."),
        Joke("A SQL query walks into a bar, walks up to two tables and asks...", "'Can I join you?'"),
        Joke("How many programmers does it take to change a lightbulb?", "None that's a hardware problem"),
        Joke("['hip', 'hip']", "(hip hip array)"),
        Joke("To understand what recursion is...", "You must first understand what recursion is"),
        Joke("There are 10 types of people in this world...", "Those who understand binary and those who don't"),
        Joke("Why do Java programmers wear glasses?", "Because they don't C#."),
        Joke("A user interface is like a joke.", "If you have to explain it then it is not that good."),
        Joke("What did the fish say when it hit the wall?", "Dam."),
        Joke("How do you make a tissue dance?", "You put a little boogie on it."),
        Joke("What's Forrest Gump's password?", "1Forrest1"),
        Joke("What do you call a belt made out of watches?", "A waist of time."),
        Joke("Why can't bicycles stand on their own?", "They are two tired"),
        Joke("What do you call a singing Laptop?", "A Dell"),
        Joke("What's the best time to go to the dentist?", "Tooth hurty."),
        Joke("What did the duck say when he bought lipstick?", "Put it on my bill"),
        Joke("What do you call a fake noodle?", "An Impasta"),
    )
}
