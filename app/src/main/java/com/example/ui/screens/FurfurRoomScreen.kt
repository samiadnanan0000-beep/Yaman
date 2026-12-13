package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.ArabicExtendedCurriculum
import com.example.data.curriculum.ArabicLettersCurriculum
import com.example.data.local.UnlockedRewardEntity
import com.example.model.FurfurMood
import com.example.model.RoomDecorItem
import com.example.ui.components.BustanIllustration
import com.example.ui.components.FurfurAvatar
import com.example.ui.components.FurfurSpeechBanner
import com.example.ui.theme.BustanTeal
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SoftOutline
import com.example.ui.theme.StarGold
import com.example.ui.theme.StorybookPurple

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FurfurRoomScreen(
    totalStars: Int,
    availableStars: Int,
    useArabicIndic: Boolean,
    unlockedRewards: List<UnlockedRewardEntity>,
    onPurchaseOrToggle: (RoomDecorItem, (Boolean) -> Unit) -> Unit,
    onSpeak: (String, String?, Boolean) -> Unit,
    onBack: () -> Unit
) {
    val unlockedMap = remember(unlockedRewards) { unlockedRewards.associateBy { it.rewardId } }
    val equippedItems = remember(unlockedMap) {
        ArabicExtendedCurriculum.roomDecorCatalog.filter { unlockedMap[it.id]?.isEquipped == true }
    }
    var statusMsg by remember { mutableStateOf("اخْتَرْ زِينَةً لِغُرْفَتِي بِالنُّجُومِ الَّتِي جَمَعْتَهَا!") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("غُرْفَةُ فَرْفُور وَالشَّارَات", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "العودة")
                    }
                },
                actions = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFFFF3C4),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(18.dp))
                            Text(
                                text = ArabicLettersCurriculum.formatNumber(availableStars, useArabicIndic),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            item {
                FurfurSpeechBanner(
                    messageAr = statusMsg,
                    mood = FurfurMood.PROUD,
                    onSpeakClick = { onSpeak(statusMsg, null, false) }
                )
            }

            // Visual customizable room stage
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFFFFF1D6), Color(0xFFF6DFB7))
                            )
                        )
                        .border(2.dp, SoftOutline, RoundedCornerShape(28.dp))
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "بَيْتُ فَرْفُور (${equippedItems.size} قِطْعَة زِينَة)",
                            style = MaterialTheme.typography.labelLarge,
                            color = StorybookPurple
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            FurfurAvatar(mood = FurfurMood.CELEBRATING, avatarSize = 96.dp)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f).padding(start = 12.dp)
                            ) {
                                equippedItems.forEach { decor ->
                                    BustanIllustration(
                                        kind = decor.illustration,
                                        contentDescription = decor.titleAr,
                                        modifier = Modifier.size(56.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text("زِينَةُ الْغُرْفَةِ (متجر النجوم):", style = MaterialTheme.typography.titleLarge)
            }

            items(ArabicExtendedCurriculum.roomDecorCatalog, key = { it.id }) { decor ->
                val unlocked = unlockedMap[decor.id]
                val isOwned = unlocked != null
                val isEquipped = unlocked?.isEquipped == true
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = if (isEquipped) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, if (isEquipped) MeadowGreen else SoftOutline, RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .clickable {
                            onPurchaseOrToggle(decor) { success ->
                                statusMsg = if (success) {
                                    if (isOwned) "تَمَّ تَحْدِيثُ ${decor.titleAr} فِي الْغُرْفَةِ!" else "مُبَارَك! اشْتَرَيْتَ ${decor.titleAr}!"
                                } else {
                                    "تَحْتَاجُ إِلَى ${decor.costStars} نَجْمَاتٍ، تَابِعِ التَّعَلُّمَ لِتَجْمَعَهَا!"
                                }
                            }
                        }
                        .testTag("room_item_${decor.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BustanIllustration(kind = decor.illustration, modifier = Modifier.size(58.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(decor.titleAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = when {
                                    isEquipped -> "مَوْضُوعٌ فِي الْغُرْفَة (اضغط للإزالة)"
                                    isOwned -> "مَمْلُوك (اضغط للوضع في الغرفة)"
                                    else -> "التَّكْلِفَةُ: ${ArabicLettersCurriculum.formatNumber(decor.costStars, useArabicIndic)} نَجْمَات"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isOwned) BustanTeal else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!isOwned) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = StarGold)
                                Spacer(Modifier.width(4.dp))
                                Text("${decor.costStars}", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                Text("شَارَاتُ الْإِنْجَازِ (${ArabicLettersCurriculum.formatNumber(totalStars, useArabicIndic)} إجمالي النجوم):", style = MaterialTheme.typography.titleLarge)
            }

            items(ArabicExtendedCurriculum.badgesCatalog, key = { it.id }) { badge ->
                val earned = unlockedMap[badge.id] != null
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (earned) Color(0xFFFFF8E1) else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = if (earned) StarGold else Color.Gray,
                            modifier = Modifier.size(34.dp)
                        )
                        Column {
                            Text(badge.titleAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(badge.descriptionAr, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
