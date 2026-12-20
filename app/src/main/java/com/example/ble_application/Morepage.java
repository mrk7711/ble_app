package com.example.ble_application;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.FragmentManager;

public class Morepage extends AppCompat {

    private final BluetoothManager manager =
            BluetoothManager.getInstance();

    private BluetoothDevice device;

    private AlertDialog confirmation;

    private boolean leaving = false;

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

    private String local(String fa, String en) {

        return "fa".equals(
                getResources().getConfiguration()
                        .locale.getLanguage()
        ) ? fa : en;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_morepage);

        BluetoothGatt gatt = manager.getBluetoothGatt();

        if (gatt != null) {
            device = gatt.getDevice();
        }

        // Disconnect Hearing Aid

        TextView disconnect =
                findViewById(R.id.disconnect_hearing_aid);

        disconnect.setText(
                local(
                        "قطع اتصال سمعک",
                        "Disconnect Hearing Aid"
                )
        );

        disconnect.setOnClickListener(v -> confirm(false));

        // Exit Application

        findViewById(R.id.exit_application)
                .setOnClickListener(v -> confirm(true));

        // About Fragment

        FragmentManager fm = getSupportFragmentManager();

        fm.addOnBackStackChangedListener(
                this::updateContent
        );

        updateContent();

        findViewById(R.id.about_label)
                .setOnClickListener(v -> {

                    if (fm.isStateSaved() ||
                            fm.getBackStackEntryCount() > 0) {
                        return;
                    }

                    fm.beginTransaction()
                            .replace(
                                    R.id.fragment_container,
                                    new AboutFragment()
                            )
                            .addToBackStack("about")
                            .commit();
                });

        // Header

        findViewById(R.id.label)
                .setOnClickListener(v -> {

                    if (fm.getBackStackEntryCount() > 0) {
                        fm.popBackStack();
                    }
                });

        // Back Button

        getOnBackPressedDispatcher().addCallback(
                this,
                new OnBackPressedCallback(true) {

                    @Override
                    public void handleOnBackPressed() {

                        if (fm.getBackStackEntryCount() > 0) {

                            fm.popBackStack();

                        } else {

                            finish();
                        }
                    }
                }
        );

        // Home Button

        findViewById(R.id.homeButton)
                .setOnClickListener(v ->
                        navigate(SlideActivity.class)
                );

        // My App Button

        findViewById(R.id.myappButton)
                .setOnClickListener(v ->
                        navigate(Myapppage.class)
                );
    }

    private void updateContent() {

        boolean about = getSupportFragmentManager()
                .getBackStackEntryCount() > 0;

        findViewById(R.id.settings_scroll)
                .setVisibility(
                        about ? View.GONE : View.VISIBLE
                );

        findViewById(R.id.fragment_container)
                .setVisibility(
                        about ? View.VISIBLE : View.GONE
                );

        TextView header = findViewById(R.id.label);

        header.setText(
                about
                        ? local(
                        "بازگشت به تنظیمات",
                        "Back to Settings"
                )
                        : getString(R.string.More)
        );

        header.setClickable(about);

        header.setFocusable(about);
    }

    @Override
    protected void onResume() {

        super.onResume();

        Gatt_Activity.controlsObserver = checkConnection;

        checkConnection.run();
    }

    @Override
    protected void onPause() {

        if (Gatt_Activity.controlsObserver == checkConnection) {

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

        Intent intent = new Intent(this, target);

        intent.addFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP |
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
        );

        startActivity(intent);

        finish();
    }

    private void confirm(boolean exitApp) {

        if (leaving ||
                (confirmation != null &&
                        confirmation.isShowing())) {
            return;
        }

        confirmation = new AlertDialog.Builder(this)

                .setTitle(
                        exitApp
                                ? getString(R.string.Exitapp)
                                : local(
                                "قطع اتصال سمعک",
                                "Disconnect Hearing Aid"
                        )
                )

                .setMessage(
                        exitApp
                                ? getString(R.string.sure)
                                : local(
                                "اتصال سمعک قطع شود؟",
                                "Disconnect from the hearing aid?"
                        )
                )

                .setNegativeButton(
                        R.string.no,
                        null
                )

                .setPositiveButton(
                        R.string.yes,
                        (dialog, which) -> {

                            if (leaving) {
                                return;
                            }

                            manager.disconnect(this);

                            if (exitApp) {

                                leaving = true;

                                finishAffinity();

                            } else {

                                returnToPair();
                            }
                        }
                )

                .show();
    }

    private void returnToPair() {

        if (leaving || isFinishing()) {
            return;
        }

        leaving = true;

        if (confirmation != null) {
            confirmation.dismiss();
        }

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

        if (confirmation != null) {
            confirmation.dismiss();
        }

        super.onDestroy();
    }
}