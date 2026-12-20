package com.example.ble_application;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

public class Myapppage extends AppCompat {

    private final BluetoothManager manager =
            BluetoothManager.getInstance();

    private BluetoothDevice device;

    private boolean leaving = false;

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

    private final Runnable checkConnection = () -> {

        if (!leaving && !manager.isReady()) {

            Toast.makeText(
                    this,
                    local(
                            "ارتباط سمعک قطع شد",
                            "Hearing aid disconnected"
                    ),
                    Toast.LENGTH_SHORT
            ).show();

            returnToPair();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_myapppage);

        BluetoothGatt gatt = manager.getBluetoothGatt();

        if (gatt != null) {
            device = gatt.getDevice();
        }

        optionsContainer =
                findViewById(R.id.options_container);

        scrollView =
                findViewById(R.id.options_scroll);

        // Menu Options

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

            View option = findViewById(id);

            option.setOnClickListener(
                    this::showComingSoon
            );
        }

        // Home Button

        findViewById(R.id.homeButton)
                .setOnClickListener(v ->
                        navigate(SlideActivity.class)
                );

        // More Button

        findViewById(R.id.moreButton)
                .setOnClickListener(v ->
                        navigate(Morepage.class)
                );
    }

    private void showComingSoon(View selectedView) {

        handler.removeCallbacks(hideMessage);

        removeMessage();

        int index = optionsContainer
                .indexOfChild(selectedView);

        if (index < 0) {
            return;
        }

        comingSoonText = new TextView(this);

        comingSoonText.setText(
                local("به‌زودی", "Coming Soon")
        );

        comingSoonText.setTextSize(14);

        comingSoonText.setTextColor(
                ContextCompat.getColor(
                        this,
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

        comingSoonText.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(200)
                .start();

        // Make sure the message is visible

        TextView currentMessage = comingSoonText;

        scrollView.post(() -> {

            if (currentMessage != comingSoonText) {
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

            optionsContainer.removeView(
                    comingSoonText
            );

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
    protected void onResume() {

        super.onResume();

        Gatt_Activity.controlsObserver =
                checkConnection;

        checkConnection.run();
    }

    @Override
    protected void onPause() {

        handler.removeCallbacks(hideMessage);

        removeMessage();

        if (Gatt_Activity.controlsObserver
                == checkConnection) {

            Gatt_Activity.controlsObserver = null;
        }

        super.onPause();
    }

    private void navigate(Class<?> target) {

        if (leaving) {
            return;
        }

        if (!manager.isReady()) {

            returnToPair();

            return;
        }

        leaving = true;

        Intent intent = new Intent(
                this,
                target
        );

        intent.addFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP |
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
        );

        startActivity(intent);

        finish();
    }

    private void returnToPair() {

        if (leaving || isFinishing()) {
            return;
        }

        leaving = true;

        Intent intent;

        if (device != null) {

            intent = new Intent(
                    this,
                    Gatt_Activity.class
            );

            intent.putExtra("BLE", device);

        } else {

            intent = new Intent(
                    this,
                    ConnectionPage.class
            );
        }

        intent.addFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP |
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
        );

        startActivity(intent);

        finish();
    }

    @Override
    protected void onDestroy() {

        handler.removeCallbacksAndMessages(null);

        removeMessage();

        super.onDestroy();
    }
}