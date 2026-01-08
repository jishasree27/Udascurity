package com.udacity.catpoint.data;

import java.util.Set;

/**
 * Interface defining methods for the security repository.
 */
public interface SecurityRepository {
    void addSensor(Sensor sensor);
    void removeSensor(Sensor sensor);
    void updateSensor(Sensor sensor);
    void setAlarmStatus(AlarmStatus status);
    void setArmingStatus(ArmingStatus status);
    Set<Sensor> getSensors();
    AlarmStatus getAlarmStatus();
    ArmingStatus getArmingStatus();
}
