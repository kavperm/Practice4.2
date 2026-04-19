package com.example.practice42;


import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;

import org.json.JSONException;
import org.json.JSONObject;

import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ImageView imageViewDog;
    private RequestQueue requestQueue;
    private static final String API_URL = "https://random.dog/woof.json";

    // Handler для обработки сообщений из фонового потока и обновления UI
    private final Handler handler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message msg) {
            String imageUrl = msg.getData().getString("imageUrl");
            if (imageUrl != null && !imageUrl.isEmpty()) {
                // Glide для загрузки и отображения изображения
                Glide.with(MainActivity.this)
                        .load(imageUrl)
                        .into(imageViewDog);
            } else {
                Toast.makeText(MainActivity.this, "Не удалось загрузить изображение", Toast.LENGTH_SHORT).show();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Инициализация RequestQueue для Volley
        requestQueue = Volley.newRequestQueue(this);

        Button buttonSequentialTasks = findViewById(R.id.button_sequential_tasks);
        Button buttonParallelTasks = findViewById(R.id.button_parallel_tasks);
        Button buttonLoadImage = findViewById(R.id.button_load_image);
        imageViewDog = findViewById(R.id.imageView_dog);

        buttonSequentialTasks.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startSequentialTasks();
            }
        });

        buttonParallelTasks.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startParallelTasks();
            }
        });

        buttonLoadImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadImage();
            }
        });
    }

    private void startSequentialTasks() {
        OneTimeWorkRequest workA = new OneTimeWorkRequest.Builder(WorkerA.class).build();
        OneTimeWorkRequest workB = new OneTimeWorkRequest.Builder(WorkerB.class).build();
        OneTimeWorkRequest workC = new OneTimeWorkRequest.Builder(WorkerC.class).build();

        WorkManager.getInstance(getApplicationContext())
                .beginWith(workA)
                .then(workB)
                .then(workC)
                .enqueue();
    }

    private void startParallelTasks() {
        OneTimeWorkRequest workD = new OneTimeWorkRequest.Builder(WorkerD.class).build();
        OneTimeWorkRequest workE = new OneTimeWorkRequest.Builder(WorkerE.class).build();

        List<OneTimeWorkRequest> parallelWorks = Arrays.asList(workD, workE);
        WorkManager.getInstance(getApplicationContext()).enqueue(parallelWorks);
    }

    private void loadImage() {
        // Запуск сетевого запроса в отдельном потоке
        new Thread(new Runnable() {
            @Override
            public void run() {
                JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, API_URL, null,
                        response -> {
                            try {
                                String imageUrl = response.getString("url");
                                // Проверка, является ли ссылка на изображением
                                if (imageUrl.endsWith(".jpg") || imageUrl.endsWith(".jpeg") || imageUrl.endsWith(".png") || imageUrl.endsWith(".gif")) {
                                    Message message = new Message();
                                    Bundle bundle = new Bundle();
                                    bundle.putString("imageUrl", imageUrl);
                                    message.setData(bundle);
                                    handler.sendMessage(message);
                                } else {

                                    Toast.makeText(MainActivity.this, "Получена не ссылка на изображение. Попробуйте еще раз.", Toast.LENGTH_LONG).show();
                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                                handler.post(() -> Toast.makeText(MainActivity.this, "Ошибка парсинга JSON", Toast.LENGTH_SHORT).show());
                            }
                        },
                        error -> {
                            error.printStackTrace();
                            handler.post(() -> Toast.makeText(MainActivity.this, "Ошибка сети: " + error.getMessage(), Toast.LENGTH_SHORT).show());
                        });

                // Добавляем запрос в очередь Volley
                requestQueue.add(jsonObjectRequest);
            }
        }).start();
    }
}