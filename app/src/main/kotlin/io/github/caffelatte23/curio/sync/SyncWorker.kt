package io.github.caffelatte23.curio.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import io.github.caffelatte23.curio.CurioApplication
import java.time.Duration

/** アプリを閉じていても同期する。 */
class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val settled = (applicationContext as CurioApplication).synchronizer.sync()
        return if (settled) Result.success() else Result.retry()
    }
}

/** 同期をいつ動かすかを決める。同じ名前の仕事は1つしか並ばない。 */
class SyncScheduler(private val context: Context) {
    private val constraints = Constraints(requiredNetworkType = NetworkType.CONNECTED)

    /** 今すぐ同期し、そのあと15分ごとに続ける。 */
    fun start() {
        enqueue(Duration.ZERO)
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "sync-periodic",
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<SyncWorker>(Duration.ofMinutes(15))
                // 始めの1回は上で行う
                .setInitialDelay(Duration.ofMinutes(15))
                .setConstraints(constraints)
                .build(),
        )
    }

    /** 続けて変えたときにまとめて送れるよう、少し待ってから同期する。 */
    fun soon() = enqueue(Duration.ofSeconds(5))

    private fun enqueue(delay: Duration) {
        WorkManager.getInstance(context).enqueueUniqueWork(
            "sync",
            // 途中の同期が止まっても、次が続きから行う
            ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<SyncWorker>().setInitialDelay(delay).setConstraints(constraints).build(),
        )
    }
}
