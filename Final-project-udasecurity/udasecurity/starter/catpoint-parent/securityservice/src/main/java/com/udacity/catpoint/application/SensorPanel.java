package com.udacity.catpoint.application;

import com.udacity.catpoint.data.Sensor;
import com.udacity.catpoint.data.SensorType;
import com.udacity.catpoint.data.AlarmStatus;
import com.udacity.catpoint.service.SecurityService;
import com.udacity.catpoint.service.StyleService;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.util.Objects;

public final class SensorPanel extends JPanel implements StatusListener {

    private SecurityService securityService;
    private JPanel listPanel;
    private JTextField sensorNameField = new JTextField();
    private JComboBox<SensorType> sensorTypeDropdown = new JComboBox<>(SensorType.values());
    private JButton addBtn = new JButton("Add New Sensor");

    public SensorPanel(SecurityService securityService) {
        super(new MigLayout());
        this.securityService = Objects.requireNonNull(securityService);
        securityService.addStatusListener(this);

        JLabel title = new JLabel("Sensor Management");
        title.setFont(StyleService.headerFont());
        add(addSensorPanel(), "wrap");

        listPanel = new JPanel(new MigLayout());
        updateSensorList();
        add(title, "wrap");
        add(listPanel, "span");
    }

    private JPanel addSensorPanel() {
        JPanel panel = new JPanel(new MigLayout());
        panel.add(new JLabel("Name:"));
        panel.add(sensorNameField, "width 50:100:200");
        panel.add(new JLabel("Sensor Type:"));
        panel.add(sensorTypeDropdown, "wrap");
        panel.add(addBtn, "span 3");

        addBtn.addActionListener(e -> {
            Sensor s = new Sensor(sensorNameField.getText(),
                    SensorType.valueOf(sensorTypeDropdown.getSelectedItem().toString()));
            if (securityService.getSensors().size() < 4) {
                securityService.addSensor(s);
                updateSensorList();
            } else {
                JOptionPane.showMessageDialog(null, "To add more than 4 sensors, subscribe to Premium!");
            }
        });

        return panel;
    }

    private void updateSensorList() {
        listPanel.removeAll(); // Clear previous UI components

        // Sort sensors and display
        securityService.getSensors().stream().sorted().forEach(sensor -> {
            JLabel lbl = new JLabel(String.format("%s (%s): %s",
                    sensor.getName(),
                    sensor.getType(),
                    sensor.getActive() ? "Active" : "Inactive"));

            JButton toggleBtn = new JButton(sensor.getActive() ? "Deactivate" : "Activate");
            JButton removeBtn = new JButton("Remove");

            // Capture the current sensor for the lambda
            Sensor currentSensor = sensor;

            toggleBtn.addActionListener(e -> {
                securityService.changeSensorActivationStatus(currentSensor, !currentSensor.getActive());
                updateSensorList(); // Refresh list after toggling
            });

            removeBtn.addActionListener(e -> {
                securityService.removeSensor(currentSensor);
                updateSensorList(); // Refresh list after removal
            });

            // Add components to the panel with MigLayout constraints
            listPanel.add(lbl, "width 300:300:300");
            listPanel.add(toggleBtn, "width 100:100:100");
            listPanel.add(removeBtn, "wrap");
        });

        // Repaint and revalidate to update UI
        listPanel.revalidate();
        listPanel.repaint();
    }


    @Override
    public void notify(AlarmStatus status) { }

    @Override
    public void catDetected(boolean detected) { }

    @Override
    public void sensorStatusChanged() {
        updateSensorList();
    }
}
