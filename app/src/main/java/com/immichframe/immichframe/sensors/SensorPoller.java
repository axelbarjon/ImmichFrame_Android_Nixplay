package com.immichframe.immichframe.sensors;

import android.content.SharedPreferences;
import android.util.Log;
import androidx.preference.PreferenceManager;

public class SensorPoller {
    public static boolean sleepModeActive = false;
    long durationBeforeSleep;
    protected boolean disabled = false;
    public long idleDuration = 0;

    private static final String TAG = "SensorPoller";
    private static final String KEY_WAKE_LOCK_MINUTES = "wake_lock_minutes";

    private final HardwareSensor hardwareSensor;
    private final SharedPreferences sharedPreferences;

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

    public boolean isSleepModeActive() {
        return sleepModeActive;
    }

    public void checkIfActivityDetected(SensorServiceCallback callback) {
        if (this.disabled || this.durationBeforeSleep < 1) {
            return;
        }
        if (!hardwareSensor.isActivityDetected()) {
            if (this.idleDuration % 30000 == 0) {
                Log.d(TAG, "No activity detected for " + (this.idleDuration / 1000 / 60) + " minutes, already in sleep mode: " + sleepModeActive);
            }
            this.idleDuration += 1000;

            boolean noMotionForFullDuration = this.idleDuration > this.durationBeforeSleep;
            if (noMotionForFullDuration) {
                if (!sleepModeActive) {
                    Log.d(TAG, "-------Going to sleep--------");
                }
                callback.sleep();
                sleepModeActive = true;
                return;
            }
            return;
        }
        this.idleDuration = 0L;
        callback.wakeUp();
    }

    public synchronized void updateSettings() {
        try {
            String wakeLockValue = sharedPreferences.getString(KEY_WAKE_LOCK_MINUTES, "15");
            if (wakeLockValue == null || wakeLockValue.equals("always on")) {
                this.durationBeforeSleep = 0;
            } else {
                int wakeLockMinutes = Integer.parseInt(wakeLockValue);
                this.durationBeforeSleep = wakeLockMinutes * 60 * 1000L;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error updating settings", e);
        }
    }

    public void resetMotionSensor() {
        this.idleDuration = 0L;
        sleepModeActive = false;
    }
}
