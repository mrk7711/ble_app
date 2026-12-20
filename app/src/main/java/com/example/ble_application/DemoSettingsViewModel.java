
package com.example.ble_application;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class DemoSettingsViewModel extends ViewModel {

    private final MutableLiveData<Integer> volume =
            new MutableLiveData<>(3);

    private final MutableLiveData<Integer> noise =
            new MutableLiveData<>(3);

    private final MutableLiveData<Integer> mode =
            new MutableLiveData<>(0);

    public LiveData<Integer> getVolume() {
        return volume;
    }

    public LiveData<Integer> getNoise() {
        return noise;
    }

    public LiveData<Integer> getMode() {
        return mode;
    }

    public void setVolume(int value) {
        volume.setValue(value);
    }

    public void setNoise(int value) {
        noise.setValue(value);
    }

    public void setMode(int value) {
        mode.setValue(value);
    }
}
