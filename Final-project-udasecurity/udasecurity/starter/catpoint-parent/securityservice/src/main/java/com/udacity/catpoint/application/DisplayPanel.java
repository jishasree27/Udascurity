package com.udacity.catpoint.application;

import com.udacity.catpoint.data.AlarmStatus;
import com.udacity.catpoint.service.SecurityService;
import com.udacity.catpoint.service.StyleService;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;

public class DisplayPanel extends JPanel implements StatusListener {

    private JLabel alarmLabel;

    public DisplayPanel(SecurityService securityService) {
        super(new MigLayout());
        securityService.addListener(this);

        JLabel title = new JLabel("Very Secure Home Security");
        title.setFont(StyleService.headerFont());

        JLabel label = new JLabel("System Status:");
        alarmLabel = new JLabel();

        add(title, "span 2, wrap");
        add(label);
        add(alarmLabel, "wrap");
    }

    @Override
    public void notify(AlarmStatus status) {
        alarmLabel.setText(status.getLabel());
        alarmLabel.setBackground(status.getDisplayColor());
        alarmLabel.setOpaque(true);
    }

    @Override
    public void catDetected(boolean catDetected) { }

    @Override
    public void sensorStatusChanged() { }
}
