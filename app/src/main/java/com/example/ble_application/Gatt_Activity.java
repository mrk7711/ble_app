package com.example.ble_application;

import android.Manifest;
import android.annotation.SuppressLint;
import android.bluetooth.*;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import java.util.UUID;
import static com.example.ble_application.BluetoothManager.ConnectionState.*;

public class Gatt_Activity extends AppCompat {
    public static final String ACTION_DATA_AVAILABLE = "com.example.bluetooth.le.ACTION_DATA_AVAILABLE";
    public static final String EXTRA_DATA = "com.example.bluetooth.le.EXTRA_DATA";
    public static final String ACTION_GATT_CONNECTED = "com.example.bluetooth.le.ACTION_GATT_CONNECTED";
    public static final String ACTION_GATT_DISCONNECTED = "com.example.bluetooth.le.ACTION_GATT_DISCONNECTED";
    public static final String ACTION_GATT_SERVICES_DISCOVERED = "com.example.bluetooth.le.ACTION_GATT_SERVICES_DISCOVERED";
    public static final String EXTRAS_DEVICE_NAME = "DEVICE_NAME";
    public static final String EXTRAS_DEVICE_ADDRESS = "DEVICE_ADDRESS";
    private static final UUID SERVICE = UUID.fromString("18424398-7cbc-11e9-8f9e-2a86e4085a59");
    private static final UUID READ = UUID.fromString("5b87b4ef-3bfa-76a8-e642-92933c31434c");
    private static final UUID WRITE = UUID.fromString("5a87b4ef-3bfa-76a8-e642-92933c31434f");
    private static final BluetoothManager manager = BluetoothManager.getInstance();
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static Session session;
    private static Runnable observer;
    static Runnable controlsObserver;
    private final Runnable render = this::refresh;
    private BluetoothDevice device;
    private TextView status, title;
    private Button pair, next, connect, disconnect, show, notif;
    private ProgressBar progress;
    private CharSequence initialTitle, initialPair;
    private boolean opening;

    private static boolean allowed(Context c) {
        return Build.VERSION.SDK_INT < 31 || ContextCompat.checkSelfPermission(c,
                Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED;
    }

    private final ActivityResultLauncher<String> permission = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted && allowed(this)) startPair();
                else status.setText("Bluetooth permission required");
            });

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_gatt);
        device = getIntent().getParcelableExtra("BLE");
        if (device == null) { finish(); return; }
        ((TextView)findViewById(R.id.status2)).setText(R.string.devname);
        ((TextView)findViewById(R.id.status4)).setText(device.getAddress());
        ((TextView)findViewById(R.id.status3)).setText("Earanica Hearing Aid");
        status = findViewById(R.id.status5);
        title = findViewById(R.id.label1);
        pair = findViewById(R.id.pair);
        next = findViewById(R.id.cont);
        progress = findViewById(R.id.progressBar);
        connect = findViewById(R.id.connect);
        disconnect = findViewById(R.id.disconnect);
        show = findViewById(R.id.show);
        notif = findViewById(R.id.Notif);
        initialTitle = title.getText();
        initialPair = pair.getText();
        pair.setOnClickListener(v -> startPair());
        connect.setOnClickListener(v -> startPair());
        disconnect.setOnClickListener(v -> {
            if (session != null) session.end("Disconnected", false);
        });
        show.setOnClickListener(v -> {
            if (ready() && session.notifySupported) notif.setVisibility(View.VISIBLE);
        });
        next.setOnClickListener(v -> openControls());
        notif.setOnClickListener(v -> openControls());
    }

    @Override protected void onStart() {
        super.onStart();
        if (device == null) return;
        observer = render;
        opening = false;
        if (session != null && session.gatt != null &&
                (!manager.isCurrentGatt(session.gatt) || !allowed(this))) {
            session.end("Disconnected", false);
        }
        refresh();
    }

    @Override protected void onStop() {
        if (observer == render) observer = null;
        if (isFinishing() && !opening && ownsSession()) session.end("Disconnected", false);
        super.onStop();
    }

    private boolean ownsSession() {
        return session != null && session.device.equals(device);
    }

    private boolean ready() {
        return ownsSession() && session.gatt != null && manager.isCurrentGatt(session.gatt)
                && manager.isReady() && allowed(this);
    }

    private void openControls() {
        if (opening) return;
        if (!ready()) { refresh(); return; }
        opening = true;
        startActivity(new Intent(this, SlideActivity.class));
    }

    private void startPair() {
        if (device == null || isFinishing()) return;
        if (!allowed(this)) {
            permission.launch(Manifest.permission.BLUETOOTH_CONNECT);
            return;
        }
        if (session != null && session.gatt != null) {
            if (ownsSession() && manager.isCurrentGatt(session.gatt)) return;
            session.end("Disconnected", false);
        }
        session = new Session(getApplicationContext(), device);
        session.start();
    }

    private void refresh() {
        boolean ready = ready();
        boolean busy = ownsSession() && manager.isConnecting();
        progress.setVisibility(busy ? View.VISIBLE : View.INVISIBLE);
        pair.setEnabled(!busy && !ready);
        connect.setEnabled(!busy && !ready);
        disconnect.setEnabled(busy || ready);
        show.setEnabled(ready);
        pair.setVisibility(ready ? View.INVISIBLE : View.VISIBLE);
        pair.setText(busy ? getText(R.string.pairing2) : initialPair);
        title.setText(ready ? getText(R.string.pairing3) : initialTitle);
        next.setVisibility(ready ? View.VISIBLE : View.INVISIBLE);
        next.setEnabled(ready);
        if (!ready) notif.setVisibility(View.INVISIBLE);
        status.setText(ownsSession() ? session.message : "Disconnected");
    }

    // Only the visible screen observes the session. All state changes run on main.
    private static final class Session extends BluetoothGattCallback {
        final Context app;
        final BluetoothDevice device;
        BluetoothGatt gatt;
        boolean notifySupported;
        String message = "Connecting";
        final Runnable timeout = () -> end("Connection timeout", false);

        Session(Context app, BluetoothDevice device) {
            this.app = app;
            this.device = device;
        }

        void update(String text) {
            message = text;
            Log.d("HearingAidBLE", text);
            if (observer != null) observer.run();
            if (controlsObserver != null) controlsObserver.run();
        }

        boolean current(BluetoothGatt source) {
            return session == this && source != null && source == gatt
                    && manager.isCurrentGatt(source);
        }

        @SuppressLint("MissingPermission")
        void start() {
            manager.setConnectionState(CONNECTING);
            update("Connecting");
            try {
                android.bluetooth.BluetoothManager system =
                        (android.bluetooth.BluetoothManager) app.getSystemService(Context.BLUETOOTH_SERVICE);
                BluetoothAdapter adapter = system == null ? null : system.getAdapter();
                if (adapter == null || !adapter.isEnabled()) {
                    end("Bluetooth is off", false);
                    return;
                }
                gatt = Build.VERSION.SDK_INT >= 23
                        ? device.connectGatt(app, false, this, BluetoothDevice.TRANSPORT_LE)
                        : device.connectGatt(app, false, this);
                if (gatt == null) { end("Connection failed", false); return; }
                manager.setBluetoothGatt(gatt);
                main.postDelayed(timeout, 15000L);
            } catch (SecurityException | IllegalStateException ex) {
                end("Check Bluetooth and permissions", false);
            }
        }

        void end(String reason, boolean alreadyDisconnected) {
            if (session != this) return;
            main.removeCallbacks(timeout);
            BluetoothGatt old = gatt;
            gatt = null;
            if (old != null && manager.isCurrentGatt(old)) {
                if (alreadyDisconnected) manager.releaseGatt(app, old);
                else manager.disconnect(app);
            } else if (manager.getBluetoothGatt() == null) {
                manager.setConnectionState(DISCONNECTED);
            }
            update(reason);
        }

        @Override public void onConnectionStateChange(BluetoothGatt source, int status, int state) {
            main.post(() -> handleState(source, status, state));
        }

        @SuppressLint("MissingPermission")
        void handleState(BluetoothGatt source, int status, int state) {
            if (!current(source)) return;
            boolean lost = state == BluetoothProfile.STATE_DISCONNECTED;
            if (lost || status != BluetoothGatt.GATT_SUCCESS) {
                end("Disconnected (GATT " + status + ")", lost);
                return;
            }
            if (state != BluetoothProfile.STATE_CONNECTED || manager.getConnectionState() != CONNECTING) return;
            manager.setConnectionState(CONNECTED);
            try {
                if (!allowed(app) || !source.discoverServices()) {
                    end("Cannot start service discovery", false);
                    return;
                }
                manager.setConnectionState(DISCOVERING);
                update("Discovering services");
            } catch (SecurityException | IllegalStateException ex) {
                end("Service discovery failed", false);
            }
        }

        @Override public void onServicesDiscovered(BluetoothGatt source, int status) {
            main.post(() -> {
                if (!current(source) || manager.getConnectionState() != DISCOVERING) return;
                if (status != BluetoothGatt.GATT_SUCCESS || !allowed(app)) {
                    end("Discovery failed (GATT " + status + ")", false);
                    return;
                }
                BluetoothGattService service = source.getService(SERVICE);
                if (service == null) { end("Missing hearing aid service", false); return; }
                BluetoothGattCharacteristic rx = service.getCharacteristic(READ);
                BluetoothGattCharacteristic tx = service.getCharacteristic(WRITE);
                if (rx == null || tx == null) { end("Missing characteristic", false); return; }
                int readFlags = BluetoothGattCharacteristic.PROPERTY_READ |
                        BluetoothGattCharacteristic.PROPERTY_NOTIFY |
                        BluetoothGattCharacteristic.PROPERTY_INDICATE;
                int writeFlags = BluetoothGattCharacteristic.PROPERTY_WRITE |
                        BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE;
                if ((rx.getProperties() & readFlags) == 0 || (tx.getProperties() & writeFlags) == 0) {
                    end("Unsupported characteristic properties", false);
                    return;
                }
                notifySupported = (rx.getProperties() & BluetoothGattCharacteristic.PROPERTY_NOTIFY) != 0;
                main.removeCallbacks(timeout);
                manager.setConnectionState(READY);
                update("Connected");
            });
        }

        @Override public void onCharacteristicRead(BluetoothGatt source,
                                                   BluetoothGattCharacteristic characteristic, int status) {
            if (status == BluetoothGatt.GATT_SUCCESS) publish(source, characteristic.getValue());
        }

        @Override public void onCharacteristicChanged(BluetoothGatt source,
                                                      BluetoothGattCharacteristic characteristic) {
            publish(source, characteristic.getValue());
        }

        void publish(BluetoothGatt source, byte[] value) {
            if (value == null || value.length == 0) return;
            byte[] data = value.clone();
            main.post(() -> {
                if (!current(source)) return;
                StringBuilder hex = new StringBuilder();
                for (byte b : data) hex.append(String.format("%02X ", b));
                app.sendBroadcast(new Intent(ACTION_DATA_AVAILABLE).setPackage(app.getPackageName())
                        .putExtra(EXTRA_DATA, new String(data) + "\n" + hex));
            });
        }
    }
}
