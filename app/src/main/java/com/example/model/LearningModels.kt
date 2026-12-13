package com.example.model

enum class LearningLevel(
    val levelNumber: Int,
    val titleAr: String,
    val ageRangeAr: String,
    val subtitleAr: String
) {
    LEVEL_1(1, "المستوى الأول", "٣ - ٤ سنوات", "الحروف والألوان والأرقام الأولى"),
    LEVEL_2(2, "المستوى الثاني", "٤ - ٥ سنوات", "الحركات والتتبع والعدّ والمقاطع"),
    LEVEL_3(3, "المستوى الثالث", "٥ - ٦ سنوات", "تكوين الكلمات والمدود والجمع والطرح"),
    LEVEL_4(4, "المستوى الرابع", "٦ - ٧ سنوات", "الجمل والفهم والمقارنة وألعاب الذكاء");

    companion object {
        fun fromNumber(number: Int): LearningLevel =
            entries.firstOrNull { it.levelNumber == number } ?: LEVEL_1
    }
}

enum class HarakaType(
    val titleAr: String,
    val mark: String,
    val vowelSuffix: String,
    val descriptionAr: String
) {
    FATHA("فَتْحَة", "\u064E", "ا", "تفتح الفم عند النطق"),
    DAMMA("ضَمَّة", "\u064F", "و", "تضم الشفتين للأمام"),
    KASRA("كَسْرَة", "\u0650", "ي", "تميل بالصوت للأسفل"),
    SUKOON("سُكُون", "\u0652", "", "صوت ساكن خفيف")
}

enum class LetterFormType(val titleAr: String) {
    ISOLATED("منفصل"),
    INITIAL("أول الكلمة"),
    MEDIAL("وسط الكلمة"),
    FINAL("آخر الكلمة")
}

data class TracePoint(val x: Float, val y: Float)

data class TraceStroke(
    val points: List<TracePoint>,
    val isDot: Boolean = false
)

enum class IllustrationKind {
    // 28 Letter example illustrations
    RABBIT, DUCK, APPLE, FOX, CAMEL, HORSE, SHEEP, BEAR, WOLF,
    POMEGRANATE, GIRAFFE, FISH, SUN, ROCKET, FROG, AIRPLANE, ENVELOPE,
    BIRD, GAZELLE, BUTTERFLY, MOON, BOOK, LEMON, BANANA, BEE, CRESCENT, ROSE, HAND,
    // Colors & Shapes
    COLOR_RED, COLOR_BLUE, COLOR_YELLOW, COLOR_GREEN, COLOR_ORANGE, COLOR_PURPLE,
    SHAPE_CIRCLE, SHAPE_SQUARE, SHAPE_TRIANGLE, SHAPE_STAR, SHAPE_HEART,
    // Family & Home & Body & Transport & Nature & Food
    FAMILY_MOTHER, FAMILY_FATHER, FAMILY_BOY, FAMILY_GIRL, FAMILY_GRANDMA,
    HOME_BED, HOME_CHAIR, HOME_DOOR, HOME_LAMP, HOME_CLOCK,
    TRANS_CAR, TRANS_BUS, TRANS_TRAIN, TRANS_BOAT, TRANS_BIKE,
    BODY_EYE, BODY_EAR, BODY_NOSE, BODY_MOUTH, BODY_FOOT,
    NATURE_TREE, NATURE_CLOUD, NATURE_RAIN, NATURE_FLOWER, NATURE_MOUNTAIN,
    FOOD_GRAPES, FOOD_CARROT, FOOD_WATERMELON, FOOD_TOMATO, FOOD_STRAWBERRY,
    // Math & Stories
    BALLOON, STAR_ITEM, CUBE_ITEM, STORY_GARDEN, STORY_MOON, STORY_RAINBOW
}

data class ArabicLetterItem(
    val id: String,
    val letter: String,
    val nameAr: String,
    val isolatedForm: String,
    val initialForm: String,
    val medialForm: String,
    val finalForm: String,
    val exampleWord: String,
    val exampleIllustration: IllustrationKind,
    val phoneticBase: String,
    val audioKey: String,
    val minLevel: LearningLevel,
    val strokes: List<TraceStroke>,
    val initialFormStrokes: List<TraceStroke> = strokes
) {
    fun formText(form: LetterFormType): String = when (form) {
        LetterFormType.ISOLATED -> isolatedForm
        LetterFormType.INITIAL -> initialForm
        LetterFormType.MEDIAL -> medialForm
        LetterFormType.FINAL -> finalForm
    }

    fun withHaraka(haraka: HarakaType): String = "$letter${haraka.mark}"
}

data class SyllableItem(
    val id: String,
    val letter: String,
    val vowelPart: String,
    val combined: String,
    val labelAr: String,
    val audioKey: String,
    val minLevel: LearningLevel
)

data class ReadingWordChallenge(
    val id: String,
    val wordWithTashkeel: String,
    val letters: List<String>,
    val illustration: IllustrationKind,
    val audioKey: String,
    val minLevel: LearningLevel
)

data class SentenceChallenge(
    val id: String,
    val words: List<String>,
    val illustration: IllustrationKind,
    val questionAr: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val audioKey: String,
    val minLevel: LearningLevel
)

data class NumberItem(
    val value: Int,
    val arabicIndic: String,
    val spellingAr: String,
    val illustration: IllustrationKind,
    val audioKey: String,
    val strokes: List<TraceStroke>,
    val minLevel: LearningLevel
)

enum class MathOperation(val symbol: String, val titleAr: String) {
    ADD("+", "الجمع"),
    SUBTRACT("-", "الطرح"),
    COMPARE("؟", "المقارنة")
}

data class MathQuestion(
    val id: String,
    val leftOperand: Int,
    val rightOperand: Int,
    val operation: MathOperation,
    val visualKind: IllustrationKind,
    val options: List<String>,
    val correctOption: String,
    val spokenPromptAr: String
)

enum class WordCategory(val id: String, val titleAr: String, val iconKind: IllustrationKind) {
    ANIMALS("animals", "الحيوانات", IllustrationKind.RABBIT),
    FRUITS_VEG("fruits_veg", "الفواكه والخضروات", IllustrationKind.APPLE),
    COLORS("colors", "الألوان", IllustrationKind.COLOR_RED),
    SHAPES("shapes", "الأشكال", IllustrationKind.SHAPE_STAR),
    FAMILY("family", "أفراد الأسرة", IllustrationKind.FAMILY_MOTHER),
    HOME("home", "أشياء المنزل", IllustrationKind.HOME_LAMP),
    TRANSPORT("transport", "وسائل النقل", IllustrationKind.TRANS_CAR),
    BODY("body", "أجزاء الجسم", IllustrationKind.BODY_EYE),
    NATURE("nature", "الطبيعة والبيئة", IllustrationKind.NATURE_TREE)
}

data class WordEntry(
    val id: String,
    val wordAr: String,
    val category: WordCategory,
    val illustration: IllustrationKind,
    val audioKey: String,
    val minLevel: LearningLevel
)

data class StoryScene(
    val sceneNumber: Int,
    val words: List<String>,
    val illustration: IllustrationKind,
    val audioKey: String
)

data class StoryQuestion(
    val questionAr: String,
    val options: List<String>,
    val correctIndex: Int
)

data class StoryItem(
    val id: String,
    val titleAr: String,
    val minLevel: LearningLevel,
    val coverIllustration: IllustrationKind,
    val scenes: List<StoryScene>,
    val comprehensionQuestions: List<StoryQuestion>
)

enum class BrainGameType(val id: String, val titleAr: String, val subtitleAr: String, val minLevel: LearningLevel) {
    VISUAL_MATCH("visual_match", "مطابقة الصور", "ابحث عن الصورة المطابقة تماماً", LearningLevel.LEVEL_1),
    COLOR_SHAPE_SORT("sort_game", "التصنيف الذكي", "صنّف العناصر حسب اللون أو الشكل", LearningLevel.LEVEL_1),
    MEMORY_CARDS("memory", "لعبة الذاكرة", "اقلب البطاقات وتذكر مواقعها", LearningLevel.LEVEL_2),
    PATTERN_COMPLETE("pattern", "إكمال الأنماط", "اكتشف الشكل الناقص في السلسلة", LearningLevel.LEVEL_2),
    SPOT_DIFFERENCE("spot_diff", "اكتشف الاختلاف", "أي صورة تختلف عن البقية؟", LearningLevel.LEVEL_3),
    ORDER_SHAPES("order_shapes", "ترتيب الأشكال", "رتّب العناصر من الأصغر للأكبر", LearningLevel.LEVEL_3),
    SEQUENCE_EVENTS("sequence_events", "ترتيب الأحداث", "رتّب خطوات القصة المصورة بالترتيب", LearningLevel.LEVEL_4),
    VISUAL_PUZZLE("visual_puzzle", "اللغز البصري", "أكمل الجزء المفقود من الشكل", LearningLevel.LEVEL_4)
}

data class RoomDecorItem(
    val id: String,
    val titleAr: String,
    val costStars: Int,
    val slot: String,
    val illustration: IllustrationKind
)

data class AchievementBadge(
    val id: String,
    val titleAr: String,
    val descriptionAr: String,
    val requiredStars: Int = 0,
    val requiredMasteredLetters: Int = 0,
    val requiredWordsLearned: Int = 0
)

enum class FurfurMood(val labelAr: String) {
    WELCOMING("مرحّب"),
    HAPPY("سعيد"),
    EXPLAINING("يشرح"),
    THINKING("يفكّر"),
    CELEBRATING("يحتفل"),
    ENCOURAGING("يشجّع"),
    PROUD("فخور")
}
