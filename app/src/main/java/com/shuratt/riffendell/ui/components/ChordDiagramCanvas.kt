package com.shuratt.riffendell.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shuratt.riffendell.domain.model.ChordVoicing

@Composable
fun ChordDiagramCanvas(
    chordName: String,
    voicing: ChordVoicing?,
    modifier: Modifier = Modifier,
) {
    val lineColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
    val nutColor = MaterialTheme.colorScheme.onSurface
    val dotColor = MaterialTheme.colorScheme.primary
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Text(
            text = chordName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )

        if (voicing == null || voicing.frets.size < 6) {
            Text(
                text = "N/D",
                style = MaterialTheme.typography.labelMedium,
                color = mutedColor,
                modifier = Modifier.padding(vertical = 24.dp, horizontal = 14.dp),
            )
            return
        }

        if (voicing.baseFret > 1) {
            Text(
                text = "${voicing.baseFret}fr",
                style = MaterialTheme.typography.labelMedium,
                color = mutedColor,
            )
        }

        Canvas(modifier = Modifier.size(width = 68.dp, height = 78.dp)) {
            val topMargin = 14.dp.toPx()
            val sideMargin = 8.dp.toPx()
            val gridWidth = size.width - sideMargin * 2
            val gridHeight = size.height - topMargin - 4.dp.toPx()
            val fretCount = 4
            val stringSpacing = gridWidth / 5f
            val fretSpacing = gridHeight / fretCount

            // Nut or top fret
            drawLine(
                color = if (voicing.baseFret == 1) nutColor else lineColor,
                start = Offset(sideMargin, topMargin),
                end = Offset(sideMargin + gridWidth, topMargin),
                strokeWidth = if (voicing.baseFret == 1) 3.dp.toPx() else 1.dp.toPx(),
            )

            // Frets
            for (fret in 1..fretCount) {
                val y = topMargin + fret * fretSpacing
                drawLine(
                    color = lineColor,
                    start = Offset(sideMargin, y),
                    end = Offset(sideMargin + gridWidth, y),
                    strokeWidth = 1.dp.toPx(),
                )
            }

            // Strings
            for (string in 0 until 6) {
                val x = sideMargin + string * stringSpacing
                drawLine(
                    color = lineColor,
                    start = Offset(x, topMargin),
                    end = Offset(x, topMargin + gridHeight),
                    strokeWidth = 1.dp.toPx(),
                )
            }

            // Barre
            val barreFret = voicing.barre
            if (barreFret != null) {
                val relFret = barreFret - voicing.baseFret + 1
                if (relFret in 1..fretCount) {
                    val firstIdx = voicing.frets.indexOfFirst { it >= barreFret }
                    val lastIdx = voicing.frets.indexOfLast { it >= barreFret }
                    if (firstIdx in 0..5 && lastIdx > firstIdx) {
                        val y = topMargin + (relFret - 0.5f) * fretSpacing
                        val startX = sideMargin + firstIdx * stringSpacing
                        val endX = sideMargin + lastIdx * stringSpacing
                        val barHeight = 8.dp.toPx()
                        drawRoundRect(
                            color = dotColor,
                            topLeft = Offset(startX - 4.dp.toPx(), y - barHeight / 2),
                            size = Size(endX - startX + 8.dp.toPx(), barHeight),
                            cornerRadius = CornerRadius(barHeight / 2, barHeight / 2),
                        )
                    }
                }
            }

            // Open/muted markers & finger dots
            val markerY = topMargin - 7.dp.toPx()
            val dotRadius = 4.5.dp.toPx()
            voicing.frets.take(6).forEachIndexed { stringIdx, fret ->
                val x = sideMargin + stringIdx * stringSpacing
                when {
                    fret < 0 -> {
                        val r = 2.8.dp.toPx()
                        drawLine(mutedColor, Offset(x - r, markerY - r), Offset(x + r, markerY + r), 1.4.dp.toPx())
                        drawLine(mutedColor, Offset(x - r, markerY + r), Offset(x + r, markerY - r), 1.4.dp.toPx())
                    }
                    fret == 0 -> {
                        drawCircle(
                            color = mutedColor,
                            radius = 3.dp.toPx(),
                            center = Offset(x, markerY),
                            style = Stroke(width = 1.4.dp.toPx()),
                        )
                    }
                    else -> {
                        val relFret = fret - voicing.baseFret + 1
                        if (relFret in 1..fretCount) {
                            val y = topMargin + (relFret - 0.5f) * fretSpacing
                            drawCircle(
                                color = dotColor,
                                radius = dotRadius,
                                center = Offset(x, y),
                            )
                        }
                    }
                }
            }
        }
    }
}
