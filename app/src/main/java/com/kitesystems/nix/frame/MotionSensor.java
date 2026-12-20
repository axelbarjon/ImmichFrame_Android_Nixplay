package com.kitesystems.nix.frame;

import com.immichframe.immichframe.sensors.HardwareSensor;

import android.util.Log;

public class MotionSensor implements HardwareSensor {
    private static final String TAG = "MotionSensor";
    private static final String LIBRARY_NAME = "gpio_jni";
    private static boolean libraryLoaded;

    public native int readMotionSensor();

    public native boolean readMotionSensorPower();

    public native void setMotionSensorPower(boolean powered);

    // Unused, but must stay declared: the native library registers all four methods
    // via RegisterNatives at load time, and a missing declaration aborts the process.
    public native int setWakeOnMotion(boolean enabled);

    @Override
    public synchronized boolean isActivityDetected() {
        if (!libraryLoaded) {
            return false;
        }
        if (!readMotionSensorPower()) {
            setMotionSensorPower(true);
        }
        return readMotionSensor() > 0;
    }

    static {
        libraryLoaded = false;
        try {
            System.loadLibrary(LIBRARY_NAME);
            libraryLoaded = true;
            Log.i(TAG, "native library " + LIBRARY_NAME + " loaded successfully");
        } catch (UnsatisfiedLinkError e) {
            Log.w(TAG, "native library " + LIBRARY_NAME + " could not be loaded: " + e.getMessage());
        }
    }
}
