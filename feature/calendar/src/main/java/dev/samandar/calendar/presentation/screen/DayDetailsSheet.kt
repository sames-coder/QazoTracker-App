package dev.samandar.calendar.presentation.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.core.database.entity.QazoCalendarEntity
import dev.samandar.core.model.NamozType
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

// ─────────────────────────────────────────────────────────────────────────────
// DAY DETAILS SHEET — Premium "Zanjir" (Chain) dizayni
// ─────────────────────────────────────────────────────────────────────────────

private object SheetTokens {
    val NodeSize    = 34.dp
    val LineWidth   = 2.dp
    val GutterWidth = 34.dp
}

private enum class PrayerNodeState { DONE, AVAILABLE, LOCKED, FUTURE, PENDING }

private fun resolveState(
    isDone: Boolean,
    isFuture: Boolean,
    isGapLocked: Boolean,
    isPending: Boolean,
): PrayerNodeState = when {
    isPending   -> PrayerNodeState.PENDING
    isDone      -> PrayerNodeState.DONE
    isFuture    -> PrayerNodeState.FUTURE
    isGapLocked -> PrayerNodeState.LOCKED
    else        -> PrayerNodeState.AVAILABLE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDetailsSheet(
    date: LocalDate,
    entity: QazoCalendarEntity?,
    markableTypes: Set<NamozType>,
    pendingType: NamozType?,
    today: LocalDate,
    onDismiss: () -> Unit,
    onPrayerClick: (NamozType) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isFuture   = date.isAfter(today)
    val types      = remember { NamozType.entries }
    val scrollState = rememberScrollState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState       = sheetState,
        containerColor   = MaterialTheme.colorScheme.background,
        shape            = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 14.dp, bottom = 4.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.background),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(
                    bottom = WindowInsets.navigationBars
                        .asPaddingValues()
                        .calculateBottomPadding() + 20.dp
                ),
        ) {
            SheetHeader(date = date, isFuture = isFuture, entity = entity)

            Spacer(Modifier.height(20.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                types.forEachIndexed { index, type ->
                    val prayerValue = entity?.valueFor(type) ?: 0
                    val isDone      = prayerValue == 1
                    val isGapLocked = !isFuture && !isDone && type !in markableTypes
                    val isPending   = type == pendingType

                    val prevDone = if (index == 0) true
                    else (entity?.valueFor(types[index - 1]) ?: 0) == 1

                    StaggeredEntry(index = index) {
                        ChainRow(
                            type         = type,
                            state        = resolveState(isDone, isFuture, isGapLocked, isPending),
                            isFirst      = index == 0,
                            isLast       = index == types.lastIndex,
                            lineLitAbove = prevDone,
                            lineLitBelow = isDone,
                            onClick      = { if (!isFuture && !isDone && !isGapLocked && !isPending) onPrayerClick(type) },
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun StaggeredEntry(index: Int, content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(index * 35L)
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220)) + slideInHorizontally(
            initialOffsetX = { it / 8 },
            animationSpec = tween(220, easing = FastOutSlowInEasing),
        ),
    ) {
        content()
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SHEET HEADER
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SheetHeader(
    date: LocalDate,
    isFuture: Boolean,
    entity: QazoCalendarEntity?,
) {
    val monthName = remember(date) {
        date.month
            .getDisplayName(TextStyle.FULL_STANDALONE, Locale("uz"))
            .replaceFirstChar { it.uppercase() }
    }
    val weekdayName = remember(date) {
        date.dayOfWeek
            .getDisplayName(TextStyle.FULL_STANDALONE, Locale("uz"))
            .replaceFirstChar { it.uppercase() }
    }
    val readCount = entity?.readCount ?: 0
    val allDone   = readCount >= 6
    val pct       = (readCount / 6f).coerceIn(0f, 1f)

    val animPct by animateFloatAsState(
        targetValue   = pct,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label         = "header_ring",
    )

    val ringColor = when {
        isFuture -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
        allDone  -> MaterialTheme.colorScheme.primary
        pct > 0f -> CalendarColors.Partial
        else     -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
    }

    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text       = "${date.dayOfMonth} $monthName ${date.year}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color      = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = when {
                    isFuture       -> "Hali kelmagan kun"
                    allDone        -> "Barchasi bajarildi"
                    readCount == 0 -> "Hali boshlanmagan"
                    else           -> "$readCount / 6 namoz bajarildi"
                },
                fontSize = 13.sp,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            )
        }

        if (!isFuture) {
            Box(contentAlignment = Alignment.Center) {
                HeaderRing(progress = animPct, color = ringColor, size = 52.dp)
                Text(
                    text       = "$readCount/6",
                    style = MaterialTheme.typography.bodyMedium,
                    color      = if (allDone) ringColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                )
            }
        }
    }
}

@Composable
private fun HeaderRing(progress: Float, color: Color, size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val stroke  = 4.dp.toPx()
        val inset   = stroke / 2f
        val arcSize = Size(this.size.width - stroke, this.size.height - stroke)

        drawArc(
            color      = color.copy(alpha = 0.14f),
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter  = false,
            style      = Stroke(width = stroke, cap = StrokeCap.Round),
            topLeft    = Offset(inset, inset),
            size       = arcSize,
        )
        if (progress > 0f) {
            drawArc(
                color      = color,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter  = false,
                style      = Stroke(width = stroke, cap = StrokeCap.Round),
                topLeft    = Offset(inset, inset),
                size       = arcSize,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// ZANJIR QATORI
//
// ⚠️ MUHIM: Row.height(IntrinsicSize.Min) — bu gutter (fillMaxHeight)
// va karta o'rtasidagi "doiraviy o'lcham" bug'ini hal qiladi.
// Buni olib tashlasangiz, chiziq cheksiz cho'zilib, faqat 1-qator
// ko'rinadigan bugga qaytasiz (rasmda ko'rgan muammo).
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ChainRow(
    type: NamozType,
    state: PrayerNodeState,
    isFirst: Boolean,
    isLast: Boolean,
    lineLitAbove: Boolean,
    lineLitBelow: Boolean,
    onClick: () -> Unit,
) {
    val isInteractive = state == PrayerNodeState.AVAILABLE

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min), // ⬅️ MUHIM TUZATISH
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ChainGutter(
            state        = state,
            isFirst      = isFirst,
            isLast       = isLast,
            lineLitAbove = lineLitAbove,
            lineLitBelow = lineLitBelow,
        )

        Spacer(Modifier.width(12.dp))

        ChainCard(
            type          = type,
            state         = state,
            isInteractive = isInteractive,
            onClick       = onClick,
            modifier      = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ChainGutter(
    state: PrayerNodeState,
    isFirst: Boolean,
    isLast: Boolean,
    lineLitAbove: Boolean,
    lineLitBelow: Boolean,
) {
    val litColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
    val dimColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.18f)

    val topColor by animateColorAsState(
        targetValue   = if (lineLitAbove) litColor else dimColor,
        animationSpec = tween(400),
        label         = "line_top_${state.name}",
    )
    val bottomColor by animateColorAsState(
        targetValue   = if (lineLitBelow) litColor else dimColor,
        animationSpec = tween(400),
        label         = "line_bottom_${state.name}",
    )

    Column(
        modifier = Modifier
            .width(SheetTokens.GutterWidth)
            .fillMaxHeight(), // Endi Row.height(IntrinsicSize.Min) tufayli xavfsiz — chekli qiymatga moslashadi
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .width(SheetTokens.LineWidth)
                .background(if (isFirst) Color.Transparent else topColor),
        )

        ChainNode(state = state)

        Box(
            modifier = Modifier
                .weight(1f)
                .width(SheetTokens.LineWidth)
                .background(if (isLast) Color.Transparent else bottomColor),
        )
    }
}

@Composable
private fun ChainNode(state: PrayerNodeState) {
    val bg by animateColorAsState(
        targetValue = when (state) {
            PrayerNodeState.DONE      -> MaterialTheme.colorScheme.primary
            PrayerNodeState.PENDING   -> MaterialTheme.colorScheme.primary
            PrayerNodeState.AVAILABLE -> MaterialTheme.colorScheme.onSurface.copy(0.1f)
            PrayerNodeState.LOCKED    -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.01f)
            PrayerNodeState.FUTURE    -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "node_bg",
    )
    val border = when (state) {
        PrayerNodeState.DONE      -> MaterialTheme.colorScheme.primary
        PrayerNodeState.AVAILABLE -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
        PrayerNodeState.LOCKED    -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
        PrayerNodeState.PENDING   -> MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
        PrayerNodeState.FUTURE    -> Color.Transparent
    }

    Box(
        modifier = Modifier
            .size(SheetTokens.NodeSize)
            .clip(CircleShape)
            .background(bg)
            .border(width = 1.5.dp, color = border, shape = CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = state,
            transitionSpec = { scaleIn(tween(180)) togetherWith fadeOut(tween(100)) },
            label = "node_icon",
        ) { s ->
            when (s) {
                PrayerNodeState.DONE -> Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
                PrayerNodeState.PENDING -> CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                )
                PrayerNodeState.LOCKED -> Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                    modifier = Modifier.size(14.dp),
                )
                PrayerNodeState.AVAILABLE, PrayerNodeState.FUTURE -> Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(
                            if (s == PrayerNodeState.AVAILABLE)
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                            else
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
                        ),
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// KONTENT KARTASI
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ChainCard(
    type: NamozType,
    state: PrayerNodeState,
    isInteractive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor by animateColorAsState(
        targetValue = when (state) {
            PrayerNodeState.DONE   -> MaterialTheme.colorScheme.primary.copy(alpha = 0.055f)
            PrayerNodeState.LOCKED -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.045f)
            else -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                alpha = if (state == PrayerNodeState.FUTURE) 0.35f else 1f
            )
        },
        animationSpec = spring(),
        label = "card_bg_${type.name}",
    )
    val borderColor by animateColorAsState(
        targetValue = when (state) {
            PrayerNodeState.DONE   -> MaterialTheme.colorScheme.primary
            PrayerNodeState.LOCKED -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
            else -> Color.Transparent
        },
        label = "card_border_${type.name}",
    )

    Row(
        modifier = modifier
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text       = type.displayNameUz,
                fontSize   = 15.sp,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = when (state) {
                    PrayerNodeState.DONE   -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    PrayerNodeState.FUTURE -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)
                    else                   -> MaterialTheme.colorScheme.onSurface
                },
            )
            Spacer(Modifier.height(1.dp))
            AnimatedContent(
                targetState = state,
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(120)) },
                label = "card_subtext",
            ) { s ->
                Text(
                    text = when (s) {
                        PrayerNodeState.LOCKED -> "Avval oldingi kunni to'ldiring"
                        else -> type.gridDisplayName()
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize   = 12.sp,
                    fontWeight = if (s == PrayerNodeState.LOCKED) FontWeight.Medium else FontWeight.Normal,
                    color = if (s == PrayerNodeState.LOCKED)
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                )
            }
        }

        Spacer(Modifier.width(10.dp))

        AnimatedContent(
            targetState = state,
            transitionSpec = { (fadeIn(tween(180)) + scaleIn(tween(180))) togetherWith fadeOut(tween(100)) },
            label = "card_trailing",
        ) { s ->
            when (s) {
                PrayerNodeState.AVAILABLE -> TextButton(
                    onClick  = onClick,
                    modifier = Modifier.height(34.dp),
                    shape    = RoundedCornerShape(10.dp),
                    colors   = ButtonDefaults.textButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                    ),
                ) {
                    Text(
                        text       = "Ado qilish",
                        color      = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize   = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                PrayerNodeState.PENDING -> CircularProgressIndicator(
                    modifier    = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color       = MaterialTheme.colorScheme.primary,
                )

                PrayerNodeState.DONE -> Text(
                    text       = "Bajarildi",
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize   = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color      = MaterialTheme.colorScheme.primary,
                )

                PrayerNodeState.LOCKED, PrayerNodeState.FUTURE -> Spacer(Modifier.width(0.dp))
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// EXTENSIONS
// ─────────────────────────────────────────────────────────────────────────────

private fun QazoCalendarEntity.valueFor(type: NamozType): Int = when (type) {
    NamozType.BOMDOD -> bomdod
    NamozType.PESHIN -> peshin
    NamozType.ASR    -> asr
    NamozType.SHOM   -> shom
    NamozType.XUFTON -> xufton
    NamozType.VITR   -> vitr
}

val NamozType.displayNameUz: String get() = when (this) {
    NamozType.BOMDOD -> "Bomdod"
    NamozType.PESHIN -> "Peshin"
    NamozType.ASR    -> "Asr"
    NamozType.SHOM   -> "Shom"
    NamozType.XUFTON -> "Xufton"
    NamozType.VITR   -> "Vitr"
}

fun NamozType.gridDisplayName(): String = when (this) {
    NamozType.BOMDOD -> "Fajr"
    NamozType.PESHIN -> "Dhuhr"
    NamozType.ASR    -> "Asr"
    NamozType.SHOM   -> "Maghrib"
    NamozType.XUFTON -> "Isha"
    NamozType.VITR   -> "Witr"
}

@Composable
private fun Canvas(
    modifier: Modifier,
    onDraw: DrawScope.() -> Unit,
) = androidx.compose.foundation.Canvas(modifier = modifier, onDraw = onDraw)