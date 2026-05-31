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
    private final PowerUtils powerUtils;

    public ActivitySensor(Context context) {
        powerUtils = new PowerUtils(context);
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        if (new File("/etc/nix.model").exists()) {
            instance = new SensorPoller(new MotionSensor(), prefs);
            Log.i(TAG, "Nix device detected, using hardware motion sensor");
        } else {
            instance = new SensorPoller(() -> true, prefs);
            Log.i(TAG, "Non-Nix device, using always-active sensor stub");
        }
    }

    private final SensorServiceCallback sensorServiceCallback = new SensorServiceCallback() {
        @Override
        public void sleep() {
            powerUtils.goToSleep();
        }

        @Override
        public void wakeUp() {
            instance.resetMotionSensor();
            powerUtils.wakeUp();
        }
    };

    public void checkSensors() {
        try {
            Thread.currentThread().setPriority(10);
            instance.checkIfActivityDetected(sensorServiceCallback);
        } catch (SecurityException e2) {
            Log.e(TAG, "SecurityException checking sensors: " + e2.toString());
        }
    }

    public void powerButtonPressed() {
        if (instance.isSleepModeActive()) {
            instance.resetMotionSensor();
            powerUtils.wakeUp();
        } else {
            powerUtils.goToSleep();
        }
    }

    public void resetMotionSensor() {
        instance.resetMotionSensor();
    }
}
