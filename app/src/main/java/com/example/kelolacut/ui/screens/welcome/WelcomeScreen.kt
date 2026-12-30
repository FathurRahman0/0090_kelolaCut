package com.example.kelolacut.ui.screens.welcome

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kelolacut.R
import com.example.kelolacut.ui.components.AuthSand
import com.example.kelolacut.ui.theme.ChartBrown
import com.example.kelolacut.ui.theme.ForestGreen
import com.example.kelolacut.ui.theme.KelolaCutTheme
import com.example.kelolacut.ui.theme.WarmCream
import com.example.kelolacut.ui.theme.White

@Composable
fun WelcomeScreen(
    onStartClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ForestGreen)
    ) {
        // Bagian atas: logo, ilustrasi, dan teks sambutan
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            WelcomeLogo()

            // Ilustrasi mengisi sisa ruang di tengah
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .padding(vertical = 12.dp)
                        .heightIn(max = 300.dp)
                        .fillMaxHeight()
                        .aspectRatio(0.93f)
                        .background(
                            color = White.copy(alpha = 0.06f),
                            shape = RoundedCornerShape(
                                topStart = 130.dp,
                                topEnd = 130.dp,
                                bottomStart = 28.dp,
                                bottomEnd = 28.dp
                            )
                        )
                ) {
                    BarberIllustration(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    )
                }
            }

            Text(
                text = stringResource(R.string.welcome_tag),
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 1.2.sp,
                color = AuthSand
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.welcome_headline),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = White
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.welcome_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = White.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(28.dp))
        }

        // Bagian bawah: panel krem berisi tombol
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = WarmCream,
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                )
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = onStartClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ForestGreen,
                    contentColor = White
                )
            ) {
                Text(
                    text = stringResource(R.string.welcome_btn_start),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.width(8.dp))

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.welcome_motto),
                style = MaterialTheme.typography.bodySmall,
                color = AuthSand
            )
        }
    }
}

// Logo gunting + tulisan KelolaCut.
@Composable
private fun WelcomeLogo() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(
                    color = White.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(12.dp)
                )
                .border(
                    width = 1.dp,
                    color = White.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ContentCut,
                contentDescription = stringResource(R.string.cd_logo),
                tint = White,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = stringResource(R.string.brand_name_dot),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = White
        )
    }
}

// Ilustrasi cermin dan kursi barber, digambar dengan kode
@Composable
private fun BarberIllustration(modifier: Modifier = Modifier) {
    val wood = ChartBrown
    val chairGreen = Color(0xFF2F6B58)
    val chairDark = Color(0xFF1F5444)
    val mirrorGlass = Color(0xFF123428)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Bayangan lantai
        drawOval(
            color = Color.Black.copy(alpha = 0.25f),
            topLeft = Offset(w * 0.25f, h * 0.88f),
            size = Size(w * 0.5f, h * 0.06f)
        )

        // Rak kecil di kiri dan kanan
        drawRoundRect(
            color = wood.copy(alpha = 0.8f),
            topLeft = Offset(w * 0.04f, h * 0.58f),
            size = Size(w * 0.18f, h * 0.025f),
            cornerRadius = CornerRadius(4.dp.toPx())
        )
        drawRoundRect(
            color = wood.copy(alpha = 0.8f),
            topLeft = Offset(w * 0.78f, h * 0.58f),
            size = Size(w * 0.18f, h * 0.025f),
            cornerRadius = CornerRadius(4.dp.toPx())
        )
        drawRoundRect(
            color = AuthSand,
            topLeft = Offset(w * 0.09f, h * 0.50f),
            size = Size(w * 0.03f, h * 0.08f),
            cornerRadius = CornerRadius(3.dp.toPx())
        )
        drawRoundRect(
            color = AuthSand,
            topLeft = Offset(w * 0.86f, h * 0.50f),
            size = Size(w * 0.03f, h * 0.08f),
            cornerRadius = CornerRadius(3.dp.toPx())
        )

        // Cermin berbentuk lengkung
        val mirrorLeft = w * 0.28f
        val mirrorRight = w * 0.72f
        val mirrorTop = h * 0.08f
        val mirrorBottom = h * 0.62f
        val mirrorRadius = (mirrorRight - mirrorLeft) / 2f

        val mirrorPath = Path().apply {
            addRoundRect(
                RoundRect(
                    left = mirrorLeft,
                    top = mirrorTop,
                    right = mirrorRight,
                    bottom = mirrorBottom,
                    topLeftCornerRadius = CornerRadius(mirrorRadius, mirrorRadius),
                    topRightCornerRadius = CornerRadius(mirrorRadius, mirrorRadius),
                    bottomRightCornerRadius = CornerRadius(12f, 12f),
                    bottomLeftCornerRadius = CornerRadius(12f, 12f)
                )
            )
        }

        drawPath(path = mirrorPath, color = mirrorGlass)
        drawPath(path = mirrorPath, color = wood, style = Stroke(width = 6.dp.toPx()))

        // Kilau di kaca cermin
        drawLine(
            color = White.copy(alpha = 0.15f),
            start = Offset(w * 0.38f, h * 0.30f),
            end = Offset(w * 0.46f, h * 0.18f),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = White.copy(alpha = 0.15f),
            start = Offset(w * 0.42f, h * 0.36f),
            end = Offset(w * 0.54f, h * 0.20f),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Kursi: sandaran, sandaran tangan, dudukan, tiang, dan dasar
        drawRoundRect(
            color = chairGreen,
            topLeft = Offset(w * 0.39f, h * 0.40f),
            size = Size(w * 0.22f, h * 0.26f),
            cornerRadius = CornerRadius(12.dp.toPx())
        )
        drawRoundRect(
            color = wood,
            topLeft = Offset(w * 0.31f, h * 0.56f),
            size = Size(w * 0.05f, h * 0.10f),
            cornerRadius = CornerRadius(4.dp.toPx())
        )
        drawRoundRect(
            color = wood,
            topLeft = Offset(w * 0.64f, h * 0.56f),
            size = Size(w * 0.05f, h * 0.10f),
            cornerRadius = CornerRadius(4.dp.toPx())
        )
        drawRoundRect(
            color = chairGreen,
            topLeft = Offset(w * 0.34f, h * 0.64f),
            size = Size(w * 0.32f, h * 0.09f),
            cornerRadius = CornerRadius(8.dp.toPx())
        )
        drawRoundRect(
            color = chairDark,
            topLeft = Offset(w * 0.5f - 3.dp.toPx(), h * 0.73f),
            size = Size(6.dp.toPx(), h * 0.12f),
            cornerRadius = CornerRadius(2.dp.toPx())
        )
        drawRoundRect(
            color = wood,
            topLeft = Offset(w * 0.38f, h * 0.84f),
            size = Size(w * 0.24f, h * 0.03f),
            cornerRadius = CornerRadius(4.dp.toPx())
        )

        // Hiasan tanda + di kiri dan kanan atas
        val sparkle = 7.dp.toPx()
        listOf(Offset(w * 0.13f, h * 0.30f), Offset(w * 0.87f, h * 0.30f)).forEach { center ->
            drawLine(
                color = AuthSand,
                start = Offset(center.x - sparkle, center.y),
                end = Offset(center.x + sparkle, center.y),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = AuthSand,
                start = Offset(center.x, center.y - sparkle),
                end = Offset(center.x, center.y + sparkle),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun WelcomeScreenPreview() {
    KelolaCutTheme {
        WelcomeScreen()
    }
}
