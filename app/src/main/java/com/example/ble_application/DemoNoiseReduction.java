
package com.example.ble_application;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import android.os.Bundle;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

public class DemoNoiseReduction extends AppCompatActivity {

    private VerticalSeekBar s1;
    private Button b1;
    private TextView t1;

    private DemoSettingsViewModel settingsViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_demo_noise_reduction);

        s1 = findViewById(R.id.seekBar);
        b1 = findViewById(R.id.reset);
        t1 = findViewById(R.id.textView1);

        settingsViewModel = new ViewModelProvider(
                this
        ).get(DemoSettingsViewModel.class);

        settingsViewModel.getNoise().observe(this, value -> {
            if (value != null) {
                if (s1.getProgress() != value) {
                    s1.setProgress(value);
                }
                updateNoiseText(value);
            }
        });

        s1.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        updateNoiseText(progress);

                        if (fromUser) {
                            settingsViewModel.setNoise(progress);
                        }
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });

        b1.setOnClickListener(v -> {
            s1.setProgress(1);
            settingsViewModel.setNoise(1);
        });
    }

    private void updateNoiseText(int value) {

        switch (value) {
            case 0:
                t1.setText(R.string.OFF);
                break;

            case 1:
                t1.setText(R.string.Mild);
                break;

            case 2:
                t1.setText(R.string.Moderate);
                break;

            case 3:
                t1.setText(R.string.Considerable);
                break;

            case 4:
                t1.setText(R.string.Strong);
                break;
        }
    }
}
