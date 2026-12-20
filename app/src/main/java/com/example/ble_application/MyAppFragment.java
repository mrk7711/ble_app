package com.example.ble_application;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

public class MyAppFragment extends Fragment {

    private LinearLayout optionsContainer;

    private ScrollView scrollView;

    private TextView comingSoonText;

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private final Runnable hideMessage = () -> {

        if (comingSoonText != null) {

            comingSoonText.animate()
                    .alpha(0f)
                    .setDuration(250)
                    .withEndAction(this::removeMessage)
                    .start();
        }
    };

    public MyAppFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_my_app,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        optionsContainer =
                view.findViewById(R.id.options_container);

        scrollView =
                view.findViewById(R.id.options_scroll);

        setupClickListeners(view);
    }

    private void setupClickListeners(View view) {

        int[] optionIds = {

                R.id.find_hearing_aid,
                R.id.tap_control,
                R.id.learn_about,
                R.id.guiding_tips,
                R.id.rate_my_sound,
                R.id.request_assistance,
                R.id.new_settings,
                R.id.update_label
        };

        for (int id : optionIds) {

            View option = view.findViewById(id);

            option.setOnClickListener(
                    this::showComingSoon
            );
        }
    }

    private void showComingSoon(View selectedView) {

        if (optionsContainer == null || !isAdded()) {
            return;
        }

        handler.removeCallbacks(hideMessage);

        removeMessage();

        int index = optionsContainer
                .indexOfChild(selectedView);

        if (index < 0) {
            return;
        }

        comingSoonText = new TextView(requireContext());

        comingSoonText.setText(
                local("به‌زودی", "Coming Soon")
        );

        comingSoonText.setTextSize(14);

        comingSoonText.setTextColor(
                ContextCompat.getColor(
                        requireContext(),
                        R.color.arnica4
                )
        );

        comingSoonText.setGravity(
                Gravity.START | Gravity.CENTER_VERTICAL
        );

        comingSoonText.setPaddingRelative(
                dp(46),
                0,
                dp(10),
                dp(12)
        );

        comingSoonText.setAccessibilityLiveRegion(
                View.ACCESSIBILITY_LIVE_REGION_POLITE
        );

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        comingSoonText.setLayoutParams(params);

        comingSoonText.setAlpha(0f);

        comingSoonText.setTranslationY(-dp(5));

        optionsContainer.addView(
                comingSoonText,
                index + 1
        );

        // Show animation

        comingSoonText.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(200)
                .start();

        // Scroll to message if necessary

        TextView currentMessage = comingSoonText;

        scrollView.post(() -> {

            if (scrollView == null ||
                    currentMessage != comingSoonText) {

                return;
            }

            int messageBottom =
                    currentMessage.getBottom();

            int visibleBottom =
                    scrollView.getScrollY()
                            + scrollView.getHeight();

            if (messageBottom > visibleBottom) {

                scrollView.smoothScrollBy(
                        0,
                        messageBottom - visibleBottom + dp(12)
                );
            }
        });

        // Hide after 2 seconds

        handler.postDelayed(
                hideMessage,
                2000
        );
    }

    private void removeMessage() {

        if (comingSoonText != null) {

            comingSoonText.animate()
                    .withEndAction(null)
                    .cancel();

            if (optionsContainer != null) {

                optionsContainer.removeView(
                        comingSoonText
                );
            }

            comingSoonText = null;
        }
    }

    private int dp(int value) {

        return Math.round(
                value * getResources()
                        .getDisplayMetrics().density
        );
    }

    private String local(String fa, String en) {

        return "fa".equals(
                getResources().getConfiguration()
                        .locale.getLanguage()
        ) ? fa : en;
    }

    @Override
    public void onPause() {

        handler.removeCallbacks(hideMessage);

        removeMessage();

        super.onPause();
    }

    @Override
    public void onDestroyView() {

        handler.removeCallbacksAndMessages(null);

        removeMessage();

        optionsContainer = null;

        scrollView = null;

        comingSoonText = null;

        super.onDestroyView();
    }
}