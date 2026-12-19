package me.bpxdevjr.cleanphone.views

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import me.bpxdevjr.cleanphone.R
import me.bpxdevjr.cleanphone.workers.CleanCacheWorker
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var tvResult: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        val btnClean = findViewById<Button>(R.id.btnClean)
        val btnCancel = findViewById<Button>(R.id.btnCancel)
        tvResult = findViewById(R.id.tvResult)

        btnClean.setOnClickListener { netoyer() }
        btnCancel.setOnClickListener { annuler() }

        WorkManager.getInstance(this)
            .getWorkInfosForUniqueWorkLiveData("clean_once")
            .observe(this) { list ->
                val info = list.firstOrNull()
                if (info?.state == WorkInfo.State.SUCCEEDED) {
                    val n = info.outputData.getInt("deleted", 0)
                    tvResult.text = "Dernier nettoyage : $n fichiers supprimés"
                }
            }
    }

    override fun onResume() {
        super.onResume()
        val prefs = getSharedPreferences(CleanCacheWorker.PREFS, MODE_PRIVATE)
        tvResult.text = "Dernier nettoyage : " + (prefs.getString(CleanCacheWorker.KEY_LAST_RESULT, "aucun"))
    }

    private fun netoyer() {
        val folder = "images"

        val constraints = Constraints.Builder()
            .setRequiresCharging(true)
            .setRequiresBatteryNotLow(true)
            .build()

        val request = OneTimeWorkRequestBuilder<CleanCacheWorker>()
            .setConstraints(constraints)
            .setInputData(workDataOf(CleanCacheWorker.KEY_FOLDER to folder))
            .setInitialDelay(5, TimeUnit.SECONDS)
            .build()

        WorkManager.getInstance(this).enqueueUniqueWork("clean_once", ExistingWorkPolicy.KEEP, request)
        Toast.makeText(this, "Nettoyage en cours...", Toast.LENGTH_SHORT).show()
    }

    private fun annuler() {
        WorkManager.getInstance(this).cancelUniqueWork("clean_once")
        Toast.makeText(this, "Nettoyage annulé", Toast.LENGTH_SHORT).show()

    }
}