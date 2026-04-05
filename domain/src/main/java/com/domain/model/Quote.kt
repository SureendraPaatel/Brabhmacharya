package com.domain.model

import java.util.Calendar

data class Quote(
    val text: String,
    val author: String
)

object DailyQuotes {

    private val quotes = listOf(
        Quote("The body is the temple of the soul; discipline it and the soul will be set free.", "Ancient Wisdom"),
        Quote("Brahmacharya is the foundation upon which the edifice of self-realization is built.", "Swami Sivananda"),
        Quote("Self-discipline is the master virtue. All other virtues depend on it.", "Mahatma Gandhi"),
        Quote("You have power over your mind, not outside events. Realize this, and you will find strength.", "Marcus Aurelius"),
        Quote("The secret of getting ahead is getting started. The secret of getting started is breaking your complex overwhelming tasks into small manageable tasks.", "Mark Twain"),
        Quote("Discipline is choosing between what you want now and what you want most.", "Abraham Lincoln"),
        Quote("First say to yourself what you would be; then do what you have to do.", "Epictetus"),
        Quote("The mind is everything. What you think you become.", "Buddha"),
        Quote("Conquer yourself and the whole universe is yours.", "Swami Vivekananda"),
        Quote("He who conquers the self conquers the world.", "Jain Teaching"),
        Quote("In the depth of winter, I finally learned that within me there lay an invincible summer.", "Albert Camus"),
        Quote("The soul that sees beauty may sometimes walk alone.", "Goethe"),
        Quote("Your mind is your instrument. Learn to be its master, not its slave.", "Remez Sasson"),
        Quote("A journey of a thousand miles begins with a single step.", "Laozi"),
        Quote("Knowing others is wisdom. Knowing yourself is enlightenment.", "Laozi"),
        Quote("The greatest wealth is health.", "Virgil"),
        Quote("One who is not disturbed in mind even amidst the threefold miseries or elated when there is happiness, is firm in both joy and sorrow.", "Bhagavad Gita"),
        Quote("Perform your obligatory duty, because action is indeed better than inaction.", "Bhagavad Gita"),
        Quote("Yoga is the journey of the self, through the self, to the self.", "Bhagavad Gita"),
        Quote("The yogi who is satisfied with knowledge and wisdom, who has conquered his senses, and to whom a clod, a stone, and gold are the same, is said to be harmonized.", "Bhagavad Gita"),
        Quote("He who has no attachments can really love others, for his love is pure and divine.", "Swami Vivekananda"),
        Quote("Be the change you wish to see in the world.", "Mahatma Gandhi"),
        Quote("The weak can never forgive. Forgiveness is the attribute of the strong.", "Mahatma Gandhi"),
        Quote("Strength does not come from physical capacity. It comes from an indomitable will.", "Mahatma Gandhi"),
        Quote("Happiness is when what you think, what you say, and what you do are in harmony.", "Mahatma Gandhi"),
        Quote("It does not matter how slowly you go, as long as you do not stop.", "Confucius"),
        Quote("Our greatest glory is not in never failing, but in rising every time we fall.", "Confucius"),
        Quote("The man who moves a mountain begins by carrying away small stones.", "Confucius"),
        Quote("Health is a state of complete harmony of the body, mind, and spirit.", "B.K.S. Iyengar"),
        Quote("Yoga is not about touching your toes. It is what you learn on the way down.", "Jigar Gor"),
        Quote("The body benefits from movement, and the mind benefits from stillness.", "Sakyong Mipham"),
        Quote("True silence is the rest of the mind; it is to the spirit what sleep is to the body, nourishment and refreshment.", "William Penn"),
        Quote("Meditation is not a way of making your mind quiet. It is a way of entering into the quiet that is already there.", "Deepak Chopra"),
        Quote("Within you, there is a stillness and a sanctuary to which you can retreat at any time.", "Hermann Hesse"),
        Quote("The secret of health for both mind and body is not to mourn for the past, nor to worry about the future, but to live the present moment wisely and earnestly.", "Buddha"),
        Quote("You yourself, as much as anybody in the entire universe, deserve your love and affection.", "Buddha"),
        Quote("Three things cannot be long hidden: the sun, the moon, and the truth.", "Buddha"),
        Quote("Peace comes from within. Do not seek it without.", "Buddha"),
        Quote("Every morning we are born again. What we do today is what matters most.", "Buddha"),
        Quote("The one who is victorious over himself is greater than one who conquers thousands in battle.", "Dhammapada"),
        Quote("Do not look for a sanctuary in anyone except yourself.", "Buddha"),
        Quote("The mind is a superb instrument if used rightly. Used wrongly, however, it becomes very destructive.", "Eckhart Tolle"),
        Quote("Realize deeply that the present moment is all you will ever have.", "Eckhart Tolle"),
        Quote("You do not need to leave your room. Remain sitting at your table and listen. Do not even listen, simply wait, be quiet, still and solitary.", "Franz Kafka"),
        Quote("Not all those who wander are lost.", "J.R.R. Tolkien"),
        Quote("In the middle of difficulty lies opportunity.", "Albert Einstein"),
        Quote("The secret of success is constancy of purpose.", "Benjamin Disraeli"),
        Quote("It is not the mountain we conquer, but ourselves.", "Sir Edmund Hillary"),
        Quote("Energy and persistence conquer all things.", "Benjamin Franklin"),
        Quote("Act as if what you do makes a difference. It does.", "William James"),
        Quote("Well done is better than well said.", "Benjamin Franklin"),
        Quote("Success is not final, failure is not fatal: it is the courage to continue that counts.", "Winston Churchill"),
        Quote("The best time to plant a tree was twenty years ago. The second best time is now.", "Chinese Proverb"),
        Quote("What lies behind us and what lies before us are tiny matters compared to what lies within us.", "Ralph Waldo Emerson"),
        Quote("To be yourself in a world that is constantly trying to make you something else is the greatest accomplishment.", "Ralph Waldo Emerson"),
        Quote("We are what we repeatedly do. Excellence, then, is not an act, but a habit.", "Aristotle"),
        Quote("Knowing yourself is the beginning of all wisdom.", "Aristotle"),
        Quote("The secret of change is to focus all of your energy not on fighting the old, but on building the new.", "Socrates"),
        Quote("An unexamined life is not worth living.", "Socrates"),
        Quote("The goal of life is living in agreement with nature.", "Zeno of Citium"),
        Quote("Make the best use of what is in your power, and take the rest as it happens.", "Epictetus"),
        Quote("Waste no more time arguing about what a good man should be. Be one.", "Marcus Aurelius"),
        Quote("The impediment to action advances action. What stands in the way becomes the way.", "Marcus Aurelius"),
        Quote("You have power over your mind, not outside events. Realize this, and you will find strength.", "Marcus Aurelius"),
        Quote("Confine yourself to the present.", "Marcus Aurelius"),
        Quote("Accept the things to which fate binds you, and love the people with whom fate brings you together.", "Marcus Aurelius"),
        Quote("Difficulties strengthen the mind, as labor does the body.", "Seneca"),
        Quote("Luck is what happens when preparation meets opportunity.", "Seneca"),
        Quote("It is not that I am so smart. It is just that I stay with the problems longer.", "Albert Einstein"),
        Quote("Everything can be taken from a man but one thing: the last of the human freedoms, to choose one's attitude in any given set of circumstances.", "Viktor Frankl")
    )

    fun getDailyQuote(): Quote {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return quotes[dayOfYear % quotes.size]
    }

    fun getQuoteByIndex(index: Int): Quote = quotes[index.coerceIn(0, quotes.lastIndex)]

    val count: Int get() = quotes.size
}
