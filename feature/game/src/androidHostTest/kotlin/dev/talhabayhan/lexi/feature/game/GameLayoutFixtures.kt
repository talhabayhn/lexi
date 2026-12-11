package dev.talhabayhan.lexi.feature.game

import dev.talhabayhan.lexi.core.designsystem.component.AnswerSlotState
import dev.talhabayhan.lexi.core.designsystem.component.LetterKeyState
import dev.talhabayhan.lexi.core.domain.model.LetterRule
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

/** Game states with clues of one, two and three lines (at the design's 30sp) and a 15-key turn, for layout tests. */
internal object GameLayoutFixtures {
    private val turn = requireNotNull(GameSamples.design.turn)

    /** The design sample: one line. */
    const val ONE_LINE: String = "mutfak"

    /** Two lines at 30sp in the 390dp design's clue area. */
    const val TWO_LINES: String = "bir şeyi yapmaktan vazgeçmek"

    /** Three lines at 30sp (the longest clues of the content are ~58 characters). */
    const val THREE_LINES: String = "(soygun, saldırı) kısa sürede sel gibi patlak veren çokluk"

    /**
     * Content clues a one-30sp-line clue area cut on narrow phones: a 60-character one (the content's maximum) and a
     * 54-character one whose long words wrap onto a third 12sp line at 360 × 800 and font scale 1.15.
     */
    const val SIXTY_CHARS: String = "enerji kaynağı olarak kullanılan bitkisel ve hayvansal madde"
    const val LONG_WORDS: String = "bir sıvıya su katarak yoğunluğunu azaltmak, seyreltmek"

    /**
     * `content/clues/en/` pilot clues, longest first (55–60 characters; the compiler's `CardRules.MAX_CLUE_LENGTH` is
     * 60). English text is wider per character than Turkish, so these are the widest clues the layout must hold.
     */
    val ENGLISH_LONGEST: List<Pair<String, String>> = listOf(
        "SURGERY" to "an operation in a hospital where a doctor cuts the body open",
        "OSTRICH" to "a very large bird with a long neck that is not able to fly",
        "INFECTION" to "an illness you get when tiny living things enter your body",
        "CERTIFICATE" to "a paper that shows you finished a course or passed an exam",
        "CRIMINAL" to "someone who steals, hurts people or does other bad things",
    )

    /**
     * Each finished level's 10 longest `content/clues/en/` clues (`docs/plans/PHASE3-BATCH.md` §5 "Level done"), so the
     * long-clue layout test holds the real widest text of every level, not only the pilot's.
     */
    val ENGLISH_LEVEL_LONGEST: List<String> = listOf(
        // B1 (all 60 characters)
        "an operation in a hospital where a doctor cuts the body open",
        "to think something is probably true; also said to half agree",
        "your name in your own special writing at the end of a letter",
        "a piece of writing that says how good a new movie or book is",
        "to tell someone they should try something because it is good",
        "a thin, sharp piece of metal with a hole, for making clothes",
        "the player who stands in the goal and tries to stop the ball",
        "a list at the back of a book giving the page of each subject",
        "to keep people interested and happy, for example with a show",
        "a small room on a ship, or a small wooden house in the woods",
        // A2 (all 60 characters)
        "a person who travels in a bus or plane but is not the driver",
        "a piece of writing like the words you sing, often about love",
        "a very big gray animal that lives in rivers in hot countries",
        "a very small black or red insect that lives with many others",
        "a word like \"red\" or \"happy\" that tells what a thing is like",
        "someone long ago in iron clothes who rode a horse for a king",
        "something in the kitchen that gets hot so you can cook on it",
        "something small and flat with many thin teeth, for your hair",
        "something that comes into a home and makes lamps and TV work",
        "something you play music on with your mouth, often in a band",
        // B2 (all 60 characters)
        "a company that pays for an event or team, often to advertise",
        "a famous building or place that is easy to see from far away",
        "a sudden strong fear that stops people from thinking clearly",
        "a surprising event when two things happen together by chance",
        "a time when sick people or animals are kept away from others",
        "someone who buys and sells goods, often with other countries",
        "the habit of accepting people whose views are not like yours",
        "the will to give a lot of time and effort to a job or person",
        "to make a long, low sound to show you are unhappy or in pain",
        "to make a plant shorter to help it grow; also, to spend less",
        // A1 (58-60 characters)
        "a small thing with hair at one end, for painting or cleaning",
        "a sweet yellow fruit from hot places, with a big hard center",
        "the flat thing at the front of a classroom that you write on",
        "the thing you use each morning and night to clean your mouth",
        "a British word for a sweet fruit food that moves on a plate",
        "things you hear from people or on TV about what is going on",
        "a big car with no windows at the back, for carrying things",
        "a big dark thing on a classroom wall the teacher writes on",
        "a piece of paper with a picture that you write on and send",
        "a thing you wear on your hand, with a part for each finger",
        // C1 (all 60 characters)
        "a claim of wrongdoing without evidence; softer than accusing",
        "a feeling of doubt or worry about whether something is right",
        "a person who receives money or help, for example from a will",
        "a short bit of a book, song or film, printed or played alone",
        "a sudden increase; also a strong forward movement of a crowd",
        "a terrible act of violence against many people, often in war",
        "a young person who is no longer a child but not yet grown up",
        "increasing over time as each new amount is added to the rest",
        "private and warm, as between people who know each other well",
        "the right to stay in a new country after running from danger",
        // NAT (all 60 characters)
        "a speech by one actor alone on stage, sharing their thoughts",
        "brave and determined, especially when facing a stronger side",
        "having mistakes and so not correct, as with facts or figures",
        "long and complex, never taking the short route, as a process",
        "loud and unpleasantly harsh, like rough shouting or laughter",
        "said to stress that something really is like the thing named",
        "to feel that someone does not deserve a good thing they have",
        "to keep moving in your seat because you are bored or nervous",
        "to make someone's wish for something, such as food, stronger",
        "to respect and admire someone deeply, often for their wisdom",
    )

    fun withClue(clue: String, example: String? = null): GameUiState =
        GameSamples.design.copy(turn = turn.copy(clue = clue, example = example))

    val twoLineClue: GameUiState = withClue(TWO_LINES)
    val threeLineClue: GameUiState = withClue(THREE_LINES)

    /** A 12-letter answer: 15 keys in three rows, three typed. */
    private const val LONG_ANSWER = "THUNDERSTORM"
    private const val LONG_KEYS = "THUNDERSTORMBKY"
    private const val TYPED = 3

    val fifteenKeys: GameUiState = GameSamples.design.copy(
        turn = turn.copy(
            letter = 'T',
            clue = "gök gürültülü fırtına",
            letterCount = LONG_ANSWER.length,
            words = persistentListOf(
                LONG_ANSWER.mapIndexed { index, letter ->
                    when {
                        index < TYPED -> AnswerCellUi(letter, AnswerSlotState.Filled)
                        index == TYPED -> AnswerCellUi(null, AnswerSlotState.Active)
                        else -> AnswerCellUi(null, AnswerSlotState.Empty)
                    }
                }.toImmutableList(),
            ),
            keys = LONG_KEYS.map { KeyUi(it, LetterKeyState.Normal) }.toImmutableList(),
        ),
    )

    /**
     * CONTAINS slot (GAME_RULES.md §3): BANANA with the slot letter N given in its first occurrence, B typed. Only the
     * answer row and keyboard matter; the wheel is the design sample's.
     */
    private const val CONTAINS_ANSWER = "BANANA"
    private const val CONTAINS_GIVEN = 2
    private const val CONTAINS_KEYS = "BANANARMTE"

    val containsGiven: GameUiState = GameSamples.design.copy(
        turn = turn.copy(
            letter = 'N',
            rule = LetterRule.CONTAINS,
            clue = "muz",
            letterCount = CONTAINS_ANSWER.length,
            words = persistentListOf(
                CONTAINS_ANSWER.mapIndexed { index, letter ->
                    when {
                        index == 0 -> AnswerCellUi(letter, AnswerSlotState.Filled)
                        index == 1 -> AnswerCellUi(null, AnswerSlotState.Active)
                        index == CONTAINS_GIVEN -> AnswerCellUi(letter, AnswerSlotState.Given)
                        else -> AnswerCellUi(null, AnswerSlotState.Empty)
                    }
                }.toImmutableList(),
            ),
            keys = CONTAINS_KEYS.mapIndexed { index, letter ->
                KeyUi(letter, if (index == 0 || index == CONTAINS_GIVEN) LetterKeyState.Used else LetterKeyState.Normal)
            }.toImmutableList(),
        ),
    )
}
