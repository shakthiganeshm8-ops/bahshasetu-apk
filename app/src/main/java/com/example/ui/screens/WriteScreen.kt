package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint as AndroidPaint
import android.graphics.Path as AndroidPath
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CurriculumCatalog
import com.example.model.IndianLanguage
import com.example.model.RegionalDialect
import com.example.model.UserProfile
import com.example.model.WritingCharacter
import com.example.model.WritingFeedbackResult
import com.example.ui.AiTaskState

@Composable
fun WriteScreen(
    profile: UserProfile,
    feedbackState: AiTaskState<WritingFeedbackResult>,
    onEvaluateHandwriting: (Bitmap, WritingCharacter, IndianLanguage, RegionalDialect) -> Unit,
    onResetFeedback: () -> Unit,
    onSpeakPhrase: (String, String) -> Unit,
) {
    val activeLanguage = remember(profile.selectedLanguageId) {
        CurriculumCatalog.findLanguage(profile.selectedLanguageId)
    }
    val activeDialect = remember(activeLanguage, profile.selectedDialectId) {
        CurriculumCatalog.findDialect(activeLanguage, profile.selectedDialectId)
    }
    val characters = activeLanguage.writingCharacters

    var selectedChar by remember(activeLanguage.id) { mutableStateOf(characters.first()) }
    var showGuide by remember { mutableStateOf(true) }
    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var canvasSize by remember { mutableStateOf(IntSize(512, 512)) }
    var emptyStrokeWarning by remember { mutableStateOf(false) }

    LaunchedEffect(activeLanguage.id) {
        selectedChar = activeLanguage.writingCharacters.first()
        strokes.clear()
        currentStroke = emptyList()
        onResetFeedback()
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
                text = "${activeLanguage.scriptName} Writing Studio",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Trace and master ${activeLanguage.name} script characters with live AI stroke coaching.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Character Selector Strip
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(characters, key = { it.id }) { charItem ->
                    val isSelected = charItem.id == selectedChar.id
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedChar = charItem
                            strokes.clear()
                            currentStroke = emptyList()
                            emptyStrokeWarning = false
                            onResetFeedback()
                        },
                        label = {
                            Text(
                                text = "${charItem.character}  (${charItem.transliteration})",
                                style = MaterialTheme.typography.titleSmall
                            )
                        },
                        modifier = Modifier.testTag("write_char_${charItem.id}")
                    )
                }
            }

            // Target Character Info Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = selectedChar.character,
                                fontSize = 34.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${selectedChar.category} • \"${selectedChar.transliteration}\" (${selectedChar.phoneticHint})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Stroke: ${selectedChar.strokeTip}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Example: ${selectedChar.sampleWord} — ${selectedChar.sampleMeaning}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(
                        onClick = { onSpeakPhrase(selectedChar.character, activeLanguage.localeTag) }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Hear letter sound",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Interactive Drawing Canvas
            val inkColor = MaterialTheme.colorScheme.onSurface
            val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
            val canvasBg = MaterialTheme.colorScheme.surface

            Card(
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                colors = CardDefaults.cardColors(containerColor = canvasBg),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(270.dp)
                        .clip(MaterialTheme.shapes.large)
                        .onSizeChanged { canvasSize = it }
                        .pointerInput(selectedChar.id) {
                            detectDragGestures(
                                onDragStart = { startOffset ->
                                    emptyStrokeWarning = false
                                    currentStroke = listOf(startOffset)
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    currentStroke = currentStroke + change.position
                                },
                                onDragEnd = {
                                    if (currentStroke.size > 1) {
                                        strokes.add(currentStroke)
                                    }
                                    currentStroke = emptyList()
                                },
                                onDragCancel = {
                                    currentStroke = emptyList()
                                }
                            )
                        }
                        .testTag("handwriting_canvas")
                ) {
                    if (showGuide) {
                        Text(
                            text = selectedChar.character,
                            fontSize = 165.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f),
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Subtle calligraphy guide lines
                        val midX = size.width / 2f
                        val midY = size.height / 2f
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, midY),
                            end = Offset(size.width, midY),
                            strokeWidth = 2f
                        )
                        drawLine(
                            color = gridColor,
                            start = Offset(midX, 0f),
                            end = Offset(midX, size.height),
                            strokeWidth = 2f
                        )

                        fun drawStrokePath(points: List<Offset>) {
                            if (points.size < 2) return
                            val path = Path().apply {
                                moveTo(points.first().x, points.first().y)
                                for (i in 1 until points.size) {
                                    lineTo(points[i].x, points[i].y)
                                }
                            }
                            drawPath(
                                path = path,
                                color = inkColor,
                                style = Stroke(
                                    width = 16f,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }

                        strokes.forEach { drawStrokePath(it) }
                        drawStrokePath(currentStroke)
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        IconButton(onClick = { showGuide = !showGuide }) {
                            Icon(
                                imageVector = if (showGuide) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                contentDescription = if (showGuide) "Hide tracing guide" else "Show tracing guide"
                            )
                        }
                    }
                }
            }

            // Canvas Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (strokes.isNotEmpty()) {
                            strokes.removeAt(strokes.lastIndex)
                        }
                    },
                    enabled = strokes.isNotEmpty(),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Undo")
                }

                OutlinedButton(
                    onClick = {
                        strokes.clear()
                        currentStroke = emptyList()
                        emptyStrokeWarning = false
                        onResetFeedback()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("clear_canvas_button")
                ) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Clear")
                }
            }

            if (emptyStrokeWarning) {
                Text(
                    text = "Trace '${selectedChar.character}' on the pad above before checking!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    if (strokes.isEmpty()) {
                        emptyStrokeWarning = true
                    } else {
                        val bmp = renderStrokesToBitmap(strokes.toList(), canvasSize)
                        onEvaluateHandwriting(bmp, selectedChar, activeLanguage, activeDialect)
                    }
                },
                enabled = feedbackState !is AiTaskState.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("evaluate_writing_button")
            ) {
                if (feedbackState is AiTaskState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Analyzing ${activeLanguage.scriptName} Strokes...")
                } else {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Check Handwriting (+15 XP)")
                }
            }

            when (feedbackState) {
                is AiTaskState.Success -> {
                    val res = feedbackState.data
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (res.isGoodMatch) MaterialTheme.colorScheme.tertiaryContainer
                            else MaterialTheme.colorScheme.secondaryContainer
                        ),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (res.isGoodMatch) "Great Match! (+15 XP)" else "Keep Practicing!",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${res.accuracyScore}%",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "Recognized: ${res.recognizedCharacter}",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = res.strokeFeedback,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = res.encouragement,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                is AiTaskState.Error -> {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = feedbackState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
                else -> Unit
            }
        }
    }
}

private fun renderStrokesToBitmap(
    strokes: List<List<Offset>>,
    sourceSize: IntSize
): Bitmap {
    val targetDim = 512
    val bitmap = Bitmap.createBitmap(targetDim, targetDim, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    canvas.drawColor(android.graphics.Color.WHITE)

    val paint = AndroidPaint().apply {
        color = android.graphics.Color.BLACK
        style = AndroidPaint.Style.STROKE
        strokeWidth = 22f
        strokeCap = AndroidPaint.Cap.ROUND
        strokeJoin = AndroidPaint.Join.ROUND
        isAntiAlias = true
    }

    val scaleX = targetDim.toFloat() / sourceSize.width.coerceAtLeast(1)
    val scaleY = targetDim.toFloat() / sourceSize.height.coerceAtLeast(1)

    strokes.forEach { stroke ->
        if (stroke.size >= 2) {
            val path = AndroidPath()
            path.moveTo(stroke.first().x * scaleX, stroke.first().y * scaleY)
            for (i in 1 until stroke.size) {
                path.lineTo(stroke[i].x * scaleX, stroke[i].y * scaleY)
            }
            canvas.drawPath(path, paint)
        }
    }
    return bitmap
}
