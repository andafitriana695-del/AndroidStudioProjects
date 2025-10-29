package andafitriana.polbeng.ac.id.workmanagerexample

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkQuery
import androidx.work.workDataOf
import andafitriana.polbeng.ac.id.workmanagerexample.databinding.ActivityMainBinding
import java.util.UUID
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private val workManager by lazy {
        WorkManager.getInstance(applicationContext)
    }

    private val constraints = Constraints.Builder()
        //.setRequiredNetworkType(NetworkType.CONNECTED)
       // .setRequiresStorageNotLow(true)
     //   .setRequiresBatteryNotLow(true)
        .build()

    // Menggunakan MyWorker sebagai referensi konstanta
    private val maxCounter = workDataOf(MyWorker.COUNTER to 10)

    // Variabel binding sudah benar
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnImageDownload.setOnClickListener {
            showLottieAnimation()
            binding.tvProgress.visibility = View.VISIBLE
            binding.downloadLayout.visibility = View.GONE
            createOneTimeWorkRequest()
        }

        binding.btnQueryWork.setOnClickListener {
            queryWorkInfo()
        }
    }

    private fun showLottieAnimation() {
        binding.animationView.visibility = View.VISIBLE
    }

    private fun hideLottieAnimation() {
        binding.animationView.visibility = View.GONE
    }

    private fun createOneTimeWorkRequest() {
        // PERBAIKAN 1: Batalkan semua work lama untuk memastikan eksekusi baru
        workManager.cancelAllWork()

        val imageWorker = OneTimeWorkRequestBuilder<MyWorker>()
            .setInputData(maxCounter)
            .setConstraints(constraints)
            .addTag("imageWork")
            .build()

        // PERBAIKAN 2: Mengubah KEEP menjadi REPLACE untuk mencegah work lama macet
        workManager.enqueueUniqueWork(
            "oneTimeImageDownload",
            ExistingWorkPolicy.REPLACE,
            imageWorker
        )

        observeWork(imageWorker.id)
    }

    private fun observeWork(id: UUID) {
        workManager.getWorkInfoByIdLiveData(id)
            .observe(this) { info ->
                if (info != null) {

                    // Ambil nilai progress di sini
                    val value = info.progress.getInt(MyWorker.PROGRESS, 0)

                    // Selalu perbarui UI saat status BUKAN SUCCEEDED, FAILED, atau CANCELLED
                    if (info.state == WorkInfo.State.RUNNING || info.state == WorkInfo.State.ENQUEUED) {
                        binding.tvProgress.text = "Progress $value%"
                    }

                    // Selesai
                    if (info.state.isFinished) {
                        // Pastikan progres akhir ditampilkan 100% jika SUCCEEDED
                        if (info.state == WorkInfo.State.SUCCEEDED) {
                            binding.tvProgress.text = "Progress 100%"
                        }

                        // Menghilangkan tampilan progres dan memunculkan tombol query
                        hideLottieAnimation()
                        binding.tvProgress.visibility = View.GONE
                        binding.btnImageDownload.visibility = View.GONE
                        binding.btnQueryWork.visibility = View.VISIBLE
                        binding.downloadLayout.visibility = View.VISIBLE

                        val message = info.outputData.getString(MyWorker.MESSAGE)
                        if (message != null) {
                            Toast.makeText(applicationContext, message, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
    }

    // Fungsi periodik dan delayed worker yang ditambahkan untuk kelengkapan
    private fun createPeriodicWorkRequest() {
        val imageWorker = PeriodicWorkRequestBuilder<MyWorker>(
            2, TimeUnit.MINUTES)
            .setInputData(maxCounter)
            .setConstraints(constraints)
            .addTag("imageWork")
            .build()
        workManager.enqueueUniquePeriodicWork(
            "periodicImageDownload",
            ExistingPeriodicWorkPolicy.KEEP,
            imageWorker
        )
        observeWork(imageWorker.id)
    }

    private fun createDelayedWorkRequest() {
        val imageWorker = OneTimeWorkRequestBuilder<MyWorker>()
            .setInputData(maxCounter)
            .setConstraints(constraints)
            .setInitialDelay(30, TimeUnit.SECONDS)
            .addTag("imageWork")
            .build()
        workManager.enqueueUniqueWork(
            "delayedImageDownload",
            ExistingWorkPolicy.REPLACE,
            imageWorker
        )
        observeWork(imageWorker.id)
    }

    private fun queryWorkInfo() {
        val workQuery = WorkQuery.Builder
            .fromTags(listOf("imageWork"))
            .addStates(listOf(WorkInfo.State.SUCCEEDED))
            .addUniqueWorkNames(
                listOf("oneTimeImageDownload", "delayedImageDownload", "periodicImageDownload")
            )
            .build()

        workManager.getWorkInfosLiveData(workQuery).observe(this) {
            binding.tvWorkInfo.visibility = View.VISIBLE
            // Perlu memastikan R.plurals.text_work_desc ada di strings.xml
            binding.tvWorkInfo.text =
                resources.getQuantityString(R.plurals.text_work_desc, it.size, it.size)
        }
    }
}