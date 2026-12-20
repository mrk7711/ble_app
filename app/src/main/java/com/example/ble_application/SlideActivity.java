package com.example.ble_application;

import android.Manifest;
import android.annotation.SuppressLint;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.viewpager2.widget.ViewPager2;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SlideActivity extends AppCompat {
    private static final UUID SERVICE = UUID.fromString("18424398-7cbc-11e9-8f9e-2a86e4085a59");
    private static final UUID WRITE = UUID.fromString("5a87b4ef-3bfa-76a8-e642-92933c31434f");
    private final BluetoothManager manager = BluetoothManager.getInstance();
    private BluetoothGatt gatt;
    private BluetoothGattCharacteristic tx;
    private boolean leaving;
    private AlertDialog exitDialog;
    private ViewPager2 pager;
    private final Runnable checkLink = () -> {
        if (!leaving && !valid()) leave(true);
    };

    private boolean valid() {
        return gatt != null && manager.isCurrentGatt(gatt) && manager.isReady()
                && (Build.VERSION.SDK_INT < 31 || ContextCompat.checkSelfPermission(this,
                Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED);
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_slide);
        gatt = manager.getBluetoothGatt();
        if (!valid()) { leave(true); return; }
        BluetoothGattService service = gatt.getService(SERVICE);
        tx = service == null ? null : service.getCharacteristic(WRITE);
        if (tx == null) { leave(true); return; }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { showExitDialog2(); }
        });
        pager = findViewById(R.id.viewPager);
        List<SliderItem> slides = new ArrayList<>();
        slides.add(new SliderItem(R.drawable.p5, "P1"));
        slides.add(new SliderItem(R.drawable.p6, "P2"));
        slides.add(new SliderItem(R.drawable.p7, "P3"));
        slides.add(new SliderItem(R.drawable.p8, "P4"));
        pager.setAdapter(new SliderAdapter(slides));
        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override public void onPageSelected(int position) {
                if (position >= 0 && position < 4) setregister(16 + position);
            }
        });

        Class<?>[] noise = {NoiseReduction.class, NoiseReduction_Mode2.class,
                NoiseReduction_Mode3.class, NoiseReduction_Mode4.class};
        Class<?>[] sound = {SoundEnhancer.class, SoundEnhancer_Mode2.class,
                SoundEnhancer_Mode3.class, SoundEnhancer_Mode4.class};
        findViewById(R.id.button1).setOnClickListener(v -> open(noise[pager.getCurrentItem()]));
        findViewById(R.id.button2).setOnClickListener(v -> open(sound[pager.getCurrentItem()]));
        findViewById(R.id.myappButton).setOnClickListener(v -> open(Myapppage.class));
        findViewById(R.id.moreButton).setOnClickListener(v -> open(Morepage.class));
        findViewById(R.id.save).setOnClickListener(v -> setregister(272));

        ImageButton mute = findViewById(R.id.mutepic1);
        ImageButton expand = findViewById(R.id.mutepic2);
        ImageButton second = findViewById(R.id.mutepic3);
        ImageButton collapse = findViewById(R.id.mutepic4);
        SeekBar volume = findViewById(R.id.slider1);
        SeekBar other = findViewById(R.id.slider2);
        TextView value = findViewById(R.id.show);
        mute.setOnClickListener(v -> {
            volume.setProgress(0);
            pager.setAlpha(1f);
            value.setVisibility(View.INVISIBLE);
            setregister(0);
        });
        expand.setOnClickListener(v -> {
            other.setVisibility(View.VISIBLE);
            second.setVisibility(View.VISIBLE);
            collapse.setVisibility(View.VISIBLE);
            expand.setVisibility(View.INVISIBLE);
            second.setImageResource(R.drawable.baseline_volume_up_24);
            other.setProgress(volume.getProgress());
        });
        collapse.setOnClickListener(v -> {
            other.setVisibility(View.INVISIBLE);
            collapse.setVisibility(View.INVISIBLE);
            expand.setVisibility(View.VISIBLE);
            second.setVisibility(View.INVISIBLE);
        });
        volume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int n, boolean fromUser) {
                mute.setImageResource(n == 0 ? R.drawable.baseline_volume_off_24
                        : R.drawable.baseline_volume_up_24);
                if (fromUser) {
                    pager.setAlpha(0.1f);
                    value.setVisibility(View.VISIBLE);
                    value.setText(String.valueOf(n));
                }
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {
                pager.setAlpha(1f);
                value.setVisibility(View.GONE);
                int n = bar.getProgress();
                if (n >= 0 && n <= 10) setregister(n);
            }
        });
    }

    @Override protected void onStart() {
        super.onStart();
        if (leaving) return;
        Gatt_Activity.controlsObserver = checkLink;
        checkLink.run();
    }

    @Override protected void onStop() {
        if (Gatt_Activity.controlsObserver == checkLink) Gatt_Activity.controlsObserver = null;
        super.onStop();
    }

    private void open(Class<?> page) {
        if (leaving) return;
        if (!valid()) { leave(true); return; }
        startActivity(new Intent(this, page));
    }

    @SuppressLint("MissingPermission")
    private void setregister(int command) {
        if (leaving || isFinishing() || isDestroyed()) return;
        if (!valid() || tx == null) { leave(true); return; }
        byte[] bytes = {(byte)(command >> 8), (byte)command};
        try {
            if (!tx.setValue(bytes) || !gatt.writeCharacteristic(tx)) {
                Log.w("HearingAidBLE", "Write request rejected: " + command);
                Toast.makeText(this, "Command not sent", Toast.LENGTH_SHORT).show();
            }
        } catch (SecurityException | IllegalStateException ex) {
            leave(true);
        }
    }

    private void leave(boolean lost) {
        if (leaving) return;
        leaving = true;
        if (exitDialog != null) exitDialog.dismiss();
        if (gatt != null && manager.isCurrentGatt(gatt)) manager.disconnect(this);
        if (lost) Toast.makeText(this, "Hearing aid disconnected. Tap Pair to reconnect.",
                Toast.LENGTH_LONG).show();
        finish();
    }

    private void showExitDialog2() {
        if (leaving || (exitDialog != null && exitDialog.isShowing())) return;
        exitDialog = new AlertDialog.Builder(this)
                .setTitle(R.string.ExitBLE)
                .setMessage(R.string.sure)
                .setPositiveButton(R.string.yes, (dialog, which) -> leave(false))
                .setNegativeButton(R.string.no, (dialog, which) -> dialog.dismiss())
                .show();
    }
}
