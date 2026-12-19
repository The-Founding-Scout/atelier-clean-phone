package me.bpxdevjr.cleanphone.workers

import android.content.Context
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf

class CleanCacheWorker (context: Context, params: WorkerParameters)
    : Worker(context, params){

    override fun doWork(): Result {
        val folder = inputData.getString("folder") ?: return Result.failure()

        val count = (10..50).random()
        Log.d(TAG, "Nettoyage du dossier $folder ($count fichiers)")

        try {
            for (i in 1..count) {
                Thread.sleep(100)
            }
        } catch (e: Exception) {
            return Result.failure()
        }

        val message = "$count fichiers supprimés"
        Log.d(TAG, message)

        applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LAST_RESULT, message)
            .apply()

        return Result.success(workDataOf("deleted" to count))
    }

    companion object {
        const val TAG = "CleanCacheWorker"
        const val KEY_FOLDER = "folder"
        const val PREFS = "cleanphone"
        const val KEY_LAST_RESULT = "last_result"
    }
}