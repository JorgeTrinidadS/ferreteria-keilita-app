package com.example.ferreterakeilita.ui.screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ferreterakeilita.R
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

private val NavyCenter  = Color(0xFF22277A)
private val NavyDeep    = Color(0xFF0F1245)
private val GoldOrange  = Color(0xFFF5A623)
private val GoldBright  = Color(0xFFFFD700)
private val White70     = Color(0xB3FFFFFF)

@Composable
fun SplashScreen(onFinished: () -> Unit) {

    var logoVisible by remember { mutableStateOf(false) }
    var textVisible by remember { mutableStateOf(false) }

    // ── Logo entry ──────────────────────────────────────────────────────────
    val logoScale by animateFloatAsState(
        targetValue      = if (logoVisible) 1f else 0.12f,
        animationSpec    = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness    = Spring.StiffnessMediumLow,
        ),
        label = "logoScale",
    )
    val logoAlpha by animateFloatAsState(
        targetValue   = if (logoVisible) 1f else 0f,
        animationSpec = tween(450, easing = LinearOutSlowInEasing),
        label = "logoAlpha",
    )

    // ── Text entry ──────────────────────────────────────────────────────────
    val textAlpha by animateFloatAsState(
        targetValue   = if (textVisible) 1f else 0f,
        animationSpec = tween(600),
        label = "textAlpha",
    )
    val textSlide by animateFloatAsState(
        targetValue   = if (textVisible) 0f else 28f,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "textSlide",
    )

    // ── Infinite: comet rotation ─────────────────────────────────────────
    val infinite = rememberInfiniteTransition(label = "splash")

    val cometAngle by infinite.animateFloat(
        initialValue  = 0f,
        targetValue   = 360f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing)),
        label = "cometAngle",
    )

    // ── Infinite: pulse rings ────────────────────────────────────────────
    val ring1Scale by infinite.animateFloat(
        initialValue  = 1f, targetValue = 1.55f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "r1s",
    )
    val ring1Alpha by infinite.animateFloat(
        initialValue  = 0.55f, targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "r1a",
    )
    val ring2Scale by infinite.animateFloat(
        initialValue  = 1f, targetValue = 1.55f,
        animationSpec = infiniteRepeatable(tween(1800, delayMillis = 600, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "r2s",
    )
    val ring2Alpha by infinite.animateFloat(
        initialValue  = 0.55f, targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(1800, delayMillis = 600, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "r2a",
    )

    // ── Infinite: logo glow ──────────────────────────────────────────────
    val glowAlpha by infinite.animateFloat(
        initialValue  = 0.15f, targetValue = 0.38f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Reverse),
        label = "glow",
    )

    // ── Orchestration ────────────────────────────────────────────────────
    LaunchedEffect(Unit) {
        delay(120)
        logoVisible = true
        delay(680)
        textVisible = true
        delay(1800)
        onFinished()
    }

    // ── UI ───────────────────────────────────────────────────────────────
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to NavyCenter,
                        0.55f to Color(0xFF181D62),
                        1.0f to NavyDeep,
                    ),
                )
            ),
        contentAlignment = Alignment.Center,
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {

            // ── Logo zone ─────────────────────────────────────────────────
            Box(
                contentAlignment = Alignment.Center,
                modifier         = Modifier.size(280.dp),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val baseR = size.minDimension / 2f

                    // Soft glow behind logo
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                GoldOrange.copy(alpha = glowAlpha),
                                GoldOrange.copy(alpha = 0f),
                            ),
                            center = Offset(cx, cy),
                            radius = baseR * 0.72f,
                        ),
                        radius = baseR * 0.72f,
                        center = Offset(cx, cy),
                    )

                    if (logoVisible) {
                        // Pulse ring 1
                        drawCircle(
                            color  = GoldOrange,
                            radius = baseR * 0.68f * ring1Scale,
                            center = Offset(cx, cy),
                            alpha  = ring1Alpha,
                            style  = Stroke(width = 2.2.dp.toPx()),
                        )
                        // Pulse ring 2
                        drawCircle(
                            color  = GoldOrange,
                            radius = baseR * 0.68f * ring2Scale,
                            center = Offset(cx, cy),
                            alpha  = ring2Alpha,
                            style  = Stroke(width = 1.6.dp.toPx()),
                        )

                        // Comet trail (30 fading dots behind the head)
                        val orbitR   = baseR * 0.75f
                        val tailLen  = 28
                        for (i in tailLen downTo 1) {
                            val angle = (cometAngle - i * 7.0) * Math.PI / 180.0
                            val x = cx + orbitR * cos(angle).toFloat()
                            val y = cy + orbitR * sin(angle).toFloat()
                            val t = 1f - i.toFloat() / tailLen
                            drawCircle(
                                color  = GoldOrange,
                                radius = 4.2.dp.toPx() * t,
                                center = Offset(x, y),
                                alpha  = t * 0.85f,
                            )
                        }
                        // Comet head – bright white dot
                        val headRad = cometAngle * Math.PI / 180.0
                        drawCircle(
                            color  = GoldBright,
                            radius = 5.dp.toPx(),
                            center = Offset(
                                cx + orbitR * cos(headRad).toFloat(),
                                cy + orbitR * sin(headRad).toFloat(),
                            ),
                            alpha = 0.95f,
                        )
                    }
                }

                Image(
                    painter            = painterResource(id = R.drawable.logo_ferreteria),
                    contentDescription = null,
                    contentScale       = ContentScale.Fit,
                    modifier           = Modifier
                        .size(196.dp)
                        .graphicsLayer(
                            scaleX = logoScale,
                            scaleY = logoScale,
                            alpha  = logoAlpha,
                        ),
                )
            }

            Spacer(Modifier.height(20.dp))

            // ── Title ─────────────────────────────────────────────────────
            Text(
                text       = "FERRETERÍA KEILITA",
                style      = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color      = GoldOrange,
                letterSpacing = 2.sp,
                textAlign  = TextAlign.Center,
                modifier   = Modifier
                    .offset(y = textSlide.dp)
                    .graphicsLayer(alpha = textAlpha),
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text      = "Sistema de Gestión Integral",
                style     = MaterialTheme.typography.bodyMedium,
                color     = White70,
                letterSpacing = 0.8.sp,
                modifier  = Modifier
                    .offset(y = textSlide.dp)
                    .graphicsLayer(alpha = textAlpha),
            )

            Spacer(Modifier.height(52.dp))

            // ── Loading dots ─────────────────────────────────────────────
            if (textVisible) {
                PulsingDots()
            }
        }
    }
}

// ── Three staggered pulsing dots ─────────────────────────────────────────────

@Composable
private fun PulsingDots() {
    val inf = rememberInfiniteTransition(label = "dots")
    val delays = listOf(0, 220, 440)
    val alphas = delays.map { d ->
        inf.animateFloat(
            initialValue  = 0.2f,
            targetValue   = 1f,
            animationSpec = infiniteRepeatable(
                animation    = tween(560, easing = FastOutSlowInEasing),
                repeatMode   = RepeatMode.Reverse,
                initialStartOffset = StartOffset(d),
            ),
            label = "dot$d",
        )
    }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        alphas.forEach { alphaState ->
            Surface(
                shape    = CircleShape,
                color    = GoldOrange.copy(alpha = alphaState.value),
                modifier = Modifier.size(9.dp),
            ) {}
        }
    }
}
