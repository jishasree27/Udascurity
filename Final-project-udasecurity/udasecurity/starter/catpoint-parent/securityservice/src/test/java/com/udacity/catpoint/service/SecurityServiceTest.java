package com.udacity.catpoint.service;

import com.udacity.catpoint.application.StatusListener;
import com.udacity.catpoint.data.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SecurityServiceTest {

    private SecurityService service;

    @Mock
    private SecurityRepository repository;

    @Mock
    private ImageService imageService;

    @Mock
    private StatusListener listener;

    private Sensor doorSensor;

    @BeforeEach
    void setup() {
        service = new SecurityService(repository, imageService);
        doorSensor = new Sensor("Door", SensorType.DOOR);
    }

    private Sensor createSensor(String name, boolean active) {
        Sensor s = new Sensor(name, SensorType.WINDOW);
        s.setActive(active);
        return s;
    }

    /* ========== SENSOR RULES ========== */

    @ParameterizedTest
    @EnumSource(value = ArmingStatus.class, names = {"ARMED_HOME", "ARMED_AWAY"})
    void activatingSensorWhileArmed_setsPending(ArmingStatus status) {
        when(repository.getArmingStatus()).thenReturn(status);
        when(repository.getAlarmStatus()).thenReturn(AlarmStatus.NO_ALARM);

        service.changeSensorActivationStatus(doorSensor, true);

        verify(repository).setAlarmStatus(AlarmStatus.PENDING_ALARM);
    }

    @Test
    void activatingSensorWhenPending_triggersAlarm() {
        when(repository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        when(repository.getAlarmStatus()).thenReturn(AlarmStatus.PENDING_ALARM);

        service.changeSensorActivationStatus(doorSensor, true);

        verify(repository).setAlarmStatus(AlarmStatus.ALARM);
    }

    @Test
    void deactivatingLastSensorWhilePending_resetsAlarm() {
        doorSensor.setActive(true);
        when(repository.getAlarmStatus()).thenReturn(AlarmStatus.PENDING_ALARM);
        when(repository.getSensors()).thenReturn(new HashSet<>(Set.of(doorSensor)));

        service.changeSensorActivationStatus(doorSensor, false);

        verify(repository).setAlarmStatus(AlarmStatus.NO_ALARM);
    }

    @Test
    void alarmStateIgnoresSensorChanges() {
        when(repository.getAlarmStatus()).thenReturn(AlarmStatus.ALARM);

        service.changeSensorActivationStatus(doorSensor, true);

        verify(repository, never()).setAlarmStatus(any());
    }

    /* ========== IMAGE RULES ========== */

    @Test
    void catInImageWhileHomeArmed_setsAlarm() {
        when(imageService.detectCat(any(), anyFloat())).thenReturn(true);
        when(repository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);

        service.processImage(new BufferedImage(10,10,BufferedImage.TYPE_INT_RGB));

        verify(repository).setAlarmStatus(AlarmStatus.ALARM);
    }

    @Test
    void noCatAndAllInactive_setsNoAlarm() {
        when(imageService.detectCat(any(), anyFloat())).thenReturn(false);
        when(repository.getSensors()).thenReturn(new HashSet<>(Set.of(createSensor("W", false))));

        service.processImage(new BufferedImage(10,10,BufferedImage.TYPE_INT_RGB));

        verify(repository).setAlarmStatus(AlarmStatus.NO_ALARM);
    }

    /* ========== ARMING RULES ========== */

    @Test
    void disarmingSystem_resetsAlarm() {
        service.setArmingStatus(ArmingStatus.DISARMED);
        verify(repository).setAlarmStatus(AlarmStatus.NO_ALARM);
    }

    @Test
    void armingSystem_resetsSensors() {
        Sensor s1 = createSensor("A", true);
        Sensor s2 = createSensor("B", true);

        when(repository.getSensors()).thenReturn(new HashSet<>(Set.of(s1, s2)));

        service.setArmingStatus(ArmingStatus.ARMED_AWAY);

        assertFalse(s1.getActive());
        assertFalse(s2.getActive());
    }

    @Test
    void catDetectedBeforeArmingHome_triggersAlarm() {
        when(imageService.detectCat(any(), anyFloat())).thenReturn(true);
        when(repository.getArmingStatus()).thenReturn(ArmingStatus.DISARMED);
        when(repository.getSensors()).thenReturn(new HashSet<>());

        service.processImage(new BufferedImage(10,10,BufferedImage.TYPE_INT_RGB));
        service.setArmingStatus(ArmingStatus.ARMED_HOME);

        verify(repository).setAlarmStatus(AlarmStatus.ALARM);
    }

    /* ========== LISTENERS ========== */

    @Test
    void listenersReceiveAlarmUpdates() {
        service.addListener(listener);

        service.setArmingStatus(ArmingStatus.DISARMED);

        verify(listener).notify(AlarmStatus.NO_ALARM);
    }

    @Test
    void listenersReceiveCatUpdates() {
        when(imageService.detectCat(any(), anyFloat())).thenReturn(true);

        service.addListener(listener);
        service.processImage(new BufferedImage(10,10,BufferedImage.TYPE_INT_RGB));

        verify(listener).catDetected(true);
    }

    @Test
    void listenersReceiveSensorUpdates() {
        when(repository.getAlarmStatus()).thenReturn(AlarmStatus.NO_ALARM);

        service.addListener(listener);
        service.changeSensorActivationStatus(doorSensor, true);

        verify(listener).sensorStatusChanged();
    }
}
