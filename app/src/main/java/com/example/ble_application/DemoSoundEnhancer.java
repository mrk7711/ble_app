
package com.example.ble_application;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.SeekBar;

public class DemoSoundEnhancer extends AppCompat {

    private EqualizerBackgroundView backgroundView;

    private Button b1, b2, b3;
    private Button b4, b5, b6, b7, b8;

    private SeekBar s1, s2, s3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_demo_sound_enhancer);

        // Buttons
        b1 = findViewById(R.id.button1);
        b2 = findViewById(R.id.button2);
        b3 = findViewById(R.id.button3);

        b4 = findViewById(R.id.speech);
        b5 = findViewById(R.id.clarity);
        b6 = findViewById(R.id.sharp);
        b7 = findViewById(R.id.echo);
        b8 = findViewById(R.id.reset2);

        // SeekBars
        s1 = findViewById(R.id.seekBar2);
        s2 = findViewById(R.id.seekBar3);
        s3 = findViewById(R.id.seekBar4);

        // Background graph
        backgroundView = findViewById(R.id.equalizerBackground);

        // Connect graph to actual sliders
        backgroundView.setSeekBars(s1, s2, s3);

        // Initial values
        updateAllValues();

        // Listeners
        setupSeekBar(s1, b1);
        setupSeekBar(s2, b2);
        setupSeekBar(s3, b3);

        // Speech preset
        b4.setOnClickListener(v -> {
            s1.setProgress(0);
            s2.setProgress(3);
            s3.setProgress(0);
        });

        // Clarity preset
        b5.setOnClickListener(v -> {
            s1.setProgress(0);
            s2.setProgress(3);
            s3.setProgress(3);
        });

        // Less sharp preset
        b6.setOnClickListener(v -> {
            s1.setProgress(0);
            s2.setProgress(0);
            s3.setProgress(-2);
        });

        // Less echo preset
        b7.setOnClickListener(v -> {
            s1.setProgress(-2);
            s2.setProgress(0);
            s3.setProgress(0);
        });

        // Reset
        b8.setOnClickListener(v -> {
            s1.setProgress(0);
            s2.setProgress(0);
            s3.setProgress(0);
        });

    }

    private void setupSeekBar(SeekBar seekBar, Button valueButton) {

        seekBar.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        updateValueButton(valueButton, progress);
                        updateAllValues();
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });

        updateValueButton(valueButton, seekBar.getProgress());
    }

    private void updateValueButton(Button button, int value) {

        if (value > 0) {
            button.setText("+" + value);
        } else {
            button.setText(String.valueOf(value));
        }
    }

    private void updateAllValues() {

        if (backgroundView == null ||
                s1 == null || s2 == null || s3 == null) {
            return;
        }

        backgroundView.setValues(
                s1.getProgress(),
                s2.getProgress(),
                s3.getProgress()
        );
    }
}
