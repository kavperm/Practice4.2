package com.example.practice42;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import android.util.Log;
import java.util.concurrent.TimeUnit;

public class WorkerD extends Worker {

    public static final String TAG = "WorkerD";

    public WorkerD(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.d(TAG, "WorkerD начал работу");
        try {
            // Имитация длительной работы
            TimeUnit.SECONDS.sleep(5); // Одна задача будет дольше
        } catch (InterruptedException e) {
            e.printStackTrace();
            return Result.failure();
        }
        Log.d(TAG, "WorkerD завершил работу");
        return Result.success();
    }
}