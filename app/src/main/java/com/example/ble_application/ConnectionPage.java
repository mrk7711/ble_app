package com.example.ble_application;

import android.Manifest;
import android.bluetooth.le.ScanRecord;
import android.bluetooth.le.ScanSettings;
import android.os.ParcelUuid;
import java.util.List;
import android.os.SystemClock;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanResult;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;

public class ConnectionPage extends AppCompat {
    private static final ParcelUuid SERVICE_UUID =
            ParcelUuid.fromString("18424398-7cbc-11e9-8f9e-2a86e4085a59");
    private static final long SCAN_MS = 10000L;
    private static final String TAG = "EaranicaScan";
    // Main-thread only. Share the start interval across Activity recreations.
    private static long nextStartMs;
    private int results, withUuid;
    private boolean waiting;
    private boolean requested, resumed;
    private final Runnable delayedStart = () -> {
        waiting = false;
        if (resumed) requestScan();
    };
    private final Handler main = new Handler(Looper.getMainLooper());
    private BluetoothAdapter adapter;
    private BluetoothLeScanner scanner;
    private ScanCallback active;
    private BluetoothDevice selected;
    private TextView name, hint1, hint2;
    private Button search, demo;
    private ProgressBar progress;
    private ObjectAnimator rotation;


    private final ActivityResultLauncher<String[]> permissions =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> {
                        if (allowed()) requestScan();
                        else idle("Bluetooth permission required");
                    });

    private final ActivityResultLauncher<Intent> enable =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK) requestScan();
                        else idle("Bluetooth is off");
                    });

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_connection_page);
        name = findViewById(R.id.device_name_text);
        hint1 = findViewById(R.id.device_name_text2);
        hint2 = findViewById(R.id.device_name_text3);
        search = findViewById(R.id.search);
        demo = findViewById(R.id.demo2);
        progress = findViewById(R.id.progressBar);
        rotation = ObjectAnimator.ofFloat(progress, "rotation", 0f, 360f);
        rotation.setDuration(7000);
        rotation.setInterpolator(new LinearInterpolator());
        rotation.setRepeatCount(ObjectAnimator.INFINITE);

        android.bluetooth.BluetoothManager systemManager =
                (android.bluetooth.BluetoothManager) getSystemService(Context.BLUETOOTH_SERVICE);
        adapter = systemManager == null ? null : systemManager.getAdapter();
        idle("");
        requested = state == null;
        search.setOnClickListener(v -> requestScan());
        demo.setOnClickListener(v ->
                startActivity(new Intent(this, DemoSlideActivity.class)));
        name.setOnClickListener(v -> {
            if (selected == null) return;
            if (!allowed()) {
                idle("Bluetooth permission required");
                return;
            }
            BluetoothDevice device = selected;
            idle("");
            startActivity(new Intent(this, Gatt_Activity.class).putExtra("BLE", device));
        });
    }

    @Override protected void onResume() {
        super.onResume();
        resumed = true;
        if (requested) requestScan();
    }

    @Override protected void onPause() {
        resumed = false;
        if (active != null || waiting || selected != null) {
            Log.i(TAG, "Screen paused, clearing scan");
            idle("");
        }
        super.onPause();
    }

    private String[] requiredPermissions() {
        if (Build.VERSION.SDK_INT >= 31) {
            return new String[]{Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_CONNECT};
        }
        return new String[]{Manifest.permission.ACCESS_FINE_LOCATION};
    }

    private boolean allowed() {
        for (String p : requiredPermissions()) {
            if (ContextCompat.checkSelfPermission(this, p)
                    != PackageManager.PERMISSION_GRANTED) return false;
        }
        return true;
    }

    @SuppressLint("MissingPermission")
    private void requestScan() {
        requested = true;
        if (!resumed) return;
        requested = false;
        if (active != null || waiting) return;
        idle("");
        if (adapter == null) {
            idle("Bluetooth unavailable");
            return;
        }
        if (!allowed()) {
            permissions.launch(requiredPermissions());
            return;
        }
        try {
            if (!adapter.isEnabled()) {
                enable.launch(new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE));
                return;
            }
            long delay = nextStartMs - SystemClock.elapsedRealtime();
            if (delay > 0) {
                waiting = true;
                search.setEnabled(false);
                name.setText("Starting search shortly...");
                Log.i(TAG, "Delaying repeated scan by " + delay + " ms");
                main.postDelayed(delayedStart, delay);
                return;
            }
            scanner = adapter.getBluetoothLeScanner();
            if (scanner == null) {
                Log.w(TAG, "Scanner unavailable");
                idle("BLE scanner unavailable");
                return;
            }
            buttons(false);
            progress.setVisibility(View.VISIBLE);
            rotation.start();
            results = withUuid = 0;
            active = new ScanCallback() {
                @Override public void onScanResult(int type, ScanResult result) {
                    main.post(() -> handleResult(this, result));
                }

                @Override public void onBatchScanResults(List<ScanResult> batch) {
                    main.post(() -> {
                        for (ScanResult result : batch) {
                            if (active != this) break;
                            handleResult(this, result);
                        }
                    });
                }

                @Override public void onScanFailed(int code) {
                    main.post(() -> {
                        if (active != this) return;
                        Log.e(TAG, "Scan failed code=" + code);
                        idle("BLE scan failed (" + code + ")");
                    });
                }
            };
            ScanSettings settings = new ScanSettings.Builder()
                    .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                    .setReportDelay(0L)
                    .build();
            Log.i(TAG, "Starting unfiltered scan, 10 seconds");
            nextStartMs = SystemClock.elapsedRealtime() + 6500L;
            scanner.startScan(null, settings, active);
            main.postDelayed(timeout, SCAN_MS);
        } catch (SecurityException | IllegalStateException |
                 android.content.ActivityNotFoundException ex) {
            Log.w(TAG, "Scan unavailable", ex);
            idle("Check Bluetooth and permissions");
        }
    }

    private void handleResult(ScanCallback owner, ScanResult result) {
        if (active != owner || result == null || !resumed) return;
        results++;
        ScanRecord record = result.getScanRecord();
        if (record == null) return;
        List<ParcelUuid> ids = record.getServiceUuids();
        if (ids != null && !ids.isEmpty()) withUuid++;
        boolean listed = ids != null && ids.contains(SERVICE_UUID);
        if (!listed && record.getServiceData(SERVICE_UUID) == null) return;
        BluetoothDevice device = result.getDevice();
        if (device == null) return;
        Log.i(TAG, "Matched " + (listed ? "service UUID" : "service data")
                + " RSSI=" + result.getRssi() + " results=" + results);
        stopScan();
        selected = device;
        name.setText("Earanica Hearing Aid");
        name.setEnabled(true);
    }

    private final Runnable timeout = () -> {
        if (active == null) return;
        Log.w(TAG, "Timeout results=" + results + " withUuid=" + withUuid + " matched=0");
        idle(getString(R.string.notfound));
        hint1.setText(R.string.make1);
        hint2.setText(R.string.make2);
    };

    @SuppressLint("MissingPermission")
    private void stopScan() {
        main.removeCallbacks(delayedStart);
        waiting = false;
        search.setEnabled(true);
        main.removeCallbacks(timeout);
        ScanCallback previous = active;
        active = null;
        rotation.cancel();
        progress.setVisibility(View.INVISIBLE);
        try {
            if (previous != null && scanner != null) scanner.stopScan(previous);
        } catch (SecurityException | IllegalStateException ex) {
            Log.w(TAG, "Cannot stop scanner", ex);
        }
        scanner = null;
    }

    private void idle(String message) {
        stopScan();
        selected = null;
        name.setEnabled(false);
        name.setText(message);
        hint1.setText("");
        hint2.setText("");
        buttons(true);
    }

    private void buttons(boolean visible) {
        search.setVisibility(visible ? View.VISIBLE : View.INVISIBLE);
        demo.setVisibility(visible ? View.VISIBLE : View.INVISIBLE);
    }
}

