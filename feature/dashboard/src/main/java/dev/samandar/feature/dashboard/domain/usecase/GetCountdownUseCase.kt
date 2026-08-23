package dev.samandar.feature.dashboard.domain.usecase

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
    val currentPrayerType: NamozType, // 🍏 NEW: Hozir aynan qaysi ibodat vaqti oralig'i ekanligini belgilaydi
)

class GetCountdownUseCase @Inject constructor() {

    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val uzbZone = ZoneId.of("Asia/Tashkent")

    fun execute(dto: PrayerTimesDto): Flow<CountdownState> = flow {
        while (true) {
            val now = LocalTime.now(uzbZone)

            val bomdod = LocalTime.parse(dto.bomdod, timeFormatter)
            val quyosh = LocalTime.parse(dto.quyosh, timeFormatter)
            val peshin = LocalTime.parse(dto.peshin, timeFormatter)
            val asr = LocalTime.parse(dto.asr, timeFormatter)
            val shom = LocalTime.parse(dto.shom, timeFormatter)
            val xufton = LocalTime.parse(dto.xufton, timeFormatter)

            // Vitr namozini taqriban Xuftondan 30 daqiqa keyinga yoki Xufton bilan bir xil,
            // ammo mustaqil davr qilib belgilaymiz (O'zbekiston taqvimida Xuftondan keyin o'qiladi)
            val vitr = xufton.plusMinutes(30)

            // Triple: (Ekrandagi yozuv, Tugash vaqti, Boshlanish vaqti, Namoz turi)
            val (nextName, nextTime, startTime, currentType) = when {
                now < bomdod -> Quadruple("Bomdod", bomdod, vitr, NamozType.VITR)
                now < quyosh -> Quadruple("Quyosh chiqishi", quyosh, bomdod, NamozType.BOMDOD)
                now < peshin -> Quadruple("Peshin", peshin, quyosh, NamozType.BOMDOD)
                now < asr    -> Quadruple("Asr", asr, peshin, NamozType.PESHIN)
                now < shom   -> Quadruple("Shom", shom, asr, NamozType.ASR)
                now < xufton -> Quadruple("Xufton", xufton, shom, NamozType.SHOM)
                now < vitr   -> Quadruple("Vitr", vitr, xufton, NamozType.XUFTON)
                else         -> Quadruple("Bomdod", bomdod.plusHours(24), vitr, NamozType.VITR)
            }

            val duration = Duration.between(now, nextTime)
            val countdownText = String.format(
                "%02d:%02d:%02d",
                duration.toHours(),
                duration.toMinutes() % 60,
                duration.seconds % 60
            )

            val actualStartTime =
                if (nextTime.isBefore(startTime)) startTime.minusHours(24) else startTime
            val totalDuration = Duration.between(actualStartTime, nextTime).seconds.toFloat()
            val passedDuration = Duration.between(actualStartTime, now).seconds.toFloat()
            val progress =
                if (totalDuration > 0f) (passedDuration / totalDuration).coerceIn(0f, 1f) else 0f

            emit(
                CountdownState(
                    nextPrayerName = nextName,
                    countdownText = countdownText,
                    progress = progress,
                    startTime = startTime.format(timeFormatter),
                    endTime = if (nextTime.isBefore(startTime)) nextTime.minusHours(24)
                        .format(timeFormatter) else nextTime.format(timeFormatter),
                    currentPrayerType = currentType // 🍏 ViewModel uchun eng aniq kompas!
                )
            )
            delay(1000)
        }
    }
}

// Ichki yordamchi to'rtlik klassi
private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)