package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumCatalog
import com.example.model.FluencyCoachResult
import com.example.model.IndianLanguage
import com.example.model.RegionalDialect
import com.example.model.SavedPhrase
import com.example.model.TranslationResult
import com.example.model.UserProfile
import com.example.ui.AiTaskState
import com.example.ui.UiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TranslateScreen(
    profile: UserProfile,
    translationState: AiTaskState<TranslationResult>,
    fluencyState: AiTaskState<FluencyCoachResult>,
    savedPhrasesState: UiState<List<SavedPhrase>>,
    onTranslate: (String, String, String, String) -> Unit,
    onSavePhrase: (TranslationResult) -> Unit,
    onDeletePhrase: (String) -> Unit,
    onPracticeFluency: (IndianLanguage, RegionalDialect, String, String) -> Unit,
    onSpeakPhrase: (String, String) -> Unit,
) {
    val activeLanguage = remember(profile.selectedLanguageId) {
        CurriculumCatalog.findLanguage(profile.selectedLanguageId)
    }
    var selectedTargetLang by remember(activeLanguage.id) { mutableStateOf(activeLanguage) }
    var selectedTargetDialect by remember(selectedTargetLang.id, profile.selectedDialectId) {
        mutableStateOf(
            if (selectedTargetLang.id == activeLanguage.id) {
                CurriculumCatalog.findDialect(selectedTargetLang, profile.selectedDialectId)
            } else {
                selectedTargetLang.dialects.first()
            }
        )
    }

    var selectedMode by remember { mutableIntStateOf(0) } // 0 = Translate, 1 = Fluency Coach, 2 = Phrasebook
    var sourceLanguageName by remember { mutableStateOf("English") }
    var inputText by remember { mutableStateOf("") }
    var coachScenario by remember { mutableStateOf("Ordering tea & snacks at a local stall") }
    var coachInput by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current

    val quickSamples = remember {
        listOf(
            "Where is the nearest railway station?",
            "This food is delicious, thank you!",
            "How much does this cost?",
            "Nice to meet you, my friend!"
        )
    }

    val scenarios = remember {
        listOf(
            "Ordering tea & snacks at a local stall",
            "Taking an auto-rickshaw to the market",
            "Greeting elders at a family celebration",
            "Bargaining politely for handicrafts"
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Dialect Translator & Coach",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val modes = listOf("Translate", "Fluency", "Saved")
                modes.forEachIndexed { index, label ->
                    SegmentedButton(
                        selected = selectedMode == index,
                        onClick = { selectedMode = index },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                        modifier = Modifier.testTag("translate_mode_$index")
                    ) {
                        Text(label)
                    }
                }
            }

            if (selectedMode != 2) {
                // Target Indian Language & Dialect Picker
                Text(
                    text = "Target Language & Regional Dialect",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CurriculumCatalog.languages, key = { it.id }) { lang ->
                        FilterChip(
                            selected = lang.id == selectedTargetLang.id,
                            onClick = {
                                selectedTargetLang = lang
                                selectedTargetDialect = lang.dialects.first()
                            },
                            label = { Text("${lang.sampleAkshara} ${lang.name}") }
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(selectedTargetLang.dialects, key = { it.id }) { dialect ->
                        FilterChip(
                            selected = dialect.id == selectedTargetDialect.id,
                            onClick = { selectedTargetDialect = dialect },
                            label = { Text(dialect.name) }
                        )
                    }
                }
            }

            when (selectedMode) {
                0 -> {
                    // Translator View
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("From:", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            val sources = listOf("English", "Hindi", "Tamil", "Telugu", "Bengali", "Marathi")
                            items(sources) { src ->
                                FilterChip(
                                    selected = sourceLanguageName == src,
                                    onClick = { sourceLanguageName = src },
                                    label = { Text(src) }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        label = { Text("Type phrase in $sourceLanguageName") },
                        placeholder = { Text("e.g., How are you doing today?") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("translate_input_field")
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        quickSamples.forEach { sample ->
                            AssistChip(
                                onClick = { inputText = sample },
                                label = { Text(sample, maxLines = 1) }
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onTranslate(
                                inputText,
                                sourceLanguageName,
                                selectedTargetLang.name,
                                selectedTargetDialect.name
                            )
                        },
                        enabled = translationState !is AiTaskState.Loading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("translate_submit_button")
                    ) {
                        if (translationState is AiTaskState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Translating to ${selectedTargetDialect.name}...")
                        } else {
                            Icon(Icons.Filled.Translate, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Translate to ${selectedTargetDialect.name}")
                        }
                    }

                    when (translationState) {
                        is AiTaskState.Success -> {
                            val res = translationState.data
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                                shape = MaterialTheme.shapes.large,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            shape = RoundedCornerShape(50.dp)
                                        ) {
                                            Text(
                                                text = "${res.targetLanguage} • ${res.dialect}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        Row {
                                            IconButton(
                                                onClick = { onSpeakPhrase(res.translatedText, selectedTargetLang.localeTag) }
                                            ) {
                                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Speak translation")
                                            }
                                            IconButton(
                                                onClick = { clipboard.setText(AnnotatedString(res.translatedText)) }
                                            ) {
                                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy translation")
                                            }
                                        }
                                    }

                                    Text(
                                        text = res.translatedText,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (res.transliteration.isNotBlank()) {
                                        Text(
                                            text = res.transliteration,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    if (res.pronunciationTip.isNotBlank()) {
                                        Text(
                                            text = "Pronunciation: ${res.pronunciationTip}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (res.culturalNote.isNotBlank()) {
                                        Text(
                                            text = "Dialect Note: ${res.culturalNote}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    if (res.dialogueExample.isNotBlank()) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            shape = MaterialTheme.shapes.small,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = res.dialogueExample,
                                                style = MaterialTheme.typography.bodySmall,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = { onSavePhrase(res) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("save_phrase_button")
                                    ) {
                                        Icon(Icons.Filled.BookmarkAdd, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Save to Dialect Phrasebook")
                                    }
                                }
                            }
                        }
                        is AiTaskState.Error -> {
                            ErrorBanner(translationState.message)
                        }
                        else -> Unit
                    }
                }

                1 -> {
                    // Fluency Coach View
                    Text(
                        text = "Real-Life Fluency Scenario",
                        style = MaterialTheme.typography.titleMedium
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        scenarios.forEach { scene ->
                            FilterChip(
                                selected = coachScenario == scene,
                                onClick = { coachScenario = scene },
                                label = { Text(scene) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = coachInput,
                        onValueChange = { coachInput = it },
                        label = { Text("Say something in ${selectedTargetDialect.name} (or Romanized / English)") },
                        placeholder = { Text("e.g., Bhaiya, ek cup garam chai dena") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("fluency_input_field")
                    )

                    Button(
                        onClick = {
                            onPracticeFluency(selectedTargetLang, selectedTargetDialect, coachInput, coachScenario)
                        },
                        enabled = fluencyState !is AiTaskState.Loading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("fluency_submit_button")
                    ) {
                        if (fluencyState is AiTaskState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Coaching in ${selectedTargetDialect.name}...")
                        } else {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Practice Conversation (+10 XP)")
                        }
                    }

                    when (fluencyState) {
                        is AiTaskState.Success -> {
                            val res = fluencyState.data
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                                shape = MaterialTheme.shapes.large,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Local Reply (${selectedTargetDialect.name})",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        IconButton(
                                            onClick = { onSpeakPhrase(res.replyInDialect, selectedTargetLang.localeTag) }
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Speak reply")
                                        }
                                    }
                                    Text(
                                        text = res.replyInDialect,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Text(
                                        text = res.transliteration,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "Meaning: ${res.englishMeaning}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                        shape = MaterialTheme.shapes.small,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Fluency Tip: ${res.feedbackTip}",
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                            }
                        }
                        is AiTaskState.Error -> ErrorBanner(fluencyState.message)
                        else -> Unit
                    }
                }

                else -> {
                    // Saved Phrasebook View
                    when (savedPhrasesState) {
                        is UiState.Loading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                        is UiState.Error -> ErrorBanner(savedPhrasesState.message)
                        is UiState.Success -> {
                            val phrases = savedPhrasesState.data
                            if (phrases.isEmpty()) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = MaterialTheme.shapes.large,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.BookmarkAdd,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Text(
                                            text = "Your Phrasebook is Empty",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = "Translate any phrase and tap Save to build your personal regional dialect cheat sheet.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    phrases.forEach { item ->
                                        val lang = CurriculumCatalog.languages.firstOrNull {
                                            it.name.equals(item.targetLanguage, ignoreCase = true)
                                        }
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                            shape = MaterialTheme.shapes.medium,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "${item.targetLanguage} • ${item.dialect}",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = MaterialTheme.colorScheme.secondary
                                                    )
                                                    Row {
                                                        IconButton(
                                                            onClick = {
                                                                onSpeakPhrase(item.translatedText, lang?.localeTag ?: "hi-IN")
                                                            }
                                                        ) {
                                                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Speak saved phrase")
                                                        }
                                                        IconButton(
                                                            onClick = { onDeletePhrase(item.id) }
                                                        ) {
                                                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete phrase")
                                                        }
                                                    }
                                                }
                                                Text(
                                                    text = item.translatedText,
                                                    style = MaterialTheme.typography.titleLarge,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                if (item.transliteration.isNotBlank()) {
                                                    Text(
                                                        text = item.transliteration,
                                                        style = MaterialTheme.typography.bodyMedium
                                                    )
                                                }
                                                Text(
                                                    text = "\"${item.sourceText}\"",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorBanner(message: String) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(14.dp)
        )
    }
}
