package com.udacity.catpoint.service;

import com.udacity.catpoint.application.StatusListener;
import com.udacity.catpoint.data.*;

import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.Set;

public class SecurityService {

    private final SecurityRepository repository;
    private final ImageService imageService;
    private final Set<StatusListener> listeners = new HashSet<>();
    private final Set<StatusListener> statusListeners = new HashSet<>();

    private boolean lastImageHadCat = false;

    public SecurityService(SecurityRepository repository, ImageService imageService) {
        this.repository = repository;
        this.imageService = imageService;
    }

    /* ===================== LISTENERS ===================== */

    public void addListener(StatusListener listener) {
        listeners.add(listener);
    }

    public void removeListener(StatusListener listener) {
        listeners.remove(listener);
    }

    private void notifyAlarmListeners(AlarmStatus status) {
        for (StatusListener l : listeners) {
            l.notify(status);
        }
    }

    private void notifySensorListeners() {
        for (StatusListener l : listeners) {
            l.sensorStatusChanged();
        }
    }

    private void notifyCatListeners(boolean detected) {
        for (StatusListener l : listeners) {
            l.catDetected(detected);
        }
    }
    public void addStatusListener(StatusListener listener) {
        statusListeners.add(listener);
    }

    public void removeStatusListener(StatusListener listener) {
        statusListeners.remove(listener);
    }


    /* ===================== ARMING ===================== */

    public void setArmingStatus(ArmingStatus newStatus) {

        repository.setArmingStatus(newStatus);

        if (newStatus == ArmingStatus.DISARMED) {
            repository.setAlarmStatus(AlarmStatus.NO_ALARM);
            notifyAlarmListeners(AlarmStatus.NO_ALARM);
            return;
        }

        deactivateAllSensors();

        if (newStatus == ArmingStatus.ARMED_HOME && lastImageHadCat) {
            repository.setAlarmStatus(AlarmStatus.ALARM);
            notifyAlarmListeners(AlarmStatus.ALARM);
        }
    }

    private void deactivateAllSensors() {
        for (Sensor s : repository.getSensors()) {
            if (s.getActive()) {
                s.setActive(false);
                repository.updateSensor(s);
            }
        }
    }

    /* ===================== IMAGE ===================== */

    public void processImage(BufferedImage image) {

        boolean catFound = imageService.detectCat(image, 50.0f);
        lastImageHadCat = catFound;

        if (repository.getArmingStatus() != ArmingStatus.DISARMED && catFound) {
            repository.setAlarmStatus(AlarmStatus.ALARM);
            notifyAlarmListeners(AlarmStatus.ALARM);
        } else if (!catFound && allInactive()) {
            repository.setAlarmStatus(AlarmStatus.NO_ALARM);
            notifyAlarmListeners(AlarmStatus.NO_ALARM);
        }

        notifyCatListeners(catFound);
    }

    private boolean allInactive() {
        for (Sensor s : repository.getSensors()) {
            if (s.getActive()) return false;
        }
        return true;
    }

    /* ===================== SENSORS ===================== */

    public void changeSensorActivationStatus(Sensor sensor, boolean active) {

        AlarmStatus currentAlarm = repository.getAlarmStatus();

        if (currentAlarm == AlarmStatus.ALARM) {
            sensor.setActive(active);
            repository.updateSensor(sensor);
            notifySensorListeners();
            return;
        }

        boolean before = sensor.getActive();
        if (before == active) return;

        sensor.setActive(active);
        repository.updateSensor(sensor);

        if (active) {
            handleActivation();
        } else {
            handleDeactivation();
        }

        notifySensorListeners();
    }

    private void handleActivation() {

        if (repository.getArmingStatus() == ArmingStatus.DISARMED) return;

        AlarmStatus state = repository.getAlarmStatus();

        if (state == AlarmStatus.NO_ALARM) {
            repository.setAlarmStatus(AlarmStatus.PENDING_ALARM);
            notifyAlarmListeners(AlarmStatus.PENDING_ALARM);
        } else if (state == AlarmStatus.PENDING_ALARM) {
            repository.setAlarmStatus(AlarmStatus.ALARM);
            notifyAlarmListeners(AlarmStatus.ALARM);
        }
    }

    private void handleDeactivation() {

        if (repository.getAlarmStatus() == AlarmStatus.PENDING_ALARM && allInactive()) {
            repository.setAlarmStatus(AlarmStatus.NO_ALARM);
            notifyAlarmListeners(AlarmStatus.NO_ALARM);
        }
    }

    /* ===================== PASSTHROUGH ===================== */

    public Set<Sensor> getSensors() {
        return repository.getSensors();
    }

    public AlarmStatus getAlarmStatus() {
        return repository.getAlarmStatus();
    }

    public ArmingStatus getArmingStatus() {
        return repository.getArmingStatus();
    }

    public void addSensor(Sensor sensor) {
        repository.addSensor(sensor);
    }

    public void removeSensor(Sensor sensor) {
        repository.removeSensor(sensor);
        notifySensorListeners();
    }
}
