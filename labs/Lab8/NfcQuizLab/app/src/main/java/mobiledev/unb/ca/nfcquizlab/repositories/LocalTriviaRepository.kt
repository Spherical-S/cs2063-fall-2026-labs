package mobiledev.unb.ca.nfcquizlab.repositories

import mobiledev.unb.ca.nfcquizlab.models.QuestionBatchResult
import mobiledev.unb.ca.nfcquizlab.models.QuestionSource
import mobiledev.unb.ca.nfcquizlab.models.QuestionType
import mobiledev.unb.ca.nfcquizlab.models.QuizCategory
import mobiledev.unb.ca.nfcquizlab.models.QuizDifficulty
import mobiledev.unb.ca.nfcquizlab.models.TriviaQuestion

class LocalTriviaRepository : TriviaRepository {
    private data class RawQuestion(
        val category: QuizCategory,
        val question: String,
        val correct: String,
        val incorrect: List<String>,
        val type: QuestionType = QuestionType.MULTIPLE_CHOICE
    )

    private val rawQuestions = listOf(
        // ==========================================
        // Science & Nature (Open Trivia DB ID: 17)
        // ==========================================
        RawQuestion(QuizCategory.SCIENCE_AND_NATURE, "What planet is closest to the Sun?", "Mercury", listOf("Venus", "Mars", "Earth")),
        RawQuestion(QuizCategory.SCIENCE_AND_NATURE, "What is the chemical symbol for Gold?", "Au", listOf("Ag", "Gd", "Go")),
        RawQuestion(QuizCategory.SCIENCE_AND_NATURE, "Which cell organelle is known as the powerhouse of the cell?", "Mitochondria", listOf("Ribosome", "Nucleus", "Golgi apparatus")),
        RawQuestion(QuizCategory.SCIENCE_AND_NATURE, "What is the hardest natural substance on Earth?", "Diamond", listOf("Quartz", "Titanium", "Corundum")),
        RawQuestion(QuizCategory.SCIENCE_AND_NATURE, "What gas do plants absorb from the atmosphere during photosynthesis?", "Carbon dioxide", listOf("Oxygen", "Nitrogen", "Hydrogen")),
        RawQuestion(QuizCategory.SCIENCE_AND_NATURE, "What is the approximate speed of light in a vacuum?", "300,000 km/s", listOf("150,000 km/s", "30,000 km/s", "1,000,000 km/s")),
        RawQuestion(QuizCategory.SCIENCE_AND_NATURE, "Which human organ produces insulin?", "Pancreas", listOf("Liver", "Kidney", "Spleen")),
        RawQuestion(QuizCategory.SCIENCE_AND_NATURE, "What is the most abundant gas in Earth's atmosphere?", "Nitrogen", listOf("Oxygen", "Carbon dioxide", "Argon")),
        RawQuestion(QuizCategory.SCIENCE_AND_NATURE, "How many bones are in the adult human body?", "206", listOf("196", "216", "226")),
        RawQuestion(QuizCategory.SCIENCE_AND_NATURE, "What scale is used to measure the hardness of minerals?", "Mohs scale", listOf("Richter scale", "Kelvin scale", "Beaufort scale")),
        RawQuestion(
            category = QuizCategory.SCIENCE_AND_NATURE,
            type = QuestionType.TRUE_FALSE,
            question = "Sound travels faster in water than in air.",
            correct = "True",
            incorrect = listOf("False")
        ),

        // ==========================================
        // Animals (Open Trivia DB ID: 27)
        // ==========================================
        RawQuestion(QuizCategory.ANIMALS, "What is the fastest land animal?", "Cheetah", listOf("Pronghorn", "Lion", "Greyhound")),
        RawQuestion(QuizCategory.ANIMALS, "How many hearts does an octopus have?", "3", listOf("1", "2", "4")),
        RawQuestion(QuizCategory.ANIMALS, "What is a group of crows called?", "A murder", listOf("A parliament", "A flock", "A conspiracy")),
        RawQuestion(QuizCategory.ANIMALS, "Which mammal is capable of true sustained flight?", "Bat", listOf("Flying squirrel", "Sugar glider", "Colugo")),
        RawQuestion(QuizCategory.ANIMALS, "What is the largest species of penguin?", "Emperor penguin", listOf("King penguin", "Gentoo penguin", "Adelie penguin")),
        RawQuestion(QuizCategory.ANIMALS, "Which animal has rectangular pupils to give it a wide field of vision?", "Goat", listOf("Owl", "Cat", "Chameleon")),
        RawQuestion(QuizCategory.ANIMALS, "What is a baby kangaroo called?", "Joey", listOf("Kit", "Cub", "Pup")),
        RawQuestion(QuizCategory.ANIMALS, "Which bird is the only one capable of sustained backward flight?", "Hummingbird", listOf("Kingfisher", "Swift", "Swallow")),
        RawQuestion(QuizCategory.ANIMALS, "What substance is a rhinoceros horn primarily made of?", "Keratin", listOf("Ivory", "Bone", "Cartilage")),
        RawQuestion(QuizCategory.ANIMALS, "Which marine animal is known to sleep while holding hands so they don't drift apart?", "Sea otter", listOf("Harbor seal", "Manatee", "Walrus")),
        RawQuestion(
            category = QuizCategory.ANIMALS,
            type = QuestionType.TRUE_FALSE,
            question = "Sharks are mammals.",
            correct = "False",
            incorrect = listOf("True")
        ),

        // ==========================================
        // Geography (Open Trivia DB ID: 22)
        // ==========================================
        RawQuestion(QuizCategory.GEOGRAPHY, "What is the capital city of Australia?", "Canberra", listOf("Sydney", "Melbourne", "Brisbane")),
        RawQuestion(QuizCategory.GEOGRAPHY, "Which river is the longest in the world?", "Nile", listOf("Amazon", "Yangtze", "Mississippi")),
        RawQuestion(QuizCategory.GEOGRAPHY, "Mount Kilimanjaro is located in which African country?", "Tanzania", listOf("Kenya", "Uganda", "Ethiopia")),
        RawQuestion(QuizCategory.GEOGRAPHY, "Which country has the most natural lakes in the world?", "Canada", listOf("Russia", "Finland", "United States")),
        RawQuestion(QuizCategory.GEOGRAPHY, "What is the smallest independent country in the world by area?", "Vatican City", listOf("Monaco", "San Marino", "Liechtenstein")),
        RawQuestion(QuizCategory.GEOGRAPHY, "Which desert is the largest hot desert in the world?", "Sahara", listOf("Arabian", "Gobi", "Kalahari")),
        RawQuestion(QuizCategory.GEOGRAPHY, "Strait of Gibraltar separates Spain from which African country?", "Morocco", listOf("Algeria", "Tunisia", "Egypt")),
        RawQuestion(QuizCategory.GEOGRAPHY, "What is the capital of Canada?", "Ottawa", listOf("Toronto", "Vancouver", "Montreal")),
        RawQuestion(QuizCategory.GEOGRAPHY, "Which mountain range separates Europe and Asia?", "Ural Mountains", listOf("Caucasus Mountains", "Carpathian Mountains", "Alps")),
        RawQuestion(QuizCategory.GEOGRAPHY, "In which ocean is the Mariana Trench located?", "Pacific Ocean", listOf("Atlantic Ocean", "Indian Ocean", "Arctic Ocean")),
        RawQuestion(
            category = QuizCategory.GEOGRAPHY,
            type = QuestionType.TRUE_FALSE,
            question = "The Atlantic Ocean is the largest ocean on Earth.",
            correct = "False",
            incorrect = listOf("True")
        ),
        // ==========================================
        // Cartoon (Open Trivia DB ID: 22)
        // ==========================================
        RawQuestion(
            category = QuizCategory.CARTOON_AND_ANIMATIONS,
            type = QuestionType.TRUE_FALSE,
            question = "Sadiqs favorite color is green.",
            correct = "False",
            incorrect = listOf("True")
        ),
        // ==========================================
        // Entertainment: Film (Open Trivia DB ID: 11)
        // ==========================================
        RawQuestion(QuizCategory.ENTERTAINMENT_FILM, "Who directed the 1993 blockbuster film 'Jurassic Park'?", "Steven Spielberg", listOf("James Cameron", "George Lucas", "Ridley Scott")),
        RawQuestion(QuizCategory.ENTERTAINMENT_FILM, "What is the name of the fictional African nation in 'Black Panther'?", "Wakanda", listOf("Zamunda", "Genosha", "Latveria")),
        RawQuestion(QuizCategory.ENTERTAINMENT_FILM, "Which 1997 film was the first to gross over $1 billion worldwide?", "Titanic", listOf("Star Wars", "Jurassic Park", "The Lion King")),
        RawQuestion(QuizCategory.ENTERTAINMENT_FILM, "Who voiced Woody in the 'Toy Story' film series?", "Tom Hanks", listOf("Tim Allen", "Billy Crystal", "Robin Williams")),
        RawQuestion(QuizCategory.ENTERTAINMENT_FILM, "Which film won the first Academy Award for Best Animated Feature in 2002?", "Shrek", listOf("Monsters, Inc.", "Spirited Away", "Ice Age")),
        RawQuestion(QuizCategory.ENTERTAINMENT_FILM, "In 'The Matrix', what color pill does Neo take?", "Red", listOf("Blue", "Green", "Yellow")),
        RawQuestion(QuizCategory.ENTERTAINMENT_FILM, "Who played the Joker in Christopher Nolan's 'The Dark Knight'?", "Heath Ledger", listOf("Joaquin Phoenix", "Jack Nicholson", "Jared Leto")),
        RawQuestion(QuizCategory.ENTERTAINMENT_FILM, "What is the highest-grossing film of all time (unadjusted for inflation)?", "Avatar", listOf("Avengers: Endgame", "Titanic", "Star Wars: The Force Awakens")),
        RawQuestion(QuizCategory.ENTERTAINMENT_FILM, "Which director is famous for films like 'Pulp Fiction' and 'Kill Bill'?", "Quentin Tarantino", listOf("Martin Scorsese", "Coen Brothers", "David Fincher")),
        RawQuestion(QuizCategory.ENTERTAINMENT_FILM, "In 'The Lord of the Rings', what type of creature is Gollum?", "Hobbit", listOf("Elf", "Dwarf", "Goblin")),
        RawQuestion(
            category = QuizCategory.ENTERTAINMENT_FILM,
            type = QuestionType.TRUE_FALSE,
            question = "The 1994 film 'The Lion King' was inspired by Shakespeare's Hamlet.",
            correct = "True",
            incorrect = listOf("False")
        )
    )

    override suspend fun getThreeRandomQuestions(
        category: QuizCategory,
        difficulty: QuizDifficulty
    ): QuestionBatchResult {
        val picked = rawQuestions
            .filter { it.category == category }
            .shuffled()
            .take(4)
            .map { raw ->
                val orderedAnswers = if (raw.type == QuestionType.TRUE_FALSE) {
                    listOf("True", "False")
                } else {
                    (raw.incorrect + raw.correct).shuffled()
                }

                TriviaQuestion(
                    category = raw.category,
                    type = raw.type,
                    question = raw.question,
                    correctAnswer = raw.correct,
                    allAnswers = orderedAnswers
                )
            }

        return QuestionBatchResult(
            questions = picked,
            source = QuestionSource.OFFLINE
        )
    }
}
