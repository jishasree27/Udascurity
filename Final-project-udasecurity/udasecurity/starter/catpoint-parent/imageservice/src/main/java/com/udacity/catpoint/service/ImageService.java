// src/main/java/com/udacity/catpoint/service/ImageService.java
package com.udacity.catpoint.service;

import java.awt.image.BufferedImage;

public interface ImageService {
    boolean detectCat(BufferedImage image, float confidenceThreshold);
}
