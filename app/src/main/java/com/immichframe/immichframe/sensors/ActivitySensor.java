package com.immichframe.immichframe.sensors;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.preference.PreferenceManager;

import com.kitesystems.nix.frame.MotionSensor;

import java.io.File;

public class ActivitySensor {
    private static final String TAG = "ActivitySensor";
    private final SensorPoller instance;
    private final SensorServiceCallback callback;

    public ActivitySensor(Context context, SensorServiceCallback callback) {
        this.callback = callback;
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        if (new File("/etc/nix.model").exists()) {
            instance = new SensorPoller(new MotionSensor(), prefs);
            Log.i(TAG, "Nix device detected, using hardware motion sensor");
        } else {
            instance = new SensorPoller(() -> true, prefs);
            Log.i(TAG, "Non-Nix device, using always-active sensor stub");
        }
    }

    public void checkSensors() {
        try {
            Thread.currentThread().setPriority(10);
            instance.checkIfActivityDetected(callback);
        } catch (SecurityException e2) {
            Log.e(TAG, "SecurityException checking sensors: " + e2.toString());
        }
    }

    public void powerButtonPressed() {
        if (instance.isSleepModeActive()) {
            instance.resetMotionSensor();
            callback.wakeUp();
        } else {
            callback.sleep();
        }
    }

    public void resetMotionSensor() {
        instance.resetMotionSensor();
    }
}
