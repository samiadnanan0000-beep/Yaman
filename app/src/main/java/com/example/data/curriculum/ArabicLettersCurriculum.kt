package com.example.data.curriculum

import com.example.model.ArabicLetterItem
import com.example.model.IllustrationKind
import com.example.model.LearningLevel
import com.example.model.NumberItem
import com.example.model.TracePoint
import com.example.model.TraceStroke

object ArabicLettersCurriculum {

    // Reusable normalized stroke templates (0f..1f canvas coordinates)
    private fun alifStrokes() = listOf(
        TraceStroke(listOf(TracePoint(0.50f, 0.22f), TracePoint(0.50f, 0.50f), TracePoint(0.50f, 0.78f))),
        TraceStroke(listOf(TracePoint(0.56f, 0.14f), TracePoint(0.44f, 0.14f), TracePoint(0.55f, 0.19f)))
    )

    private fun boatStrokes(dots: List<TracePoint>) = buildList {
        add(
            TraceStroke(
                listOf(
                    TracePoint(0.78f, 0.44f),
                    TracePoint(0.74f, 0.62f),
                    TracePoint(0.50f, 0.66f),
                    TracePoint(0.26f, 0.62f),
                    TracePoint(0.22f, 0.44f)
                )
            )
        )
        dots.forEach { d -> add(TraceStroke(listOf(d), isDot = true)) }
    }

    private fun initialToothStrokes(dots: List<TracePoint>) = buildList {
        add(TraceStroke(listOf(TracePoint(0.74f, 0.40f), TracePoint(0.74f, 0.62f), TracePoint(0.28f, 0.62f))))
        dots.forEach { d -> add(TraceStroke(listOf(d), isDot = true)) }
    }

    private fun jeemFamilyStrokes(dot: TracePoint? = null) = buildList {
        add(
            TraceStroke(
                listOf(
                    TracePoint(0.32f, 0.30f),
                    TracePoint(0.68f, 0.30f),
                    TracePoint(0.48f, 0.46f),
                    TracePoint(0.34f, 0.64f),
                    TracePoint(0.54f, 0.78f),
                    TracePoint(0.72f, 0.72f)
                )
            )
        )
        if (dot != null) add(TraceStroke(listOf(dot), isDot = true))
    }

    private fun dalFamilyStrokes(dot: TracePoint? = null) = buildList {
        add(TraceStroke(listOf(TracePoint(0.56f, 0.30f), TracePoint(0.70f, 0.50f), TracePoint(0.66f, 0.68f), TracePoint(0.34f, 0.68f))))
        if (dot != null) add(TraceStroke(listOf(dot), isDot = true))
    }

    private fun raFamilyStrokes(dot: TracePoint? = null) = buildList {
        add(TraceStroke(listOf(TracePoint(0.66f, 0.36f), TracePoint(0.62f, 0.58f), TracePoint(0.46f, 0.74f), TracePoint(0.28f, 0.76f))))
        if (dot != null) add(TraceStroke(listOf(dot), isDot = true))
    }

    private fun seenFamilyStrokes(dots: List<TracePoint> = emptyList()) = buildList {
        add(
            TraceStroke(
                listOf(
                    TracePoint(0.80f, 0.42f),
                    TracePoint(0.74f, 0.56f),
                    TracePoint(0.66f, 0.42f),
                    TracePoint(0.58f, 0.56f),
                    TracePoint(0.50f, 0.42f),
                    TracePoint(0.44f, 0.72f),
                    TracePoint(0.28f, 0.74f),
                    TracePoint(0.22f, 0.52f)
                )
            )
        )
        dots.forEach { d -> add(TraceStroke(listOf(d), isDot = true)) }
    }

    private fun sadFamilyStrokes(dot: TracePoint? = null) = buildList {
        add(
            TraceStroke(
                listOf(
                    TracePoint(0.52f, 0.54f),
                    TracePoint(0.70f, 0.40f),
                    TracePoint(0.82f, 0.52f),
                    TracePoint(0.60f, 0.58f),
                    TracePoint(0.46f, 0.56f),
                    TracePoint(0.36f, 0.76f),
                    TracePoint(0.20f, 0.70f),
                    TracePoint(0.20f, 0.50f)
                )
            )
        )
        if (dot != null) add(TraceStroke(listOf(dot), isDot = true))
    }

    private fun taFamilyStrokes(dot: TracePoint? = null) = buildList {
        add(
            TraceStroke(
                listOf(
                    TracePoint(0.34f, 0.62f),
                    TracePoint(0.58f, 0.44f),
                    TracePoint(0.78f, 0.56f),
                    TracePoint(0.58f, 0.66f),
                    TracePoint(0.24f, 0.66f)
                )
            )
        )
        add(TraceStroke(listOf(TracePoint(0.46f, 0.22f), TracePoint(0.46f, 0.62f))))
        if (dot != null) add(TraceStroke(listOf(dot), isDot = true))
    }

    private fun ainFamilyStrokes(dot: TracePoint? = null) = buildList {
        add(
            TraceStroke(
                listOf(
                    TracePoint(0.64f, 0.28f),
                    TracePoint(0.44f, 0.32f),
                    TracePoint(0.48f, 0.46f),
                    TracePoint(0.68f, 0.46f),
                    TracePoint(0.42f, 0.60f),
                    TracePoint(0.44f, 0.78f),
                    TracePoint(0.70f, 0.76f)
                )
            )
        )
        if (dot != null) add(TraceStroke(listOf(dot), isDot = true))
    }

    private fun faQafStrokes(dots: List<TracePoint>, deepBowl: Boolean) = buildList {
        add(
            TraceStroke(
                listOf(
                    TracePoint(0.72f, 0.38f),
                    TracePoint(0.60f, 0.32f),
                    TracePoint(0.64f, 0.48f),
                    TracePoint(0.76f, 0.54f),
                    TracePoint(0.56f, if (deepBowl) 0.74f else 0.62f),
                    TracePoint(0.30f, if (deepBowl) 0.74f else 0.62f),
                    TracePoint(0.24f, 0.48f)
                )
            )
        )
        dots.forEach { d -> add(TraceStroke(listOf(d), isDot = true)) }
    }

    private fun kafStrokes() = listOf(
        TraceStroke(listOf(TracePoint(0.74f, 0.24f), TracePoint(0.74f, 0.68f), TracePoint(0.30f, 0.68f), TracePoint(0.26f, 0.54f))),
        TraceStroke(listOf(TracePoint(0.56f, 0.40f), TracePoint(0.46f, 0.48f), TracePoint(0.56f, 0.52f)))
    )

    private fun lamStrokes() = listOf(
        TraceStroke(listOf(TracePoint(0.66f, 0.22f), TracePoint(0.66f, 0.68f), TracePoint(0.50f, 0.78f), TracePoint(0.32f, 0.72f), TracePoint(0.30f, 0.54f)))
    )

    private fun meemStrokes() = listOf(
        TraceStroke(listOf(TracePoint(0.52f, 0.36f), TracePoint(0.68f, 0.36f), TracePoint(0.68f, 0.52f), TracePoint(0.46f, 0.52f), TracePoint(0.36f, 0.60f), TracePoint(0.36f, 0.80f)))
    )

    private fun noonStrokes() = listOf(
        TraceStroke(listOf(TracePoint(0.74f, 0.42f), TracePoint(0.68f, 0.70f), TracePoint(0.50f, 0.76f), TracePoint(0.32f, 0.70f), TracePoint(0.26f, 0.42f))),
        TraceStroke(listOf(TracePoint(0.50f, 0.32f)), isDot = true)
    )

    private fun haStrokes() = listOf(
        TraceStroke(listOf(TracePoint(0.48f, 0.34f), TracePoint(0.68f, 0.44f), TracePoint(0.66f, 0.66f), TracePoint(0.34f, 0.66f), TracePoint(0.36f, 0.46f), TracePoint(0.54f, 0.48f)))
    )

    private fun wawStrokes() = listOf(
        TraceStroke(listOf(TracePoint(0.64f, 0.36f), TracePoint(0.50f, 0.34f), TracePoint(0.48f, 0.48f), TracePoint(0.64f, 0.52f), TracePoint(0.54f, 0.70f), TracePoint(0.34f, 0.76f)))
    )

    private fun yaStrokes() = listOf(
        TraceStroke(listOf(TracePoint(0.64f, 0.34f), TracePoint(0.46f, 0.36f), TracePoint(0.66f, 0.52f), TracePoint(0.68f, 0.72f), TracePoint(0.46f, 0.78f), TracePoint(0.26f, 0.68f), TracePoint(0.28f, 0.50f))),
        TraceStroke(listOf(TracePoint(0.44f, 0.86f)), isDot = true),
        TraceStroke(listOf(TracePoint(0.56f, 0.86f)), isDot = true)
    )

    val allLetters: List<ArabicLetterItem> = listOf(
        ArabicLetterItem("alif", "أ", "أَلِف", "أ", "أ", "ـأ", "ـأ", "أَرْنَب", IllustrationKind.RABBIT, "أ", "ltr_alif", LearningLevel.LEVEL_1, alifStrokes()),
        ArabicLetterItem("ba", "ب", "بَاء", "ب", "بـ", "ـبـ", "ـب", "بَطَّة", IllustrationKind.DUCK, "ب", "ltr_ba", LearningLevel.LEVEL_1, boatStrokes(listOf(TracePoint(0.50f, 0.78f))), initialToothStrokes(listOf(TracePoint(0.68f, 0.74f)))),
        ArabicLetterItem("ta", "ت", "تَاء", "ت", "تـ", "ـتـ", "ـت", "تُفَّاحَة", IllustrationKind.APPLE, "ت", "ltr_ta", LearningLevel.LEVEL_1, boatStrokes(listOf(TracePoint(0.44f, 0.44f), TracePoint(0.56f, 0.44f))), initialToothStrokes(listOf(TracePoint(0.62f, 0.34f), TracePoint(0.74f, 0.34f)))),
        ArabicLetterItem("tha", "ث", "ثَاء", "ث", "ثـ", "ـثـ", "ـث", "ثَعْلَب", IllustrationKind.FOX, "ث", "ltr_tha", LearningLevel.LEVEL_1, boatStrokes(listOf(TracePoint(0.44f, 0.46f), TracePoint(0.56f, 0.46f), TracePoint(0.50f, 0.36f))), initialToothStrokes(listOf(TracePoint(0.62f, 0.36f), TracePoint(0.74f, 0.36f), TracePoint(0.68f, 0.26f)))),
        ArabicLetterItem("jeem", "ج", "جِيم", "ج", "جـ", "ـجـ", "ـج", "جَمَل", IllustrationKind.CAMEL, "ج", "ltr_jeem", LearningLevel.LEVEL_1, jeemFamilyStrokes(TracePoint(0.52f, 0.60f))),
        ArabicLetterItem("haa", "ح", "حَاء", "ح", "حـ", "ـحـ", "ـح", "حِصَان", IllustrationKind.HORSE, "ح", "ltr_haa", LearningLevel.LEVEL_1, jeemFamilyStrokes(null)),
        ArabicLetterItem("khaa", "خ", "خَاء", "خ", "خـ", "ـخـ", "ـخ", "خَرُوف", IllustrationKind.SHEEP, "خ", "ltr_khaa", LearningLevel.LEVEL_1, jeemFamilyStrokes(TracePoint(0.50f, 0.18f))),
        ArabicLetterItem("dal", "د", "دَال", "د", "د", "ـد", "ـد", "دُبّ", IllustrationKind.BEAR, "د", "ltr_dal", LearningLevel.LEVEL_1, dalFamilyStrokes(null)),
        ArabicLetterItem("thal", "ذ", "ذَال", "ذ", "ذ", "ـذ", "ـذ", "ذِئْب", IllustrationKind.WOLF, "ذ", "ltr_thal", LearningLevel.LEVEL_1, dalFamilyStrokes(TracePoint(0.56f, 0.18f))),
        ArabicLetterItem("ra", "ر", "رَاء", "ر", "ر", "ـر", "ـر", "رُمَّان", IllustrationKind.POMEGRANATE, "ر", "ltr_ra", LearningLevel.LEVEL_1, raFamilyStrokes(null)),
        ArabicLetterItem("zay", "ز", "زَاي", "ز", "ز", "ـز", "ـز", "زَرَافَة", IllustrationKind.GIRAFFE, "ز", "ltr_zay", LearningLevel.LEVEL_1, raFamilyStrokes(TracePoint(0.66f, 0.24f))),
        ArabicLetterItem("seen", "س", "سِين", "س", "سـ", "ـسـ", "ـس", "سَمَكَة", IllustrationKind.FISH, "س", "ltr_seen", LearningLevel.LEVEL_1, seenFamilyStrokes()),
        ArabicLetterItem("sheen", "ش", "شِين", "ش", "شـ", "ـشـ", "ـش", "شَمْس", IllustrationKind.SUN, "ش", "ltr_sheen", LearningLevel.LEVEL_1, seenFamilyStrokes(listOf(TracePoint(0.60f, 0.30f), TracePoint(0.72f, 0.30f), TracePoint(0.66f, 0.20f)))),
        ArabicLetterItem("sad", "ص", "صَاد", "ص", "صـ", "ـصـ", "ـص", "صَارُوخ", IllustrationKind.ROCKET, "ص", "ltr_sad", LearningLevel.LEVEL_2, sadFamilyStrokes(null)),
        ArabicLetterItem("dad", "ض", "ضَاد", "ض", "ضـ", "ـضـ", "ـض", "ضِفْدَع", IllustrationKind.FROG, "ض", "ltr_dad", LearningLevel.LEVEL_2, sadFamilyStrokes(TracePoint(0.68f, 0.26f))),
        ArabicLetterItem("taa", "ط", "طَاء", "ط", "طـ", "ـطـ", "ـط", "طَائِرَة", IllustrationKind.AIRPLANE, "ط", "ltr_taa", LearningLevel.LEVEL_2, taFamilyStrokes(null)),
        ArabicLetterItem("dhaa", "ظ", "ظَاء", "ظ", "ظـ", "ـظـ", "ـظ", "ظَرْف", IllustrationKind.ENVELOPE, "ظ", "ltr_dhaa", LearningLevel.LEVEL_2, taFamilyStrokes(TracePoint(0.70f, 0.32f))),
        ArabicLetterItem("ain", "ع", "عَيْن", "ع", "عـ", "ـعـ", "ـع", "عُصْفُور", IllustrationKind.BIRD, "ع", "ltr_ain", LearningLevel.LEVEL_2, ainFamilyStrokes(null)),
        ArabicLetterItem("ghain", "غ", "غَيْن", "غ", "غـ", "ـغـ", "ـغ", "غَزَالَة", IllustrationKind.GAZELLE, "غ", "ltr_ghain", LearningLevel.LEVEL_2, ainFamilyStrokes(TracePoint(0.54f, 0.18f))),
        ArabicLetterItem("fa", "ف", "فَاء", "ف", "فـ", "ـفـ", "ـف", "فَرَاشَة", IllustrationKind.BUTTERFLY, "ف", "ltr_fa", LearningLevel.LEVEL_2, faQafStrokes(listOf(TracePoint(0.66f, 0.22f)), false)),
        ArabicLetterItem("qaf", "ق", "قَاف", "ق", "قـ", "ـقـ", "ـق", "قَمَر", IllustrationKind.MOON, "ق", "ltr_qaf", LearningLevel.LEVEL_2, faQafStrokes(listOf(TracePoint(0.58f, 0.20f), TracePoint(0.72f, 0.20f)), true)),
        ArabicLetterItem("kaf", "ك", "كَاف", "ك", "كـ", "ـكـ", "ـك", "كِتَاب", IllustrationKind.BOOK, "ك", "ltr_kaf", LearningLevel.LEVEL_2, kafStrokes()),
        ArabicLetterItem("lam", "ل", "لَام", "ل", "لـ", "ـلـ", "ـل", "لَيْمُون", IllustrationKind.LEMON, "ل", "ltr_lam", LearningLevel.LEVEL_2, lamStrokes()),
        ArabicLetterItem("meem", "م", "مِيم", "م", "مـ", "ـمـ", "ـم", "مَوْز", IllustrationKind.BANANA, "م", "ltr_meem", LearningLevel.LEVEL_1, meemStrokes()),
        ArabicLetterItem("noon", "ن", "نُون", "ن", "نـ", "ـنـ", "ـن", "نَحْلَة", IllustrationKind.BEE, "ن", "ltr_noon", LearningLevel.LEVEL_1, noonStrokes()),
        ArabicLetterItem("ha", "ه", "هَاء", "ه", "هـ", "ـهـ", "ـه", "هِلَال", IllustrationKind.CRESCENT, "ه", "ltr_ha", LearningLevel.LEVEL_2, haStrokes()),
        ArabicLetterItem("waw", "و", "وَاو", "و", "و", "ـو", "ـو", "وَرْدَة", IllustrationKind.ROSE, "و", "ltr_waw", LearningLevel.LEVEL_1, wawStrokes()),
        ArabicLetterItem("ya", "ي", "يَاء", "ي", "يـ", "ـيـ", "ـي", "يَد", IllustrationKind.HAND, "ي", "ltr_ya", LearningLevel.LEVEL_1, yaStrokes())
    )

    private fun digitStrokes(n: Int): List<TraceStroke> = when (n) {
        0 -> listOf(TraceStroke(listOf(TracePoint(0.50f, 0.24f), TracePoint(0.70f, 0.38f), TracePoint(0.70f, 0.64f), TracePoint(0.50f, 0.78f), TracePoint(0.30f, 0.64f), TracePoint(0.30f, 0.38f), TracePoint(0.50f, 0.24f))))
        1 -> listOf(TraceStroke(listOf(TracePoint(0.38f, 0.34f), TracePoint(0.52f, 0.22f), TracePoint(0.52f, 0.78f))))
        2 -> listOf(TraceStroke(listOf(TracePoint(0.32f, 0.34f), TracePoint(0.50f, 0.22f), TracePoint(0.68f, 0.36f), TracePoint(0.34f, 0.76f), TracePoint(0.70f, 0.76f))))
        3 -> listOf(TraceStroke(listOf(TracePoint(0.34f, 0.26f), TracePoint(0.64f, 0.30f), TracePoint(0.46f, 0.48f), TracePoint(0.66f, 0.64f), TracePoint(0.34f, 0.76f))))
        4 -> listOf(TraceStroke(listOf(TracePoint(0.60f, 0.76f), TracePoint(0.60f, 0.24f), TracePoint(0.30f, 0.58f), TracePoint(0.72f, 0.58f))))
        5 -> listOf(TraceStroke(listOf(TracePoint(0.66f, 0.24f), TracePoint(0.36f, 0.24f), TracePoint(0.36f, 0.48f), TracePoint(0.64f, 0.52f), TracePoint(0.64f, 0.74f), TracePoint(0.34f, 0.74f))))
        6 -> listOf(TraceStroke(listOf(TracePoint(0.62f, 0.24f), TracePoint(0.36f, 0.44f), TracePoint(0.34f, 0.70f), TracePoint(0.56f, 0.78f), TracePoint(0.68f, 0.60f), TracePoint(0.42f, 0.54f))))
        7 -> listOf(TraceStroke(listOf(TracePoint(0.30f, 0.24f), TracePoint(0.70f, 0.24f), TracePoint(0.46f, 0.78f))))
        8 -> listOf(TraceStroke(listOf(TracePoint(0.50f, 0.48f), TracePoint(0.66f, 0.34f), TracePoint(0.50f, 0.22f), TracePoint(0.34f, 0.34f), TracePoint(0.50f, 0.48f), TracePoint(0.68f, 0.64f), TracePoint(0.50f, 0.78f), TracePoint(0.32f, 0.64f), TracePoint(0.50f, 0.48f))))
        9 -> listOf(TraceStroke(listOf(TracePoint(0.64f, 0.42f), TracePoint(0.48f, 0.22f), TracePoint(0.34f, 0.38f), TracePoint(0.54f, 0.50f), TracePoint(0.66f, 0.44f), TracePoint(0.60f, 0.78f))))
        else -> listOf(
            TraceStroke(listOf(TracePoint(0.34f, 0.24f), TracePoint(0.34f, 0.76f))),
            TraceStroke(listOf(TracePoint(0.56f, 0.24f), TracePoint(0.74f, 0.40f), TracePoint(0.74f, 0.64f), TracePoint(0.56f, 0.76f), TracePoint(0.56f, 0.24f)))
        )
    }

    private val numberSpellings = listOf(
        "صِفْر", "وَاحِد", "اِثْنَان", "ثَلَاثَة", "أَرْبَعَة",
        "خَمْسَة", "سِتَّة", "سَبْعَة", "ثَمَانِيَة", "تِسْعَة",
        "عَشَرَة", "أَحَدَ عَشَر", "اِثْنَا عَشَر", "ثَلَاثَةَ عَشَر", "أَرْبَعَةَ عَشَر",
        "خَمْسَةَ عَشَر", "سِتَّةَ عَشَر", "سَبْعَةَ عَشَر", "ثَمَانِيَةَ عَشَر", "تِسْعَةَ عَشَر",
        "عِشْرُون"
    )

    private val arabicIndicDigits = arrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    fun toArabicIndic(value: Int): String =
        value.toString().map { ch ->
            if (ch.isDigit()) arabicIndicDigits[ch.digitToInt()] else ch
        }.joinToString("")

    fun formatNumber(value: Int, useArabicIndic: Boolean): String =
        if (useArabicIndic) toArabicIndic(value) else value.toString()

    val allNumbers: List<NumberItem> = (0..20).map { n ->
        val visual = when (n % 4) {
            0 -> IllustrationKind.APPLE
            1 -> IllustrationKind.STAR_ITEM
            2 -> IllustrationKind.BALLOON
            else -> IllustrationKind.FISH
        }
        NumberItem(
            value = n,
            arabicIndic = toArabicIndic(n),
            spellingAr = numberSpellings[n],
            illustration = visual,
            audioKey = "num_$n",
            strokes = digitStrokes(n),
            minLevel = if (n <= 10) LearningLevel.LEVEL_1 else LearningLevel.LEVEL_2
        )
    }
}
