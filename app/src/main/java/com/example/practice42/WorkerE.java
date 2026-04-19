package com.example.practice42;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import android.util.Log;
import java.util.concurrent.TimeUnit;

public class WorkerE extends Worker {

    public static final String TAG = "WorkerE";

    public WorkerE(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.d(TAG, "WorkerE начал работу");
        try {
            // Имитация длительной работы
            TimeUnit.SECONDS.sleep(2); // Короче
        } catch (InterruptedException e) {
            e.printStackTrace();
            return Result.failure();
        }
        Log.d(TAG, "WorkerE завершил работу");
        return Result.success();
    }
}