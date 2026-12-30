package com.example.kelolacut.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kelolacut.ui.theme.AmberText
import com.example.kelolacut.ui.theme.ErrorRed
import com.example.kelolacut.ui.theme.ForestGreen
import com.example.kelolacut.ui.theme.SoftAmber
import com.example.kelolacut.ui.theme.SoftGreen
import com.example.kelolacut.ui.theme.SoftPeach
import com.example.kelolacut.ui.theme.SoftRed
import com.example.kelolacut.ui.theme.SoftTan
import com.example.kelolacut.ui.theme.WalnutBrown

enum class StatusTone {
    SUCCESS,
    WARNING,
    DANGER,
    NEUTRAL,
    INFO
}

// Label status berbentuk pil dengan palet natural KelolaCut
@Composable
fun StatusChip(
    text: String,
    tone: StatusTone,
    modifier: Modifier = Modifier
) {
    val (backgroundColor, contentColor) = when (tone) {
        StatusTone.SUCCESS -> SoftGreen to ForestGreen
        StatusTone.WARNING -> SoftAmber to AmberText
        StatusTone.DANGER -> SoftRed to ErrorRed
        StatusTone.NEUTRAL -> SoftTan to WalnutBrown
        StatusTone.INFO -> SoftPeach to WalnutBrown
    }

    Box(
        modifier = modifier
            .background(color = backgroundColor, shape = CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
fun StatusChip(
    text: String,
    positive: Boolean,
    modifier: Modifier = Modifier
) {
    StatusChip(
        text = text,
        tone = if (positive) StatusTone.SUCCESS else StatusTone.INFO,
        modifier = modifier
    )
}
