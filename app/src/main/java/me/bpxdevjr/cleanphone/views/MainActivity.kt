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
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import me.bpxdevjr.cleanphone.R
import me.bpxdevjr.cleanphone.workers.CleanCacheWorker
import java.util.UUID
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var tvResult: TextView
    private var requestId: UUID? = null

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
    }

    override fun onResume() {
        super.onResume()
        val prefs = getSharedPreferences(CleanCacheWorker.PREFS, MODE_PRIVATE)
        tvResult.text =
            "Dernier nettoyage : " + (prefs.getString(CleanCacheWorker.KEY_LAST_RESULT, "aucun"))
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

        requestId = request.id
        WorkManager.getInstance(this).enqueue(request)

        WorkManager.getInstance(this)
            .getWorkInfoByIdLiveData(request.id)
            .observe(this) { it ->
                if (it?.state == WorkInfo.State.SUCCEEDED) {
                    val n = it.outputData.getInt("deleted", 0)
                    tvResult.text = "Dernier nettoyage : $n fichiers supprimés"
                }
            }

        Toast.makeText(this, "Nettoyage en cours...", Toast.LENGTH_SHORT).show()
    }

    private fun annuler() {
        val id = requestId

        if (id != null) {
            WorkManager.getInstance(this).cancelWorkById(id)
            requestId = null
            Toast.makeText(this, "Nettoyage annulé", Toast.LENGTH_SHORT).show()
        }
    }
}