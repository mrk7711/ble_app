
package com.example.ble_application;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

public class StatusFragment extends Fragment {

    private ProgressBar volumeProgress;
    private ProgressBar noiseProgress;
    private TextView modeValue;
    private TextView volumeValue;
    private TextView noiseValue;

    private DemoSettingsViewModel settingsViewModel;

    public StatusFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_status,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);

        settingsViewModel = new ViewModelProvider(
                requireActivity(),
                new ViewModelProvider.NewInstanceFactory()
        ).get(DemoSettingsViewModel.class);

        setupObservers();
    }

    private void initializeViews(View view) {

        volumeProgress = view.findViewById(R.id.volumeProgress);
        noiseProgress = view.findViewById(R.id.noiseProgress);
        modeValue = view.findViewById(R.id.modeValue);
        volumeValue = view.findViewById(R.id.volumeValue);
        noiseValue = view.findViewById(R.id.noiseValue);

        volumeProgress.setMax(10);
        noiseProgress.setMax(10);
    }

    private void setupObservers() {

        settingsViewModel.getVolume().observe(
                getViewLifecycleOwner(),
                value -> {

                    if (value == null) return;

                    volumeProgress.setProgress(value);
                    volumeValue.setText(value + " / 10");
                }
        );
        settingsViewModel.getMode().observe(
                getViewLifecycleOwner(),
                mode -> {

                    if (mode == null) return;

                    String[] modes = {
                            "Calm Situation",
                            "Speech in Noise",
                            "Music",
                            "Comfort in Noise"
                    };

                    if (mode >= 0 && mode < modes.length) {
                        modeValue.setText(modes[mode]);
                    }
                }
        );
        settingsViewModel.getNoise().observe(
                getViewLifecycleOwner(),
                value -> {

                    if (value == null) return;

                    noiseProgress.setProgress(value);
                    noiseValue.setText(value + " / 10");
                }
        );
    }
}
