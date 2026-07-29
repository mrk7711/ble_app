package com.example.ble_application;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;
import android.media.MediaPlayer;
import android.os.Bundle;

public class FirstActivity extends AppCompat {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.firstactivity);
        new Handler().postDelayed(new Runnable(){
            @Override
            public void run() {
                FirstActivity.this.startActivity(new Intent(FirstActivity.this,SecondActivity.class));
                FirstActivity.this.finish();
            }
        },3000);
    }
}