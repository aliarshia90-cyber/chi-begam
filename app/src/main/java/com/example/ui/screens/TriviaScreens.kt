package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.ContentPack
import com.example.game.DifficultyTier
import com.example.game.GameViewModel
import com.example.game.PersianText
import com.example.game.PuzzleCategory
import com.example.game.SaveData
import com.example.game.TriviaQuestion
import com.example.ui.components.ChunkyButton
import com.example.ui.components.GameTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.WarmCartoonBackground
import com.example.ui.theme.CoinGoldDark
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.EstedadFontFamily
import com.example.ui.theme.LuminousTurquoise
import com.example.ui.theme.ModeTriviaGold
import com.example.ui.theme.NumericSemiBoldStyle
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenDark
import kotlinx.coroutines.delay

@Composable
fun TriviaHubScreen(
    allQuestions: List<TriviaQuestion>,
    saveData: SaveData,
    onBack: () -> Unit,
    onShopClick: () -> Unit,
    onStartCategory: (PuzzleCategory?) -> Unit,
    onBuyPack: (ContentPack) -> Unit = {},
    onOpenPack: (ContentPack) -> Unit = {}
) {
    BackHandler(onBack = onBack)
    val categories = PuzzleCategory.ALL_24

    WarmCartoonBackground(
        topColor = Color(0xFF0B0A2B),
        bottomColor = Color(0xFF28124D),
        accentBlob = ModeTriviaGold
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = "دانستنی‌ها",
                subtitle = "${PersianText.toPersianDigits(allQuestions.size)} سؤال علمی و عمومی",
                coins = saveData.coins,
                onBack = onBack,
                onCoinClick = onShopClick
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(span = { GridItemSpan(2) }) {
                    ContentPacksSection(
                        saveData = saveData,
                        onBuyPack = onBuyPack,
                        onOpenPack = onOpenPack
                    )
                }
                item(span = { GridItemSpan(2) }) {
                    GlassCard(
                        borderColor = PremiumGold.copy(alpha = 0.7f),
                        onClick = { onStartCategory(null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("trivia_mixed_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(PremiumGold.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(30.dp))
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "ماراتن همه ۲۴ دسته‌بندی",
                                    fontFamily = EstedadFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "رکورد بهترین پاسخ پیاپی: ${PersianText.toPersianDigits(saveData.stats.triviaBestStreak)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                items(categories) { category ->
                    val count = allQuestions.count { it.category == category }
                    GlassCard(
                        borderColor = if (count > 0) RoyalPurple.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline,
                        onClick = if (count > 0) ({ onStartCategory(category) }) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 82.dp)
                            .testTag("trivia_cat_${category.name}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(13.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Psychology,
                                contentDescription = null,
                                tint = if (count > 0) PremiumGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = category.titleFa,
                                fontFamily = EstedadFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = if (count > 0) "${PersianText.toPersianDigits(count)} سؤال" else "به‌زودی",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (count > 0) LuminousTurquoise else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TriviaPlayScreen(
    category: PuzzleCategory?,
    questions: List<TriviaQuestion>,
    saveData: SaveData,
    viewModel: GameViewModel,
    onBack: () -> Unit,
    onShopClick: () -> Unit,
    titleOverride: String? = null
) {
    BackHandler(onBack = onBack)
    val deck = remember(category, questions) { questions.shuffled() }
    var index by remember(category) { mutableIntStateOf(0) }
    var selectedOpt by remember(index, category) { mutableStateOf<Int?>(null) }
    var streak by remember(category) { mutableIntStateOf(0) }
    var sessionScore by remember(category) { mutableIntStateOf(0) }
    var sessionCorrect by remember(category) { mutableIntStateOf(0) }
    var timeLeft by remember(index, category) { mutableIntStateOf(25) }
    var finished by remember(category) { mutableStateOf(false) }

    val currentQ = deck.getOrNull(index)

    LaunchedEffect(index, selectedOpt, finished) {
        if (saveData.settings.showTimer && selectedOpt == null && !finished && currentQ != null) {
            timeLeft = 25
            while (timeLeft > 0 && selectedOpt == null) {
                delay(1000L)
                timeLeft--
            }
            if (timeLeft == 0 && selectedOpt == null) {
                selectedOpt = -1
                streak = 0
                viewModel.recordTriviaAnswer(false, 0, sessionScore)
            }
        }
    }

    WarmCartoonBackground(accentBlob = ModeTriviaGold) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = titleOverride ?: category?.titleFa ?: "ماراتن دانستنی‌ها",
                subtitle = if (deck.isNotEmpty() && !finished)
                    "سؤال ${PersianText.toPersianDigits(index + 1)} از ${PersianText.toPersianDigits(deck.size)}"
                else "پایان آزمون",
                coins = saveData.coins,
                onBack = onBack,
                onCoinClick = onShopClick
            )

            if (deck.isEmpty() || finished || currentQ == null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GlassCard(borderColor = PremiumGold, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(54.dp))
                            Text(
                                text = "آزمون به پایان رسید!",
                                fontFamily = EstedadFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 22.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "پاسخ صحیح: ${PersianText.toPersianDigits(sessionCorrect)} از ${PersianText.toPersianDigits(deck.size)} • امتیاز: ${PersianText.toPersianDigits(sessionScore)}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            ChunkyButton(
                                text = "بازگشت به دسته‌بندی‌ها",
                                onClick = onBack,
                                containerColor = PremiumGold,
                                ledgeColor = CoinGoldDark,
                                contentColor = DeepNavy,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            } else {
                val tier = DifficultyTier.fromLevel(currentQ.difficulty)
                val answered = selectedOpt != null

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { (index + 1).toFloat() / deck.size.toFloat() },
                        color = PremiumGold,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = RoundedCornerShape(10.dp), color = tier.color.copy(alpha = 0.18f)) {
                                Text(
                                    text = tier.titleFa,
                                    color = tier.color,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                            Surface(shape = RoundedCornerShape(10.dp), color = PremiumGold.copy(alpha = 0.18f)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = PersianText.toPersianDigits(streak),
                                        color = PremiumGold,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                        if (saveData.settings.showTimer) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.Timer, contentDescription = null, tint = if (timeLeft <= 6) ErrorRed else LuminousTurquoise, modifier = Modifier.size(18.dp))
                                Text(
                                    text = PersianText.toPersianDigits(timeLeft),
                                    color = if (timeLeft <= 6) ErrorRed else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }

                    GlassCard(
                        borderColor = PremiumGold.copy(alpha = 0.72f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = LuminousTurquoise.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = currentQ.category.titleFa,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = LuminousTurquoise,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = currentQ.question,
                                fontFamily = EstedadFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.5.sp,
                                lineHeight = 29.sp,
                                color = Color.White
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        currentQ.options.forEachIndexed { optIdx, text ->
                            val isRight = optIdx == currentQ.correctIndex
                            val isPicked = selectedOpt == optIdx
                            val bg = when {
                                answered && isRight -> SuccessGreen.copy(alpha = 0.24f)
                                answered && isPicked && !isRight -> ErrorRed.copy(alpha = 0.22f)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                            val border = when {
                                answered && isRight -> SuccessGreen
                                answered && isPicked && !isRight -> ErrorRed
                                else -> MaterialTheme.colorScheme.outline
                            }
                            Surface(
                                onClick = {
                                    if (answered) return@Surface
                                    selectedOpt = optIdx
                                    val correct = optIdx == currentQ.correctIndex
                                    if (correct) {
                                        streak++
                                        sessionCorrect++
                                        sessionScore += 25 + streak * 5
                                    } else {
                                        streak = 0
                                    }
                                    viewModel.recordTriviaAnswer(correct, streak, sessionScore)
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = bg,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .border(1.5.dp, border, RoundedCornerShape(16.dp))
                                    .testTag("trivia_option_$optIdx")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = text,
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (answered && isRight) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = "پاسخ صحیح", tint = SuccessGreen)
                                    }
                                }
                            }
                        }
                    }

                    if (answered) {
                        GlassCard(
                            borderColor = if (selectedOpt == currentQ.correctIndex) SuccessGreen else ErrorRed,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = if (selectedOpt == currentQ.correctIndex) "درست! (+۴ سکه)"
                                    else if (selectedOpt == -1) "زمان تمام شد!"
                                    else "پاسخ نادرست بود",
                                    fontFamily = EstedadFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = if (selectedOpt == currentQ.correctIndex) SuccessGreen else ErrorRed
                                )
                                if (currentQ.explanation.isNotBlank()) {
                                    Text(
                                        text = currentQ.explanation,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (currentQ.source.isNotBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = LuminousTurquoise, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = "منبع: ${currentQ.source}${if (currentQ.referenceUrl.isNotBlank()) " (لینک مرجع در داده‌های بازی ثبت شده است)" else ""}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LuminousTurquoise
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                ChunkyButton(
                                    text = if (index < deck.lastIndex) "سؤال بعدی" else "مشاهده نتیجه",
                                    onClick = {
                                        if (index < deck.lastIndex) index++ else finished = true
                                    },
                                    containerColor = SuccessGreen,
                                    ledgeColor = SuccessGreenDark,
                                    contentColor = Color.White,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "trivia_next_button"
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                }
            }
        }
    }
}
