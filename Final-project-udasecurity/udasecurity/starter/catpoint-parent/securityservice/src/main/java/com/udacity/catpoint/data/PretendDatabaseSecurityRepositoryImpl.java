package com.udacity.catpoint.data;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;

import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Set;
import java.util.prefs.Preferences;

/**
 * Fake repository for storing system state in user preferences.
 * Uses JSON serialization for sensors.
 */
public class PretendDatabaseSecurityRepositoryImpl implements SecurityRepository {

    private Set<Sensor> sensors;
    private AlarmStatus currentAlarm;
    private ArmingStatus currentArming;

    private static final String PREF_SENSORS = "SENSORS";
    private static final String PREF_ALARM = "ALARM_STATUS";
    private static final String PREF_ARMING = "ARMING_STATUS";

    private static final Preferences PREFS = Preferences.userNodeForPackage(PretendDatabaseSecurityRepositoryImpl.class);
    private static final Gson gson = new Gson();

    public PretendDatabaseSecurityRepositoryImpl() {
        // Load stored alarm and arming states, fallback to defaults
        currentAlarm = AlarmStatus.valueOf(PREFS.get(PREF_ALARM, AlarmStatus.NO_ALARM.name()));
        currentArming = ArmingStatus.valueOf(PREFS.get(PREF_ARMING, ArmingStatus.DISARMED.name()));

        // Load sensors from preferences
        String sensorData = PREFS.get(PREF_SENSORS, null);
        if (sensorData == null) {
            sensors = new HashSet<>(); // Use HashSet to avoid Comparable issues
        } else {
            Type setType = new TypeToken<Set<Sensor>>() {}.getType();
            sensors = gson.fromJson(sensorData, setType);
        }
    }

    @Override
    public void addSensor(Sensor sensor) {
        sensors.add(sensor);
        saveSensors();
    }

    @Override
    public void removeSensor(Sensor sensor) {
        sensors.remove(sensor);
        saveSensors();
    }

    @Override
    public void updateSensor(Sensor sensor) {
        sensors.remove(sensor); // remove old entry
        sensors.add(sensor);    // add updated entry
        saveSensors();
    }

    @Override
    public void setAlarmStatus(AlarmStatus status) {
        this.currentAlarm = status;
        PREFS.put(PREF_ALARM, status.name());
    }

    @Override
    public void setArmingStatus(ArmingStatus status) {
        this.currentArming = status;
        PREFS.put(PREF_ARMING, status.name());
    }

    @Override
    public Set<Sensor> getSensors() {
        return new HashSet<>(sensors); // Return a copy for safety
    }

    @Override
    public AlarmStatus getAlarmStatus() {
        return currentAlarm;
    }

    @Override
    public ArmingStatus getArmingStatus() {
        return currentArming;
    }

    // Helper method to save sensors to preferences
    private void saveSensors() {
        PREFS.put(PREF_SENSORS, gson.toJson(sensors));
    }
}
