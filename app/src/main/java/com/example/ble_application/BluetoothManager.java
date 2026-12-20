package com.example.ble_application;

import android.Manifest;
import android.bluetooth.BluetoothGatt;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import androidx.core.content.ContextCompat;

public class BluetoothManager {

    private static final String TAG = "BLE_Manager";

    private static final BluetoothManager instance =
            new BluetoothManager();

    private BluetoothGatt bluetoothGatt;

    public enum ConnectionState {
        DISCONNECTED,
        CONNECTING,
        CONNECTED,
        DISCOVERING,
        READY
    }

    private ConnectionState connectionState =
            ConnectionState.DISCONNECTED;

    private BluetoothManager() {
    }

    public static BluetoothManager getInstance() {
        return instance;
    }

    public synchronized BluetoothGatt getBluetoothGatt() {
        return bluetoothGatt;
    }

    public synchronized void setBluetoothGatt(BluetoothGatt gatt) {
        bluetoothGatt = gatt;
    }

    public synchronized void setConnectionState(
            ConnectionState state) {

        connectionState = state;

        Log.d(TAG, "Connection state: " + state);
    }

    public synchronized ConnectionState getConnectionState() {
        return connectionState;
    }

    public synchronized boolean isReady() {

        return bluetoothGatt != null
                && connectionState == ConnectionState.READY;
    }

    public synchronized boolean isConnecting() {

        return connectionState == ConnectionState.CONNECTING
                || connectionState == ConnectionState.CONNECTED
                || connectionState == ConnectionState.DISCOVERING;
    }

    public synchronized boolean isCurrentGatt(BluetoothGatt gatt) {

        return gatt != null && bluetoothGatt == gatt;
    }

    public void disconnect(Context context) {

        BluetoothGatt oldGatt;

        synchronized (this) {

            oldGatt = bluetoothGatt;

            bluetoothGatt = null;

            connectionState = ConnectionState.DISCONNECTED;
        }

        if (oldGatt == null) {
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT)
                != PackageManager.PERMISSION_GRANTED) {

            Log.w(TAG, "Bluetooth permission not granted");
            return;
        }

        try {

            oldGatt.disconnect();

        } catch (SecurityException | IllegalStateException e) {

            Log.e(TAG, "Disconnect failed", e);
        }

        try {

            oldGatt.close();

        } catch (SecurityException | IllegalStateException e) {

            Log.e(TAG, "Close failed", e);
        }

        Log.d(TAG, "GATT connection released");
    }

    public void releaseGatt(Context context, BluetoothGatt gatt) {

        synchronized (this) {

            if (gatt == null || bluetoothGatt != gatt) {
                return;
            }

            bluetoothGatt = null;

            connectionState = ConnectionState.DISCONNECTED;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT)
                != PackageManager.PERMISSION_GRANTED) {

            Log.w(TAG, "Bluetooth permission not granted");
            return;
        }

        try {

            gatt.close();

        } catch (SecurityException | IllegalStateException e) {

            Log.e(TAG, "GATT release failed", e);
        }
    }
}