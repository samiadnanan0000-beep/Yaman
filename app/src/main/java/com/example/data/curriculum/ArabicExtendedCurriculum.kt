package com.example.data.curriculum

import com.example.model.AchievementBadge
import com.example.model.IllustrationKind
import com.example.model.LearningLevel
import com.example.model.MathOperation
import com.example.model.MathQuestion
import com.example.model.ReadingWordChallenge
import com.example.model.RoomDecorItem
import com.example.model.SentenceChallenge
import com.example.model.StoryItem
import com.example.model.StoryQuestion
import com.example.model.StoryScene
import com.example.model.SyllableItem
import com.example.model.WordCategory
import com.example.model.WordEntry
import kotlin.random.Random

object ArabicExtendedCurriculum {

    val syllables: List<SyllableItem> = listOf(
        SyllableItem("syl_ba", "بَ", "ا", "بَا", "بَـ + ا = بَا", "syl_ba", LearningLevel.LEVEL_2),
        SyllableItem("syl_bo", "بُ", "و", "بُو", "بُـ + و = بُو", "syl_bo", LearningLevel.LEVEL_2),
        SyllableItem("syl_bi", "بِ", "ي", "بِي", "بِـ + ي = بِي", "syl_bi", LearningLevel.LEVEL_2),
        SyllableItem("syl_ma", "مَ", "ا", "مَا", "مَـ + ا = مَا", "syl_ma", LearningLevel.LEVEL_2),
        SyllableItem("syl_mo", "مُ", "و", "مُو", "مُـ + و = مُو", "syl_mo", LearningLevel.LEVEL_2),
        SyllableItem("syl_mi", "مِ", "ي", "مِي", "مِـ + ي = مِي", "syl_mi", LearningLevel.LEVEL_2),
        SyllableItem("syl_ta", "تَ", "ا", "تَا", "تَـ + ا = تَا", "syl_ta", LearningLevel.LEVEL_2),
        SyllableItem("syl_ra", "رَ", "ا", "رَا", "رَـ + ا = رَا", "syl_ra", LearningLevel.LEVEL_3),
        SyllableItem("syl_sa", "سَ", "ا", "سَا", "سَـ + ا = سَا", "syl_sa", LearningLevel.LEVEL_3),
        SyllableItem("syl_qa", "قَ", "ا", "قَا", "قَـ + ا = قَا", "syl_qa", LearningLevel.LEVEL_3),
        SyllableItem("syl_na", "نَ", "ا", "نَا", "نَـ + ا = نَا", "syl_na", LearningLevel.LEVEL_3),
        SyllableItem("syl_la", "لَ", "ا", "لَا", "لَـ + ا = لَا", "syl_la", LearningLevel.LEVEL_3)
    )

    val readingWords: List<ReadingWordChallenge> = listOf(
        ReadingWordChallenge("rw_asad", "أَسَد", listOf("أَ", "سَ", "د"), IllustrationKind.FOX, "rw_asad", LearningLevel.LEVEL_2),
        ReadingWordChallenge("rw_dub", "دُبّ", listOf("دُ", "بّ"), IllustrationKind.BEAR, "rw_dub", LearningLevel.LEVEL_2),
        ReadingWordChallenge("rw_yad", "يَد", listOf("يَ", "د"), IllustrationKind.HAND, "rw_yad", LearningLevel.LEVEL_2),
        ReadingWordChallenge("rw_qamar", "قَمَر", listOf("قَ", "مَ", "ر"), IllustrationKind.MOON, "rw_qamar", LearningLevel.LEVEL_3),
        ReadingWordChallenge("rw_shams", "شَمْس", listOf("شَ", "مْ", "س"), IllustrationKind.SUN, "rw_shams", LearningLevel.LEVEL_3),
        ReadingWordChallenge("rw_jamal", "جَمَل", listOf("جَ", "مَ", "ل"), IllustrationKind.CAMEL, "rw_jamal", LearningLevel.LEVEL_3),
        ReadingWordChallenge("rw_samak", "سَمَك", listOf("سَ", "مَ", "ك"), IllustrationKind.FISH, "rw_samak", LearningLevel.LEVEL_3),
        ReadingWordChallenge("rw_kitab", "كِتَاب", listOf("كِ", "تَا", "ب"), IllustrationKind.BOOK, "rw_kitab", LearningLevel.LEVEL_3),
        ReadingWordChallenge("rw_mawza", "مَوْز", listOf("مَ", "وْ", "ز"), IllustrationKind.BANANA, "rw_mawza", LearningLevel.LEVEL_3),
        ReadingWordChallenge("rw_warda", "وَرْدَة", listOf("وَ", "رْ", "دَ", "ة"), IllustrationKind.ROSE, "rw_warda", LearningLevel.LEVEL_4),
        ReadingWordChallenge("rw_arnab", "أَرْنَب", listOf("أَ", "رْ", "نَ", "ب"), IllustrationKind.RABBIT, "rw_arnab", LearningLevel.LEVEL_4),
        ReadingWordChallenge("rw_tuffah", "تُفَّاح", listOf("تُ", "فَّا", "ح"), IllustrationKind.APPLE, "rw_tuffah", LearningLevel.LEVEL_4)
    )

    val sentences: List<SentenceChallenge> = listOf(
        SentenceChallenge(
            id = "sent_1",
            words = listOf("أَكَلَ", "الْأَرْنَبُ", "جَزَرَةً"),
            illustration = IllustrationKind.RABBIT,
            questionAr = "مَاذَا أَكَلَ الْأَرْنَبُ؟",
            options = listOf("جَزَرَةً", "تُفَّاحَةً", "سَمَكَةً"),
            correctOptionIndex = 0,
            audioKey = "sent_1",
            minLevel = LearningLevel.LEVEL_3
        ),
        SentenceChallenge(
            id = "sent_2",
            words = listOf("تَسْبَحُ", "السَّمَكَةُ", "فِي", "الْمَاءِ"),
            illustration = IllustrationKind.FISH,
            questionAr = "أَيْنَ تَسْبَحُ السَّمَكَةُ؟",
            options = listOf("فِي السَّمَاءِ", "فِي الْمَاءِ", "عَلَى الشَّجَرَةِ"),
            correctOptionIndex = 1,
            audioKey = "sent_2",
            minLevel = LearningLevel.LEVEL_3
        ),
        SentenceChallenge(
            id = "sent_3",
            words = listOf("تُشْرِقُ", "الشَّمْسُ", "فِي", "الصَّبَاحِ"),
            illustration = IllustrationKind.SUN,
            questionAr = "مَتَى تُشْرِقُ الشَّمْسُ؟",
            options = listOf("فِي اللَّيْلِ", "فِي الصَّبَاحِ", "فِي الْمَسَاءِ"),
            correctOptionIndex = 1,
            audioKey = "sent_3",
            minLevel = LearningLevel.LEVEL_4
        ),
        SentenceChallenge(
            id = "sent_4",
            words = listOf("يَقْرَأُ", "الْوَلَدُ", "كِتَاباً", "مُفِيداً"),
            illustration = IllustrationKind.BOOK,
            questionAr = "مَاذَا يَقْرَأُ الْوَلَدُ؟",
            options = listOf("قَلَماً", "كُرَةً", "كِتَاباً مُفِيداً"),
            correctOptionIndex = 2,
            audioKey = "sent_4",
            minLevel = LearningLevel.LEVEL_4
        )
    )

    val worldWords: List<WordEntry> = listOf(
        // 1. الحيوانات
        WordEntry("w_arnab", "أَرْنَب", WordCategory.ANIMALS, IllustrationKind.RABBIT, "w_arnab", LearningLevel.LEVEL_1),
        WordEntry("w_batta", "بَطَّة", WordCategory.ANIMALS, IllustrationKind.DUCK, "w_batta", LearningLevel.LEVEL_1),
        WordEntry("w_samaka", "سَمَكَة", WordCategory.ANIMALS, IllustrationKind.FISH, "w_samaka", LearningLevel.LEVEL_1),
        WordEntry("w_jamal", "جَمَل", WordCategory.ANIMALS, IllustrationKind.CAMEL, "w_jamal", LearningLevel.LEVEL_2),
        WordEntry("w_zarafa", "زَرَافَة", WordCategory.ANIMALS, IllustrationKind.GIRAFFE, "w_zarafa", LearningLevel.LEVEL_2),
        WordEntry("w_nahla", "نَحْلَة", WordCategory.ANIMALS, IllustrationKind.BEE, "w_nahla", LearningLevel.LEVEL_2),
        // 2. الفواكه والخضروات
        WordEntry("w_tuffaha", "تُفَّاحَة", WordCategory.FRUITS_VEG, IllustrationKind.APPLE, "w_tuffaha", LearningLevel.LEVEL_1),
        WordEntry("w_mawz", "مَوْز", WordCategory.FRUITS_VEG, IllustrationKind.BANANA, "w_mawz", LearningLevel.LEVEL_1),
        WordEntry("w_inab", "عِنَب", WordCategory.FRUITS_VEG, IllustrationKind.FOOD_GRAPES, "w_inab", LearningLevel.LEVEL_1),
        WordEntry("w_jazar", "جَزَر", WordCategory.FRUITS_VEG, IllustrationKind.FOOD_CARROT, "w_jazar", LearningLevel.LEVEL_2),
        WordEntry("w_battikh", "بِطِّيخ", WordCategory.FRUITS_VEG, IllustrationKind.FOOD_WATERMELON, "w_battikh", LearningLevel.LEVEL_2),
        WordEntry("w_farawla", "فَرَاوْلَة", WordCategory.FRUITS_VEG, IllustrationKind.FOOD_STRAWBERRY, "w_farawla", LearningLevel.LEVEL_2),
        // 3. الألوان
        WordEntry("w_ahmar", "أَحْمَر", WordCategory.COLORS, IllustrationKind.COLOR_RED, "w_ahmar", LearningLevel.LEVEL_1),
        WordEntry("w_azraq", "أَزْرَق", WordCategory.COLORS, IllustrationKind.COLOR_BLUE, "w_azraq", LearningLevel.LEVEL_1),
        WordEntry("w_asfar", "أَصْفَر", WordCategory.COLORS, IllustrationKind.COLOR_YELLOW, "w_asfar", LearningLevel.LEVEL_1),
        WordEntry("w_akhdar", "أَخْضَر", WordCategory.COLORS, IllustrationKind.COLOR_GREEN, "w_akhdar", LearningLevel.LEVEL_1),
        WordEntry("w_burtuqali", "بُرْتُقَالِي", WordCategory.COLORS, IllustrationKind.COLOR_ORANGE, "w_burtuqali", LearningLevel.LEVEL_2),
        WordEntry("w_banafsaji", "بَنَفْسَجِي", WordCategory.COLORS, IllustrationKind.COLOR_PURPLE, "w_banafsaji", LearningLevel.LEVEL_2),
        // 4. الأشكال
        WordEntry("w_daira", "دَائِرَة", WordCategory.SHAPES, IllustrationKind.SHAPE_CIRCLE, "w_daira", LearningLevel.LEVEL_1),
        WordEntry("w_murabba", "مُرَبَّع", WordCategory.SHAPES, IllustrationKind.SHAPE_SQUARE, "w_murabba", LearningLevel.LEVEL_1),
        WordEntry("w_muthallath", "مُثَلَّث", WordCategory.SHAPES, IllustrationKind.SHAPE_TRIANGLE, "w_muthallath", LearningLevel.LEVEL_1),
        WordEntry("w_najma", "نَجْمَة", WordCategory.SHAPES, IllustrationKind.SHAPE_STAR, "w_najma", LearningLevel.LEVEL_1),
        WordEntry("w_qalb", "قَلْب", WordCategory.SHAPES, IllustrationKind.SHAPE_HEART, "w_qalb", LearningLevel.LEVEL_2),
        // 5. أفراد الأسرة
        WordEntry("w_umm", "أُمّ", WordCategory.FAMILY, IllustrationKind.FAMILY_MOTHER, "w_umm", LearningLevel.LEVEL_1),
        WordEntry("w_abb", "أَب", WordCategory.FAMILY, IllustrationKind.FAMILY_FATHER, "w_abb", LearningLevel.LEVEL_1),
        WordEntry("w_akh", "أَخ", WordCategory.FAMILY, IllustrationKind.FAMILY_BOY, "w_akh", LearningLevel.LEVEL_2),
        WordEntry("w_ukht", "أُخْت", WordCategory.FAMILY, IllustrationKind.FAMILY_GIRL, "w_ukht", LearningLevel.LEVEL_2),
        WordEntry("w_jadda", "جَدَّة", WordCategory.FAMILY, IllustrationKind.FAMILY_GRANDMA, "w_jadda", LearningLevel.LEVEL_2),
        // 6. أشياء المنزل
        WordEntry("w_sareer", "سَرِير", WordCategory.HOME, IllustrationKind.HOME_BED, "w_sareer", LearningLevel.LEVEL_1),
        WordEntry("w_kursi", "كُرْسِيّ", WordCategory.HOME, IllustrationKind.HOME_CHAIR, "w_kursi", LearningLevel.LEVEL_1),
        WordEntry("w_bab", "بَاب", WordCategory.HOME, IllustrationKind.HOME_DOOR, "w_bab", LearningLevel.LEVEL_1),
        WordEntry("w_misbah", "مِصْبَاح", WordCategory.HOME, IllustrationKind.HOME_LAMP, "w_misbah", LearningLevel.LEVEL_2),
        WordEntry("w_saa", "سَاعَة", WordCategory.HOME, IllustrationKind.HOME_CLOCK, "w_saa", LearningLevel.LEVEL_2),
        // 7. وسائل النقل
        WordEntry("w_sayyara", "سَيَّارَة", WordCategory.TRANSPORT, IllustrationKind.TRANS_CAR, "w_sayyara", LearningLevel.LEVEL_1),
        WordEntry("w_hafila", "حَافِلَة", WordCategory.TRANSPORT, IllustrationKind.TRANS_BUS, "w_hafila", LearningLevel.LEVEL_2),
        WordEntry("w_qitar", "قِطَار", WordCategory.TRANSPORT, IllustrationKind.TRANS_TRAIN, "w_qitar", LearningLevel.LEVEL_2),
        WordEntry("w_qareb", "قَارِب", WordCategory.TRANSPORT, IllustrationKind.TRANS_BOAT, "w_qareb", LearningLevel.LEVEL_2),
        WordEntry("w_darraja", "دَرَّاجَة", WordCategory.TRANSPORT, IllustrationKind.TRANS_BIKE, "w_darraja", LearningLevel.LEVEL_2),
        // 8. أجزاء الجسم
        WordEntry("w_ain", "عَيْن", WordCategory.BODY, IllustrationKind.BODY_EYE, "w_ain", LearningLevel.LEVEL_1),
        WordEntry("w_udhun", "أُذُن", WordCategory.BODY, IllustrationKind.BODY_EAR, "w_udhun", LearningLevel.LEVEL_1),
        WordEntry("w_anf", "أَنْف", WordCategory.BODY, IllustrationKind.BODY_NOSE, "w_anf", LearningLevel.LEVEL_1),
        WordEntry("w_fam", "فَم", WordCategory.BODY, IllustrationKind.BODY_MOUTH, "w_fam", LearningLevel.LEVEL_1),
        WordEntry("w_yad", "يَد", WordCategory.BODY, IllustrationKind.HAND, "w_yad", LearningLevel.LEVEL_1),
        WordEntry("w_qadam", "قَدَم", WordCategory.BODY, IllustrationKind.BODY_FOOT, "w_qadam", LearningLevel.LEVEL_2),
        // 9. الطبيعة والبيئة
        WordEntry("w_shajara", "شَجَرَة", WordCategory.NATURE, IllustrationKind.NATURE_TREE, "w_shajara", LearningLevel.LEVEL_1),
        WordEntry("w_sahaba", "سَحَابَة", WordCategory.NATURE, IllustrationKind.NATURE_CLOUD, "w_sahaba", LearningLevel.LEVEL_1),
        WordEntry("w_matar", "مَطَر", WordCategory.NATURE, IllustrationKind.NATURE_RAIN, "w_matar", LearningLevel.LEVEL_2),
        WordEntry("w_zahra", "زَهْرَة", WordCategory.NATURE, IllustrationKind.NATURE_FLOWER, "w_zahra", LearningLevel.LEVEL_1),
        WordEntry("w_jabal", "جَبَل", WordCategory.NATURE, IllustrationKind.NATURE_MOUNTAIN, "w_jabal", LearningLevel.LEVEL_2)
    )

    val stories: List<StoryItem> = listOf(
        StoryItem(
            id = "story_1",
            titleAr = "فَرْفُور وَالأَلْوَانُ السَّعِيدَةُ",
            minLevel = LearningLevel.LEVEL_1,
            coverIllustration = IllustrationKind.STORY_RAINBOW,
            scenes = listOf(
                StoryScene(1, listOf("خَرَجَ", "فَرْفُور", "فِي", "الصَّبَاحِ", "الْجَمِيلِ"), IllustrationKind.STORY_GARDEN, "story1_s1"),
                StoryScene(2, listOf("رَأَى", "زَهْرَةً", "حَمْرَاءَ", "وَسَمَاءً", "زَرْقَاءَ"), IllustrationKind.NATURE_FLOWER, "story1_s2"),
                StoryScene(3, listOf("ظَهَرَ", "قَوْسُ", "أَلْوَانٍ", "زَاهٍ", "بَعْدَ", "الْمَطَرِ"), IllustrationKind.STORY_RAINBOW, "story1_s3"),
                StoryScene(4, listOf("فَرِحَ", "فَرْفُور", "وَشَكَرَ", "اللَّهَ", "عَلَى", "الْجَمَالِ"), IllustrationKind.SUN, "story1_s4")
            ),
            comprehensionQuestions = listOf(
                StoryQuestion("مَتَى خَرَجَ فَرْفُور؟", listOf("فِي الصَّبَاحِ", "فِي مُنْتَصَفِ اللَّيْلِ", "فِي الشِّتَاءِ"), 0),
                StoryQuestion("مَاذَا ظَهَرَ بَعْدَ الْمَطَرِ؟", listOf("قَوْسُ أَلْوَانٍ", "سَيَّارَةٌ", "قِطَارٌ"), 0)
            )
        ),
        StoryItem(
            id = "story_2",
            titleAr = "الْأَرْنَبُ وَالتُّفَّاحَةُ",
            minLevel = LearningLevel.LEVEL_2,
            coverIllustration = IllustrationKind.RABBIT,
            scenes = listOf(
                StoryScene(1, listOf("كَانَ", "الْأَرْنَبُ", "الصَّغِيرُ", "يَبْحَثُ", "عَنِ", "الطَّعَامِ"), IllustrationKind.RABBIT, "story2_s1"),
                StoryScene(2, listOf("وَجَدَ", "شَجَرَةً", "عَلَيْهَا", "تُفَّاحٌ", "أَحْمَرُ", "لَذِيذٌ"), IllustrationKind.APPLE, "story2_s2"),
                StoryScene(3, listOf("تَقَاسَمَ", "الْأَرْنَبُ", "التُّفَّاحَةَ", "مَعَ", "صَدِيقَتِهِ", "الْبَطَّةِ"), IllustrationKind.DUCK, "story2_s3"),
                StoryScene(4, listOf("الْمُشَارَكَةُ", "تَجْعَلُ", "الْجَمِيعَ", "سُعَدَاءَ", "دَائِماً"), IllustrationKind.STORY_GARDEN, "story2_s4")
            ),
            comprehensionQuestions = listOf(
                StoryQuestion("مَاذَا وَجَدَ الْأَرْنَبُ عَلَى الشَّجَرَةِ؟", listOf("تُفَّاحاً أَحْمَرَ", "مَوْزاً", "سَمَكاً"), 0),
                StoryQuestion("مَعَ مَنْ تَقَاسَمَ التُّفَّاحَةَ؟", listOf("مَعَ الْبَطَّةِ", "مَعَ السَّيَّارَةِ", "مَعَ الْقَمَرِ"), 0)
            )
        ),
        StoryItem(
            id = "story_3",
            titleAr = "رِحْلَةُ النَّحْلَةِ النَّشِيطَةِ",
            minLevel = LearningLevel.LEVEL_3,
            coverIllustration = IllustrationKind.BEE,
            scenes = listOf(
                StoryScene(1, listOf("تَسْتَيْقِظُ", "النَّحْلَةُ", "بَاكِراً", "كُلَّ", "يَوْمٍ", "بِنَشَاطٍ"), IllustrationKind.BEE, "story3_s1"),
                StoryScene(2, listOf("تَتَنَقَّلُ", "بَيْنَ", "الْأَزْهَارِ", "لِتَجْمَعَ", "الرَّحِيقَ", "الْحُلْوَ"), IllustrationKind.ROSE, "story3_s2"),
                StoryScene(3, listOf("تَصْنَعُ", "النَّحْلَةُ", "عَسَلاً", "مُفِيداً", "لِلنَّاسِ"), IllustrationKind.NATURE_TREE, "story3_s3"),
                StoryScene(4, listOf("النَّظَامُ", "وَالْعَمَلُ", "الْجَادُّ", "يُحَقِّقَانِ", "النَّجَاحَ"), IllustrationKind.SUN, "story3_s4")
            ),
            comprehensionQuestions = listOf(
                StoryQuestion("مَاذَا تَجْمَعُ النَّحْلَةُ مِنَ الْأَزْهَارِ؟", listOf("الرَّحِيقَ", "الْحِجَارَةَ", "الثَّلْجَ"), 0),
                StoryQuestion("مَاذَا تَصْنَعُ النَّحْلَةُ؟", listOf("عَسَلاً مُفِيداً", "كِتَاباً", "قَارِباً"), 0)
            )
        ),
        StoryItem(
            id = "story_4",
            titleAr = "حِكَايَةُ الْقَمَرِ وَالنُّجُومِ",
            minLevel = LearningLevel.LEVEL_4,
            coverIllustration = IllustrationKind.STORY_MOON,
            scenes = listOf(
                StoryScene(1, listOf("فِي", "مَسَاءٍ", "هَادِئٍ", "طَلَعَ", "الْقَمَرُ", "فِي", "السَّمَاءِ"), IllustrationKind.STORY_MOON, "story4_s1"),
                StoryScene(2, listOf("سَأَلَتْ", "نَجْمَةٌ", "صَغِيرَةٌ:", "كَيْفَ", "نُضِيءُ", "الظَّلَامَ؟"), IllustrationKind.STAR_ITEM, "story4_s2"),
                StoryScene(3, listOf("قَالَ", "الْقَمَرُ:", "عِنْدَمَا", "نَتَعَاوَنُ", "مَعاً", "يَزْدَادُ", "النُّورُ"), IllustrationKind.MOON, "story4_s3"),
                StoryScene(4, listOf("أَضَاءَتِ", "النُّجُومُ", "وَفَرِحَ", "الْجَمِيعُ", "بِالتَّعَاوُنِ", "الْجَمِيلِ"), IllustrationKind.STORY_MOON, "story4_s4")
            ),
            comprehensionQuestions = listOf(
                StoryQuestion("مَتَى طَلَعَ الْقَمَرُ؟", listOf("فِي مَسَاءٍ هَادِئٍ", "فِي الظُّهْرِ", "تَحْتَ الْأَرْضِ"), 0),
                StoryQuestion("مَا الدَّرْسُ الْمُسْتَفَادُ مِنَ الْقِصَّةِ؟", listOf("التَّعَاوُنُ يَزِيدُ النُّورَ وَالنَّجَاحَ", "الْبُكَاءُ", "الْكَسَلُ"), 0)
            )
        )
    )

    val roomDecorCatalog: List<RoomDecorItem> = listOf(
        RoomDecorItem("decor_lamp", "مِصْبَاحُ النُّجُوم", 3, "light", IllustrationKind.HOME_LAMP),
        RoomDecorItem("decor_books", "مَكْتَبَةُ الْحُرُوف", 5, "shelf", IllustrationKind.BOOK),
        RoomDecorItem("decor_flower", "زَهْرِيَّةُ الْبُسْتَان", 6, "table", IllustrationKind.NATURE_FLOWER),
        RoomDecorItem("decor_clock", "سَاعَةُ الْحَدِيقَة", 8, "wall", IllustrationKind.HOME_CLOCK),
        RoomDecorItem("decor_moon", "لَوْحَةُ الْقَمَر", 10, "art", IllustrationKind.MOON),
        RoomDecorItem("decor_train", "قِطَارُ الْأَلْعَاب", 12, "floor", IllustrationKind.TRANS_TRAIN),
        RoomDecorItem("decor_butterfly", "زِينَةُ الْفَرَاشَات", 15, "window", IllustrationKind.BUTTERFLY),
        RoomDecorItem("decor_rocket", "صَارُوخُ الْفَضَاء", 18, "corner", IllustrationKind.ROCKET)
    )

    val badgesCatalog: List<AchievementBadge> = listOf(
        AchievementBadge("badge_first_star", "النَّجْمَةُ الْأُولَى", "أَكْمَلْتَ أَوَّلَ نَشَاطٍ بِنجَاحٍ!", requiredStars = 1),
        AchievementBadge("badge_letter_explorer", "مُسْتَكْشِفُ الْحُرُوف", "أَتْقَنْتَ ٥ حُرُوفٍ عَرَبِيَّةٍ", requiredMasteredLetters = 5),
        AchievementBadge("badge_letter_master", "بَطَلُ الْأَبْجَدِيَّة", "أَتْقَنْتَ ١٤ حَرْفاً عَرَبِيّاً", requiredMasteredLetters = 14),
        AchievementBadge("badge_word_collector", "جَامِعُ الْكَلِمَات", "تَعَلَّمْتَ ٨ كَلِمَاتٍ جَدِيدَةً", requiredWordsLearned = 8),
        AchievementBadge("badge_star_20", "نَجْمُ الْبُسْتَان", "جَمَعْتَ ٢٠ نَجْمَةً مُضِيئَةً", requiredStars = 20),
        AchievementBadge("badge_star_50", "عَبْقَرِيُّ بُسْتَانِ التَّعَلُّم", "جَمَعْتَ ٥٠ نَجْمَةً رَائِعَةً", requiredStars = 50)
    )

    fun generateMathQuestion(level: LearningLevel, useArabicIndic: Boolean, random: Random = Random.Default): MathQuestion {
        val maxVal = when (level) {
            LearningLevel.LEVEL_1 -> 5
            LearningLevel.LEVEL_2 -> 10
            LearningLevel.LEVEL_3 -> 15
            LearningLevel.LEVEL_4 -> 20
        }
        val op = when (level) {
            LearningLevel.LEVEL_1 -> MathOperation.ADD
            LearningLevel.LEVEL_2 -> if (random.nextBoolean()) MathOperation.ADD else MathOperation.SUBTRACT
            LearningLevel.LEVEL_3, LearningLevel.LEVEL_4 -> MathOperation.entries[random.nextInt(3)]
        }
        val visuals = listOf(IllustrationKind.APPLE, IllustrationKind.STAR_ITEM, IllustrationKind.BALLOON)
        val visual = visuals[random.nextInt(visuals.size)]

        return when (op) {
            MathOperation.ADD -> {
                val a = random.nextInt(1, (maxVal / 2).coerceAtLeast(2) + 1)
                val b = random.nextInt(1, (maxVal - a).coerceAtLeast(1) + 1)
                val ans = a + b
                val distractors = generateNumberOptions(ans, 1..maxVal, random)
                MathQuestion(
                    id = "m_${a}_p_${b}_${random.nextInt(999)}",
                    leftOperand = a,
                    rightOperand = b,
                    operation = op,
                    visualKind = visual,
                    options = distractors.map { ArabicLettersCurriculum.formatNumber(it, useArabicIndic) },
                    correctOption = ArabicLettersCurriculum.formatNumber(ans, useArabicIndic),
                    spokenPromptAr = "كَمْ يُسَاوِي ${ArabicLettersCurriculum.formatNumber(a, true)} زَائِد ${ArabicLettersCurriculum.formatNumber(b, true)}؟"
                )
            }
            MathOperation.SUBTRACT -> {
                val a = random.nextInt(2, maxVal + 1)
                val b = random.nextInt(1, a)
                val ans = a - b
                val distractors = generateNumberOptions(ans, 0..maxVal, random)
                MathQuestion(
                    id = "m_${a}_s_${b}_${random.nextInt(999)}",
                    leftOperand = a,
                    rightOperand = b,
                    operation = op,
                    visualKind = visual,
                    options = distractors.map { ArabicLettersCurriculum.formatNumber(it, useArabicIndic) },
                    correctOption = ArabicLettersCurriculum.formatNumber(ans, useArabicIndic),
                    spokenPromptAr = "كَمْ يُسَاوِي ${ArabicLettersCurriculum.formatNumber(a, true)} نَاقِص ${ArabicLettersCurriculum.formatNumber(b, true)}؟"
                )
            }
            MathOperation.COMPARE -> {
                val a = random.nextInt(1, maxVal + 1)
                val b = random.nextInt(1, maxVal + 1)
                val ans = when {
                    a > b -> "أَكْبَر"
                    a < b -> "أَصْغَر"
                    else -> "يُسَاوِي"
                }
                MathQuestion(
                    id = "m_${a}_c_${b}_${random.nextInt(999)}",
                    leftOperand = a,
                    rightOperand = b,
                    operation = op,
                    visualKind = visual,
                    options = listOf("أَكْبَر", "أَصْغَر", "يُسَاوِي"),
                    correctOption = ans,
                    spokenPromptAr = "هَلِ الْعَدَدُ ${ArabicLettersCurriculum.formatNumber(a, true)} أَكْبَر أَمْ أَصْغَر أَمْ يُسَاوِي ${ArabicLettersCurriculum.formatNumber(b, true)}؟"
                )
            }
        }
    }

    private fun generateNumberOptions(correct: Int, range: IntRange, random: Random): List<Int> {
        val set = linkedSetOf(correct)
        var guard = 0
        while (set.size < 3 && guard < 40) {
            guard++
            val candidate = (correct + random.nextInt(-3, 4)).coerceIn(range.first, range.last)
            set.add(candidate)
        }
        while (set.size < 3) {
            set.add(random.nextInt(range.first, range.last + 1))
        }
        return set.toList().shuffled(random)
    }
}
