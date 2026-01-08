package com.udacity.catpoint.data;

import java.awt.*;

/**
 * Possible arming modes for the system, with display text and color.
 */
public enum ArmingStatus {
    DISARMED("Disarmed", new Color(120, 200, 30)),
    ARMED_HOME("Armed (Home)", new Color(190, 180, 50)),
    ARMED_AWAY("Armed (Away)", new Color(170, 30, 150));

    private final String label;
    private final Color displayColor;

    ArmingStatus(String label, Color displayColor) {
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
