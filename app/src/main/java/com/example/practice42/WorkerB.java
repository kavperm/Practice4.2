package com.example.practice42;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import android.util.Log;
import java.util.concurrent.TimeUnit;

public class WorkerB extends Worker {

    public static final String TAG = "WorkerB";

    public WorkerB(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.d(TAG, "WorkerB начал работу");
        try {
            // Имитация длительной работы
            TimeUnit.SECONDS.sleep(3);
        } catch (InterruptedException e) {
            e.printStackTrace();
            return Result.failure();
        }
        Log.d(TAG, "WorkerB завершил работу");
        return Result.success();
    }
}