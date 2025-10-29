package andafitriana.polbeng.ac.id.workmanagerexample

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.delay

class MyWorker(
    context: Context,
    workerParameters: WorkerParameters
) : CoroutineWorker(context, workerParameters) {

    private val TAG: String = "MyWorker" // Ditambahkan untuk logging yang konsisten

    companion object {
        const val PROGRESS = "progress"
        const val COUNTER = "counter"
        const val MESSAGE = "message"
    }

    override suspend fun doWork(): Result {
        // Menggunakan nilai default 10 jika inputData.getInt gagal
        val counter = inputData.getInt(COUNTER, 10)
        if (counter <= 0) return Result.failure()

        // Penggunaan float untuk hasil yang lebih akurat
        val pengali = 100.0f / counter.toFloat()

        Log.d(TAG, "Start counter with Max: $counter")

        for (i in 1..counter) {
            // Hitung nilai progres (0 hingga 100)
            val progressValue = (i * pengali).toInt()

            // ✅ Perbaikan: Menggunakan setProgress(Data)
            // Ini adalah suspend function yang disarankan untuk CoroutineWorker.
            setProgress(workDataOf(PROGRESS to progressValue))

            Log.d(TAG, "Progress: $progressValue%")
            // Waktu tunda yang baik
            delay(500)
        }

        Log.d(TAG, "Finish counter!")
        val output = workDataOf(MESSAGE to "Finish counter!")
        return Result.success(output)
    }
}