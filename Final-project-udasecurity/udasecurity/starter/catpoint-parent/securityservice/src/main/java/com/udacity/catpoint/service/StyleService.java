package com.udacity.catpoint.service;

import java.awt.Font;


public final class StyleService {

    public static final Font HEADER_FONT = new Font("SansSerif", Font.BOLD, 18);

    private StyleService() { /* utility class */ }

    public static Font headerFont() {
        return HEADER_FONT;
    }
}
