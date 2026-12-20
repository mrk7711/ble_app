
package com.example.ble_application;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private ViewPager2 viewPager;
    private SliderAdapter sliderAdapter;

    private Button noiseReductionButton;
    private Button soundEnhancerButton;

    private ImageButton muteButton1;
    private ImageButton muteButton2;
    private ImageButton volumeButton2;
    private ImageButton hideButton2;

    private SeekBar slider1;
    private SeekBar slider2;

    private TextView showValue;

    private CardView noiseCard;

    private DemoSettingsViewModel settingsViewModel;

    private boolean updatingVolume = false;
    private boolean updatingNoise = false;

    public HomeFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_home,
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

        setupViewPager();
        setupSeekBars();
        setupButtons();
        observeSettings();
    }

    // ==========================================
    // Initialize Views
    // ==========================================

    private void initializeViews(View view) {

        viewPager = view.findViewById(R.id.viewPager);

        noiseReductionButton = view.findViewById(R.id.button1);
        soundEnhancerButton = view.findViewById(R.id.button2);

        muteButton1 = view.findViewById(R.id.mutepic1);
        muteButton2 = view.findViewById(R.id.mutepic2);
        volumeButton2 = view.findViewById(R.id.mutepic3);
        hideButton2 = view.findViewById(R.id.mutepic4);

        slider1 = view.findViewById(R.id.slider1);
        slider2 = view.findViewById(R.id.slider2);

        showValue = view.findViewById(R.id.show);

        noiseCard = view.findViewById(R.id.noiseCard);

        // Initial Noise Card state
        noiseCard.setVisibility(View.INVISIBLE);

        // Initial icons
        muteButton1.setVisibility(View.VISIBLE);
        muteButton2.setVisibility(View.VISIBLE);

        volumeButton2.setVisibility(View.VISIBLE);
        hideButton2.setVisibility(View.VISIBLE);

        muteButton2.setImageResource(R.drawable.twobar);
    }

    // ==========================================
    // ViewPager
    // ==========================================

    private void setupViewPager() {

        List<SliderItem> sliderItems = new ArrayList<>();

        sliderItems.add(
                new SliderItem(R.drawable.p5, "Calm Situation")
        );

        sliderItems.add(
                new SliderItem(R.drawable.p6, "Speech in Noise")
        );

        sliderItems.add(
                new SliderItem(R.drawable.p7, "Music")
        );

        sliderItems.add(
                new SliderItem(R.drawable.p8, "Comfort in Noise")
        );

        sliderAdapter = new SliderAdapter(sliderItems);

        viewPager.setAdapter(sliderAdapter);

        viewPager.setOrientation(
                ViewPager2.ORIENTATION_HORIZONTAL
        );

        viewPager.registerOnPageChangeCallback(
                new ViewPager2.OnPageChangeCallback() {

                    @Override
                    public void onPageSelected(int position) {

                        super.onPageSelected(position);

                        settingsViewModel.setMode(position);
                    }
                }
        );
    }

    // ==========================================
    // SeekBars
    // ==========================================

    private void setupSeekBars() {

        slider1.setMax(10);
        slider2.setMax(10);

        // Volume Slider

        slider1.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        if (fromUser && !updatingVolume) {
                            settingsViewModel.setVolume(progress);
                        }

                        showSliderValue(progress);

                        updateVolumeIcon(
                                progress,
                                muteButton1
                        );
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {

                        viewPager.setAlpha(0.1f);
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {

                        viewPager.setAlpha(1.0f);

                        showValue.setVisibility(View.GONE);
                    }
                }
        );

        // Noise Slider

        slider2.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        if (fromUser && !updatingNoise) {
                            settingsViewModel.setNoise(progress);
                        }

                        showSliderValue(progress);

                        updateVolumeIcon(
                                progress,
                                volumeButton2
                        );
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {

                        viewPager.setAlpha(0.1f);
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {

                        viewPager.setAlpha(1.0f);

                        showValue.setVisibility(View.GONE);
                    }
                }
        );
    }

    // ==========================================
    // Observe ViewModel
    // ==========================================

    private void observeSettings() {

        // Observe Volume

        settingsViewModel.getVolume().observe(
                getViewLifecycleOwner(),
                value -> {

                    if (value == null) return;

                    updatingVolume = true;

                    slider1.setProgress(value);

                    updatingVolume = false;

                    updateVolumeIcon(
                            value,
                            muteButton1
                    );
                }
        );

        // Observe Mode

        settingsViewModel.getMode().observe(
                getViewLifecycleOwner(),
                mode -> {

                    if (mode == null) return;

                    if (mode >= 0 &&
                            mode < sliderAdapter.getItemCount()) {

                        if (viewPager.getCurrentItem() != mode) {

                            viewPager.setCurrentItem(
                                    mode,
                                    false
                            );
                        }
                    }
                }
        );

        // Observe Noise

        settingsViewModel.getNoise().observe(
                getViewLifecycleOwner(),
                value -> {

                    if (value == null) return;

                    updatingNoise = true;

                    slider2.setProgress(value);

                    updatingNoise = false;

                    updateVolumeIcon(
                            value,
                            volumeButton2
                    );
                }
        );
    }

    // ==========================================
    // Buttons
    // ==========================================

    private void setupButtons() {

        // Noise Reduction Page

        noiseReductionButton.setOnClickListener(v -> {

            startActivity(
                    new Intent(
                            requireActivity(),
                            DemoNoiseReduction.class
                    )
            );
        });

        // Sound Enhancer Page

        soundEnhancerButton.setOnClickListener(v -> {

            startActivity(
                    new Intent(
                            requireActivity(),
                            DemoSoundEnhancer.class
                    )
            );
        });

        // Volume Mute / Unmute

        muteButton1.setOnClickListener(v -> {

            int newValue =
                    slider1.getProgress() == 0 ? 3 : 0;

            slider1.setProgress(newValue);

            settingsViewModel.setVolume(newValue);
        });

        // Open Noise Card

        muteButton2.setOnClickListener(v -> {

            noiseCard.setVisibility(View.VISIBLE);

            // Change mutepic2 icon
            muteButton2.setImageResource(
                    R.drawable.baseline_horizontal_rule_24
            );

            // Restore previous Noise value
            Integer noiseValue =
                    settingsViewModel.getNoise().getValue();

            if (noiseValue != null) {

                slider2.setProgress(noiseValue);

            } else {

                slider2.setProgress(3);

                settingsViewModel.setNoise(3);
            }

            updateVolumeIcon(
                    slider2.getProgress(),
                    volumeButton2
            );
        });

        // Hide Noise Card

        hideButton2.setOnClickListener(v -> {

            noiseCard.setVisibility(View.INVISIBLE);

            // Restore original mutepic2 icon
            muteButton2.setImageResource(
                    R.drawable.twobar
            );
        });

        // Noise Mute / Unmute

        volumeButton2.setOnClickListener(v -> {

            int newValue =
                    slider2.getProgress() == 0 ? 3 : 0;

            slider2.setProgress(newValue);

            settingsViewModel.setNoise(newValue);
        });
    }

    // ==========================================
    // Slider Value
    // ==========================================

    private void showSliderValue(int value) {

        showValue.setText(String.valueOf(value));

        showValue.setVisibility(View.VISIBLE);
    }

    // ==========================================
    // Update Volume Icons
    // ==========================================

    private void updateVolumeIcon(
            int value,
            ImageButton button) {

        if (button == null) return;

        int icon = value == 0
                ? R.drawable.baseline_volume_off_24
                : R.drawable.baseline_volume_up_24;

        button.setImageResource(icon);
    }

    // ==========================================
    // Destroy View
    // ==========================================

    @Override
    public void onDestroyView() {

        super.onDestroyView();

        viewPager = null;

        slider1 = null;
        slider2 = null;

        showValue = null;

        noiseCard = null;
    }
}
