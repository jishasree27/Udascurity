package com.udacity.catpoint.application;

import com.udacity.catpoint.data.ArmingStatus;
import com.udacity.catpoint.service.SecurityService;
import com.udacity.catpoint.service.StyleService;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public class ControlPanel extends JPanel {

    private SecurityService securityService;
    private Map<ArmingStatus, JButton> armingButtons;

    public ControlPanel(SecurityService securityService) {
        this.securityService = securityService;
        setLayout(new MigLayout());

        JLabel heading = new JLabel("System Control");
        heading.setFont(StyleService.headerFont());
        add(heading, "span 3, wrap");

        // Map each arming status to a button
        armingButtons = Arrays.stream(ArmingStatus.values())
                .collect(Collectors.toMap(status -> status, status -> new JButton(status.getLabel())));

        armingButtons.forEach((mode, button) -> {
            button.addActionListener(e -> {
                securityService.setArmingStatus(mode);
                armingButtons.forEach((k, b) -> b.setBackground(k == mode ? mode.getDisplayColor() : null));
            });
        });

        // Add buttons in enum order
        Arrays.stream(ArmingStatus.values()).forEach(status -> add(armingButtons.get(status)));

        ArmingStatus current = securityService.getArmingStatus();
        armingButtons.get(current).setBackground(current.getDisplayColor());
    }
}
