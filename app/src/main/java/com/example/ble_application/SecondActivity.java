package com.example.ble_application;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

public class SecondActivity extends AppCompat {

    private Button b5;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_second);

        Button b1 = findViewById(R.id.Continue);
        Button b2 = findViewById(R.id.Continue2);
        b5 = findViewById(R.id.togglelanguage);

        LanguageManager lang = new LanguageManager(this);

        String currentLang = lang.getLang();

        b5.setText("fa".equals(currentLang) ? "en" : "fa");

        b1.setOnClickListener(view ->
                startActivity(new Intent(
                        SecondActivity.this,
                        ThirdActivity.class
                ))
        );

        b2.setOnClickListener(view ->
                startActivity(new Intent(
                        SecondActivity.this,
                        DemoSlideActivity.class
                ))
        );

        b5.setOnClickListener(view -> {
            lang.updateResource(b5.getText().toString());
            recreate();
        });
    }
}