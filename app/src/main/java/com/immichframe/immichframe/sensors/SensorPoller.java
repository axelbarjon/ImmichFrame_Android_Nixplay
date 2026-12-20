package com.immichframe.immichframe.sensors;

import android.content.SharedPreferences;
import android.util.Log;

public class SensorPoller {
    private static final String TAG = "SensorPoller";
    private static final String KEY_WAKE_LOCK_MINUTES = "wake_lock_minutes";

    private final HardwareSensor hardwareSensor;
    private final SharedPreferences sharedPreferences;
    private long durationBeforeSleep;
    private long idleDuration;
    private boolean sleepModeActive;

    public SensorPoller(HardwareSensor hardwareSensor, SharedPreferences sharedPreferences) {
        this.hardwareSensor = hardwareSensor;
        this.sharedPreferences = sharedPreferences;

        updateSettings();
        sharedPreferences.registerOnSharedPreferenceChangeListener((prefs, key) -> {
            if (KEY_WAKE_LOCK_MINUTES.equals(key)) {
                updateSettings();
            }
        });
    }

    public void checkIfActivityDetected(SensorServiceCallback callback) {
        if (durationBeforeSleep < 1) {
            return;
        }
        if (!hardwareSensor.isActivityDetected()) {
            if (idleDuration % 30000 == 0) {
                Log.d(TAG, "No activity detected for " + (idleDuration / 1000 / 60)
                        + " minutes, already in sleep mode: " + sleepModeActive);
            }
            idleDuration += 1000;
            if (idleDuration > durationBeforeSleep && !sleepModeActive) {
                Log.d(TAG, "-------Going to sleep--------");
                callback.sleep();
                sleepModeActive = true;
            }
            return;
        }
        idleDuration = 0L;
        sleepModeActive = false;
        callback.wakeUp();
    }

    public synchronized void updateSettings() {
        try {
            String wakeLockValue = sharedPreferences.getString(KEY_WAKE_LOCK_MINUTES, "15");
            durationBeforeSleep = (wakeLockValue == null || "always on".equals(wakeLockValue))
                    ? 0L
                    : Integer.parseInt(wakeLockValue) * 60_000L;
        } catch (NumberFormatException e) {
            Log.e(TAG, "Error updating settings", e);
        }
    }

    public void resetMotionSensor() {
        idleDuration = 0L;
        sleepModeActive = false;
    }
}
