package dev.samandar.feature.dashboard.workmanager


import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dev.samandar.core.database.repository.QazoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@HiltWorker
class MidnightSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: QazoRepository // 🔥 Bizning tozalangan optimal repository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            // 🔄 SQLite darajasidagi bitta tranzaksiya: o'qilmaganlarni qazoga o'tkazadi va panelni reset qiladi
            repository.checkAndProcessMidnightSync()
            Result.success()
        } catch (e: Exception) {
            // Xatolik bo'lsa tizim qayta urinib ko'radi
            Result.retry()
        }
    }
}