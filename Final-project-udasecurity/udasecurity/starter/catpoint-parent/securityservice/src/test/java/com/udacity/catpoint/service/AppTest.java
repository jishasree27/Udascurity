package com.udacity.catpoint.service;

import com.udacity.catpoint.data.AlarmStatus;
import com.udacity.catpoint.data.ArmingStatus;
import com.udacity.catpoint.data.Sensor;
import com.udacity.catpoint.data.SensorType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AppTest {

    private Sensor testSensor;

    @BeforeEach
    void setUp() {
        testSensor = new Sensor("Test Door", SensorType.DOOR);
    }

    @Test
    void sensorShouldStartInactive() {
        assertFalse(testSensor.getActive());
    }

    @Test
    void sensorActivationChangesStatus() {
        testSensor.setActive(true);
        assertTrue(testSensor.getActive());
    }

    @Test
    void armingStatusExample() {
        ArmingStatus status = ArmingStatus.ARMED_HOME;
        assertEquals("Armed - At Home", status.getLabel());
    }

    @Test
    void alarmStatusExample() {
        AlarmStatus status = AlarmStatus.NO_ALARM;
        assertEquals("Cool and Good", status.getLabel());
    }
}
