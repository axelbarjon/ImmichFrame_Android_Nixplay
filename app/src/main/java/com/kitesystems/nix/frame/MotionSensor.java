package com.kitesystems.nix.frame;

import com.immichframe.immichframe.sensors.HardwareSensor;
import android.util.Log;



public class MotionSensor implements HardwareSensor {
    private static boolean LIBRARY_LOADED;
    private static final String LIBRARY_NAME = "gpio_jni";

    private static final String TAG = "MotionSensor";

    public native int readMotionSensor();

    public native boolean readMotionSensorPower();

    public native void setMotionSensorPower(boolean b);

    public native int setWakeOnMotion(boolean b);

    public synchronized boolean isActivityDetected() {
        if(LIBRARY_LOADED) {
            if(!readMotionSensorPower()) {
                setMotionSensorPower(true);
            }
            return readMotionSensor() > 0;
        }
        return false;
    }

    static {
        LIBRARY_LOADED = false;
        try {
            System.loadLibrary(LIBRARY_NAME);
            LIBRARY_LOADED = true;
            Log.i(TAG, "native library " + LIBRARY_NAME + " loaded successfully");
        } catch (UnsatisfiedLinkError e) {
            Log.w(TAG, "native library " + LIBRARY_NAME + " could not be loaded: " + e.getMessage());
        }
    }
}



