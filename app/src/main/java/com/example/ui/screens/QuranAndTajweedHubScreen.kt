package com.example.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.calendar.NumeralStyle
import com.example.quran.AudioPlaybackState
import com.example.quran.QuranReciter
import com.example.ui.QuranReaderUiState
import com.example.ui.theme.tr

@Composable
fun QuranAndTajweedHubScreen(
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
    var subTab by rememberSaveable { mutableIntStateOf(0) } // 0=Quran, 1=Tajweed

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (quranState.openedSurahNumber == null) {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .widthIn(max = 720.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        SegmentedButton(
                            selected = subTab == 0,
                            onClick = { subTab = 0 },
                            shape = SegmentedButtonDefaults.itemShape(0, 2),
                            modifier = Modifier.testTag("quran_subtab_mushaf")
                        ) {
                            Text(tr("القرآن والتفسير", "Quran & Tafsir"))
                        }
                        SegmentedButton(
                            selected = subTab == 1,
                            onClick = { subTab = 1 },
                            shape = SegmentedButtonDefaults.itemShape(1, 2),
                            modifier = Modifier.testTag("quran_subtab_tajweed")
                        ) {
                            Text(tr("أحكام التجويد", "Tajweed"))
                        }
                    }
                }
            }
        }

        if (subTab == 0) {
            QuranHubScreen(
                quranState = quranState,
                audioState = audioState,
                lastReadSurah = lastReadSurah,
                numeralStyle = numeralStyle,
                onOpenSurah = onOpenSurah,
                onCloseSurah = onCloseSurah,
                onToggleInlineTafsir = onToggleInlineTafsir,
                onAdjustFontSize = onAdjustFontSize,
                onTogglePlaySurah = onTogglePlaySurah,
                onSelectReciter = onSelectReciter,
                onSeekAudio = onSeekAudio,
                modifier = Modifier.weight(1f)
            )
        } else {
            TajweedScreen(
                numeralStyle = numeralStyle,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
