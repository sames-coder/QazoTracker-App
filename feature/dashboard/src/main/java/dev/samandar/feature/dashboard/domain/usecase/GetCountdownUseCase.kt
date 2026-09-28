package dev.samandar.feature.dashboard.domain.usecase

import android.annotation.SuppressLint
import dev.samandar.core.model.NamozType
import dev.samandar.network.dto.PrayerTimesDto
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.time.Duration
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class CountdownState(
    val nextPrayerName: String,
    val countdownText: String,
    val progress: Float,
    val startTime: String,
    val endTime: String,
    val currentPrayerType: NamozType,
)

class GetCountdownUseCase @Inject constructor() {

    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val uzbZone = ZoneId.of("Asia/Tashkent")

    @SuppressLint("DefaultLocale")
    fun execute(dto: PrayerTimesDto): Flow<CountdownState> = flow {
        while (true) {
            val now = LocalTime.now(uzbZone)

            val bomdod = LocalTime.parse(dto.bomdod, timeFormatter)
            val quyosh = LocalTime.parse(dto.quyosh, timeFormatter)
            val peshin = LocalTime.parse(dto.peshin, timeFormatter)
            val asr = LocalTime.parse(dto.asr, timeFormatter)
            val shom = LocalTime.parse(dto.shom, timeFormatter)
            val xufton = LocalTime.parse(dto.xufton, timeFormatter)
            val vitr = xufton.plusMinutes(30)

            val (nextName, nextTime, startTime, currentType) = when {
                now < bomdod -> Quadruple("Bomdod", bomdod, vitr, NamozType.VITR)
                now < quyosh -> Quadruple("Quyosh chiqishi", quyosh, bomdod, NamozType.BOMDOD)
                now < peshin -> Quadruple("Peshin", peshin, quyosh, NamozType.BOMDOD)
                now < asr    -> Quadruple("Asr", asr, peshin, NamozType.PESHIN)
                now < shom   -> Quadruple("Shom", shom, asr, NamozType.ASR)
                now < xufton -> Quadruple("Xufton", xufton, shom, NamozType.SHOM)
                now < vitr   -> Quadruple("Vitr", vitr, xufton, NamozType.XUFTON)
                else         -> Quadruple("Bomdod", bomdod, vitr, NamozType.VITR) // ⚠️ plusHours(24) OLIB TASHLANDI — LocalTime uchun no-op edi
            }
            var duration = Duration.between(now, nextTime)
            if (duration.isNegative) {
                duration = duration.plusHours(24)
            }

            val countdownText = String.format(
                "%02d:%02d:%02d",
                duration.toHours(),
                duration.toMinutes() % 60,
                duration.seconds % 60
            )

            var totalDuration = Duration.between(startTime, nextTime)
            if (totalDuration.isNegative) totalDuration = totalDuration.plusHours(24)

            var passedDuration = Duration.between(startTime, now)
            if (passedDuration.isNegative) passedDuration = passedDuration.plusHours(24)

            val progress = if (totalDuration.seconds > 0) {
                (passedDuration.seconds.toFloat() / totalDuration.seconds.toFloat()).coerceIn(0f, 1f)
            } else 0f

            emit(
                CountdownState(
                    nextPrayerName = nextName,
                    countdownText = countdownText,
                    progress = progress,
                    startTime = startTime.format(timeFormatter),
                    endTime = nextTime.format(timeFormatter),
                    currentPrayerType = currentType
                )
            )
            delay(1000)
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)