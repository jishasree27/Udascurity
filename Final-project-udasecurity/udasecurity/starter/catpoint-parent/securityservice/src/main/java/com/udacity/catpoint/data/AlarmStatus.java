package com.udacity.catpoint.data;

import java.awt.Color;

public enum AlarmStatus {

    NO_ALARM("Cool and Good", new Color(120, 200, 30)),
    PENDING_ALARM("Warning: Potential Threat", new Color(200, 150, 20)),
    ALARM("ALERT! Immediate Danger!", new Color(250, 80, 50));

    private final String label;
    private final Color displayColor;

    AlarmStatus(String label, Color displayColor) {
        this.label = label;
        this.displayColor = displayColor;
    }

    public String getLabel() {
        return label;
    }

    public Color getDisplayColor() {
        return displayColor;
    }
}
