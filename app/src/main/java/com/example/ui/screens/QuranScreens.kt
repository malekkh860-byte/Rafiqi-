package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.calendar.NumeralStyle
import com.example.calendar.SyrianCalendarEngine
import com.example.data.AppLanguage
import com.example.quran.AudioPlaybackState
import com.example.quran.QuranAyah
import com.example.quran.QuranReciter
import com.example.quran.SurahCatalog
import com.example.quran.SurahSummary
import com.example.ui.QuranReaderUiState
import com.example.ui.SurahLoadState
import com.example.ui.components.AblaqOrnamentStrip
import com.example.ui.components.DamasceneStarDivider
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.tr

@Composable
fun QuranHubScreen(
    quranState: QuranReaderUiState,
    audioState: AudioPlaybackState,
    lastReadSurah: Int,
    numeralStyle: NumeralStyle,
    onOpenSurah: (Int) -> Unit,
    onCloseSurah: () -> Unit,
    onToggleInlineTafsir: () -> Unit,
    onAdjustFontSize: (Int) -> Unit,
    onTogglePlaySurah: (Int) -> Unit,
    onSelectReciter: (QuranReciter) -> Unit,
    onSeekAudio: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (quranState.openedSurahNumber != null) {
        BackHandler { onCloseSurah() }
        SurahReaderScreen(
            quranState = quranState,
            audioState = audioState,
            numeralStyle = numeralStyle,
            onBack = onCloseSurah,
            onRetry = { onOpenSurah(quranState.openedSurahNumber) },
            onToggleInlineTafsir = onToggleInlineTafsir,
            onAdjustFontSize = onAdjustFontSize,
            onTogglePlay = { onTogglePlaySurah(quranState.openedSurahNumber) },
            onSelectReciter = onSelectReciter,
            onSeekAudio = onSeekAudio,
            modifier = modifier
        )
    } else {
        SurahIndexScreen(
            lastReadSurah = lastReadSurah,
            audioState = audioState,
            numeralStyle = numeralStyle,
            onOpenSurah = onOpenSurah,
            onTogglePlaySurah = onTogglePlaySurah,
            modifier = modifier
        )
    }
}

@Composable
private fun SurahIndexScreen(
    lastReadSurah: Int,
    audioState: AudioPlaybackState,
    numeralStyle: NumeralStyle,
    onOpenSurah: (Int) -> Unit,
    onTogglePlaySurah: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val appLang = LocalAppLanguage.current
    var searchQuery by remember { mutableStateOf("") }
    var revelationFilter by remember { mutableStateOf("ALL") }

    val filteredSurahs by remember(searchQuery, revelationFilter) {
        derivedStateOf {
            SurahCatalog.allSurahs.filter { s ->
                val matchesFilter = when (revelationFilter) {
                    "MAKKI" -> s.revelationType == "مكية"
                    "MADANI" -> s.revelationType == "مدنية"
                    else -> true
                }
                val q = searchQuery.trim()
                val matchesQuery = q.isEmpty() ||
                    s.arabicName.contains(q) ||
                    s.englishName.contains(q, ignoreCase = true) ||
                    s.number.toString() == q
                matchesFilter && matchesQuery
            }
        }
    }

    val bookmarkSurah = remember(lastReadSurah) { SurahCatalog.byNumber(lastReadSurah) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Ornate Quran Header Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_quran_header_1797606208642),
                contentDescription = tr("زخرفة دمشقية مذهبة للقرآن الكريم", "Illuminated Damascene Quran manuscript decoration"),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0x990D2B1C), Color(0xCC0D2B1C))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = tr("القرآن الكريم والتفسير", "Holy Quran & Tafsir"),
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color(0xFFFBF7EE)
                )
                Text(
                    text = tr(
                        "قراءة بالرسم العثماني • التفسير الميسر • تلاوات خاشعة",
                        "Uthmani Script • Translation & Tafsir • Audio Recitations"
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFE5C165)
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 920.dp)
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Continue Reading Card
            item(key = "resume_card") {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quran_resume_card")
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onOpenSurah(bookmarkSurah.number) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Bookmark,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = tr("متابعة القراءة", "Resume Reading"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = "${tr("سورة ", "Surah ")}${bookmarkSurah.localizedName(appLang)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        Text(
                            text = tr("فتح", "Open"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Search and Filters
            item(key = "search_bar") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(tr("ابحث عن اسم السورة أو رقمها...", "Search Surah name or number...")) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = tr("مسح البحث", "Clear search"))
                                }
                            }
                        },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quran_search_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val filters = listOf(
                            "ALL" to tr("الكل", "All"),
                            "MAKKI" to tr("مكية", "Makki"),
                            "MADANI" to tr("مدنية", "Madani")
                        )
                        filters.forEach { (key, label) ->
                            FilterChip(
                                selected = revelationFilter == key,
                                onClick = { revelationFilter = key },
                                label = { Text(label) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            )
                        }
                    }
                }
            }

            items(
                items = filteredSurahs,
                key = { it.number }
            ) { surah ->
                SurahRowCard(
                    surah = surah,
                    numeralStyle = numeralStyle,
                    isAudioActive = audioState.activeSurahNumber == surah.number && (audioState.isPlaying || audioState.isPreparing),
                    onOpen = { onOpenSurah(surah.number) },
                    onTogglePlay = { onTogglePlaySurah(surah.number) }
                )
            }
        }
    }
}

@Composable
private fun SurahRowCard(
    surah: SurahSummary,
    numeralStyle: NumeralStyle,
    isAudioActive: Boolean,
    onOpen: () -> Unit,
    onTogglePlay: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("surah_item_${surah.number}")
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onOpen)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = SyrianCalendarEngine.formatDigits(surah.number, numeralStyle),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                val appLang = LocalAppLanguage.current
                Column {
                    Text(
                        text = "${tr("سورة ", "Surah ")}${surah.localizedName(appLang)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${surah.localizedRevelationType(appLang)} • ${SyrianCalendarEngine.formatDigits(surah.ayahCount, numeralStyle)} ${tr("آية", "Ayahs")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(
                onClick = onTogglePlay,
                modifier = Modifier.testTag("surah_play_${surah.number}")
            ) {
                Icon(
                    imageVector = if (isAudioActive) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isAudioActive) {
                        tr("إيقاف مؤقت", "Pause")
                    } else {
                        tr("تشغيل التلاوة", "Play Recitation")
                    },
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SurahReaderScreen(
    quranState: QuranReaderUiState,
    audioState: AudioPlaybackState,
    numeralStyle: NumeralStyle,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onToggleInlineTafsir: () -> Unit,
    onAdjustFontSize: (Int) -> Unit,
    onTogglePlay: () -> Unit,
    onSelectReciter: (QuranReciter) -> Unit,
    onSeekAudio: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val appLang = LocalAppLanguage.current
    val surahNum = quranState.openedSurahNumber ?: 1
    val summary = remember(surahNum) { SurahCatalog.byNumber(surahNum) }
    var selectedAyahForTafsir by remember { mutableStateOf<QuranAyah?>(null) }
    var showReciterMenu by remember { mutableStateOf(false) }

    selectedAyahForTafsir?.let { ayah ->
        ModalBottomSheet(
            onDismissRequest = { selectedAyahForTafsir = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${tr("التفسير الميسر", "Translation & Tafsir")} — ${tr("سورة ", "Surah ")}${summary.localizedName(appLang)} (${SyrianCalendarEngine.formatDigits(ayah.numberInSurah, numeralStyle)})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = ayah.text,
                    fontFamily = AmiriFontFamily,
                    fontSize = 22.sp,
                    lineHeight = 36.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                DamasceneStarDivider()
                Text(
                    text = ayah.tafsir.ifBlank { tr("التفسير غير متوفر لهذه الآية حالياً.", "Translation not currently available for this Ayah.") },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Reader Top Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                AblaqOrnamentStrip()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("surah_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = tr("رجوع", "Back")
                            )
                        }
                        Column {
                            Text(
                                text = "${tr("سورة ", "Surah ")}${summary.localizedName(appLang)}",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${summary.localizedRevelationType(appLang)} • ${SyrianCalendarEngine.formatDigits(summary.ayahCount, numeralStyle)} ${tr("آية", "Ayahs")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onAdjustFontSize(-2) }) {
                            Icon(Icons.Filled.Remove, contentDescription = tr("تصغير الخط", "Decrease font size"))
                        }
                        IconButton(onClick = { onAdjustFontSize(2) }) {
                            Icon(Icons.Filled.Add, contentDescription = tr("تكبير الخط", "Increase font size"))
                        }
                    }
                }

                // Controls strip: Inline Tafsir switch + Reciter picker + Play/Pause
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tr("إظهار التفسير", "Show Tafsir"),
                            style = MaterialTheme.typography.labelMedium
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = quranState.showTafsirInline,
                            onCheckedChange = { onToggleInlineTafsir() }
                        )
                    }

                    Box {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { showReciterMenu = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.RecordVoiceOver,
                                    contentDescription = tr("القارئ", "Reciter"),
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = audioState.reciter.localizedName(appLang).substringBefore(" "),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showReciterMenu,
                            onDismissRequest = { showReciterMenu = false }
                        ) {
                            QuranReciter.entries.forEach { reciter ->
                                DropdownMenuItem(
                                    text = { Text(reciter.localizedName(appLang)) },
                                    onClick = {
                                        onSelectReciter(reciter)
                                        showReciterMenu = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Audio Player Bar
                val isThisSurahAudio = audioState.activeSurahNumber == surahNum
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = onTogglePlay,
                                    modifier = Modifier.testTag("reader_play_button")
                                ) {
                                    if (isThisSurahAudio && audioState.isPreparing) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(22.dp),
                                            strokeWidth = 2.5.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if (isThisSurahAudio && audioState.isPlaying) {
                                                Icons.Filled.Pause
                                            } else {
                                                Icons.Filled.PlayArrow
                                            },
                                            contentDescription = tr("تشغيل التلاوة", "Play Recitation"),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = if (isThisSurahAudio && audioState.isPreparing) {
                                            tr("جاري تحضير التلاوة...", "Preparing recitation...")
                                        } else {
                                            "${tr("تلاوة ", "Recitation by ")}${audioState.reciter.localizedName(appLang)}"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (isThisSurahAudio && audioState.durationMs > 0) {
                                        Text(
                                            text = "${formatMs(audioState.currentPositionMs)} / ${formatMs(audioState.durationMs)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        if (isThisSurahAudio && audioState.durationMs > 0) {
                            Slider(
                                value = audioState.currentPositionMs.toFloat().coerceIn(0f, audioState.durationMs.toFloat()),
                                onValueChange = { onSeekAudio(it.toInt()) },
                                valueRange = 0f..audioState.durationMs.toFloat().coerceAtLeast(1f)
                            )
                        }
                        val errMsg = audioState.localizedError(appLang)
                        AnimatedVisibility(visible = isThisSurahAudio && errMsg != null) {
                            Text(
                                text = errMsg.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }

        // Surah Content Area
        when (val load = quranState.loadState) {
            SurahLoadState.Idle, SurahLoadState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = tr("جاري تحميل السورة والتفسير...", "Loading Surah & Tafsir..."),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            is SurahLoadState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = load.message,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                        Button(onClick = onRetry) {
                            Text(tr("إعادة المحاولة", "Retry"))
                        }
                    }
                }
            }
            is SurahLoadState.Success -> {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 880.dp)
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (surahNum != 1 && surahNum != 9) {
                        item(key = "bismillah") {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 14.dp, horizontal = 12.dp)
                                )
                            }
                        }
                    }

                    items(
                        items = load.content.ayahs,
                        key = { it.numberInSurah }
                    ) { ayah ->
                        AyahCard(
                            ayah = ayah,
                            numeralStyle = numeralStyle,
                            fontSizeSp = quranState.fontSizeSp,
                            showTafsirInline = quranState.showTafsirInline,
                            onClick = { selectedAyahForTafsir = ayah }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AyahCard(
    ayah: QuranAyah,
    numeralStyle: NumeralStyle,
    fontSizeSp: Int,
    showTafsirInline: Boolean,
    onClick: () -> Unit
) {
    val numText = SyrianCalendarEngine.formatDigits(ayah.numberInSurah, numeralStyle)
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "${ayah.text} ﴿$numText﴾",
                fontFamily = AmiriFontFamily,
                fontSize = fontSizeSp.sp,
                lineHeight = (fontSizeSp * 1.65f).sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (showTafsirInline && ayah.tafsir.isNotBlank()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    text = ayah.tafsir,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = tr("اضغط لعرض التفسير الميسر", "Tap to view Translation & Tafsir"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

private fun formatMs(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val min = totalSec / 60
    val sec = totalSec % 60
    return "%d:%02d".format(java.util.Locale.US, min, sec)
}
