package com.example.ble_application;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

public class FirstActivity extends AppCompat {

    private static final long SPLASH_DELAY = 3000L;

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private final Runnable navigate = () -> {
        startActivity(new Intent(this, SecondActivity.class));
        finish();
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.firstactivity);

        handler.postDelayed(navigate, SPLASH_DELAY);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(navigate);
        super.onDestroy();
    }
}