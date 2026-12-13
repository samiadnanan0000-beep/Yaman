package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Abc
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.SoundCue
import com.example.data.curriculum.ArabicLettersCurriculum
import com.example.model.FurfurMood
import com.example.model.LearningLevel
import com.example.ui.theme.ApricotOrange
import com.example.ui.theme.BustanTeal
import com.example.ui.theme.CoralBerry
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.StarGold
import com.example.ui.theme.StorybookPurple
import com.example.ui.components.FurfurSpeechBanner

data class HomeModuleCard(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val icon: ImageVector,
    val accentColor: Color,
    val bgTint: Color,
    val route: String,
    val testTag: String
)

@Composable
fun HomeScreen(
    activeLevel: LearningLevel,
    totalStars: Int,
    availableStars: Int,
    useArabicIndic: Boolean,
    autoSpeak: Boolean,
    onSpeak: (String, String?) -> Unit,
    onPlayCue: (SoundCue) -> Unit,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(activeLevel) {
        if (autoSpeak) {
            onSpeak("مَرْحَباً بِكَ فِي بُسْتَانِ التَّعَلُّم! هَيَّا نَسْتَمْتِعُ مَعاً.", "furfur_welcome")
        }
    }

    val modules = listOf(
        HomeModuleCard(
            id = "letters",
            titleAr = "عَالَمُ الْحُرُوف",
            subtitleAr = "الحروف بالحركات والتتبع الذكي",
            icon = Icons.Default.Abc,
            accentColor = CoralBerry,
            bgTint = Color(0xFFFFECEB),
            route = "letters",
            testTag = "nav_letters_card"
        ),
        HomeModuleCard(
            id = "reading",
            titleAr = "الْقِرَاءَةُ وَالْمَقَاطِع",
            subtitleAr = "تركيب الكلمات والجمل والمدود",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            accentColor = SkyBlue,
            bgTint = Color(0xFFE7F4FF),
            route = "reading",
            testTag = "nav_reading_card"
        ),
        HomeModuleCard(
            id = "words",
            titleAr = "عَالَمُ الْكَلِمَات",
            subtitleAr = "٩ أقسام مصورة مع ألعاب المطابقة",
            icon = Icons.Default.Pets,
            accentColor = MeadowGreen,
            bgTint = Color(0xFFE9F8EA),
            route = "words",
            testTag = "nav_words_card"
        ),
        HomeModuleCard(
            id = "math",
            titleAr = "الْأَرْقَامُ وَالْحِسَاب",
            subtitleAr = "العدّ والجمع والطرح والمقارنة",
            icon = Icons.Default.Calculate,
            accentColor = ApricotOrange,
            bgTint = Color(0xFFFFF3DF),
            route = "math",
            testTag = "nav_math_card"
        ),
        HomeModuleCard(
            id = "stories",
            titleAr = "حِكَايَاتُ فَرْفُور",
            subtitleAr = "قصص مصورة ناطقة وأسئلة فهم",
            icon = Icons.Default.AutoStories,
            accentColor = StorybookPurple,
            bgTint = Color(0xFFF1EBFF),
            route = "stories",
            testTag = "nav_stories_card"
        ),
        HomeModuleCard(
            id = "brain",
            titleAr = "أَلْعَابُ الذَّكَاء",
            subtitleAr = "الذاكرة والأنماط والتفكير والتركيز",
            icon = Icons.Default.Extension,
            accentColor = BustanTeal,
            bgTint = Color(0xFFE2F7F4),
            route = "brain",
            testTag = "nav_brain_card"
        )
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFFFF9F0), Color(0xFFFFF2DC))
                )
            )
    ) {
        val columns = if (maxWidth >= 640.dp) 3 else 2

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize().testTag("home_grid")
        ) {
            // Top bar with Star counter, Furfur Room & Parent Portal
            item(span = { GridItemSpan(columns) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFFFF3C4),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    onPlayCue(SoundCue.TAP)
                                    onNavigate("room")
                                }
                                .testTag("stars_room_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = StarGold)
                                Text(
                                    text = "${ArabicLettersCurriculum.formatNumber(totalStars, useArabicIndic)} نجمة",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF6B4C00)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = activeLevel.titleAr,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFEDE4FF),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable {
                                    onPlayCue(SoundCue.TAP)
                                    onNavigate("room")
                                }
                                .testTag("furfur_room_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Home, contentDescription = "غرفة فرفور", tint = StorybookPurple)
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable {
                                    onPlayCue(SoundCue.TAP)
                                    onNavigate("parents")
                                }
                                .testTag("parent_portal_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Settings, contentDescription = "بوابة الوالدين", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // Hero Garden Banner
            item(span = { GridItemSpan(columns) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(155.dp)
                        .clip(RoundedCornerShape(28.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_garden),
                        contentDescription = "حديقة بستان التعلم",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xCC005B4F), Color(0x33000000))
                                )
                            )
                            .padding(18.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "بُسْتَانُ التَّعَلُّم",
                                style = MaterialTheme.typography.displayMedium,
                                color = Color.White
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.9f)
                            ) {
                                Text(
                                    text = "${activeLevel.ageRangeAr} • بدون إنترنت",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BustanTeal,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Interactive Furfur Companion Banner
            item(span = { GridItemSpan(columns) }) {
                FurfurSpeechBanner(
                    messageAr = "أَهْلاً يَا بَطَل! لَدَيْكَ ${ArabicLettersCurriculum.formatNumber(availableStars, useArabicIndic)} نَجْمَةً مُتَاحَةً لِتَزْيِينِ غُرْفَتِي. أَيُّ مُغَامَرَةٍ نَبْدَأُ الْيَوْمَ؟",
                    mood = FurfurMood.WELCOMING,
                    onSpeakClick = {
                        onSpeak(
                            "أهلاً يا بطل! أي مغامرة نبدأ اليوم؟ يمكنك تعلم الحروف أو القراءة أو الحكايات أو الحساب.",
                            "furfur_welcome"
                        )
                    }
                )
            }

            // 6 Main Adventure Modules
            items(modules, key = { it.id }) { card ->
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = card.bgTint,
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(166.dp)
                        .border(1.5.dp, card.accentColor.copy(alpha = 0.28f), RoundedCornerShape(26.dp))
                        .clip(RoundedCornerShape(26.dp))
                        .clickable {
                            onPlayCue(SoundCue.TAP)
                            onNavigate(card.route)
                        }
                        .testTag(card.testTag)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(card.accentColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = card.icon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = card.titleAr,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color(0xFF1F2D35),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = card.subtitleAr,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF4F5E66),
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }
    }
}
