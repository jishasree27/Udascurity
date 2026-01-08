package com.udacity.catpoint.application;

import com.udacity.catpoint.service.SecurityService;
import com.udacity.catpoint.service.StyleService;
import com.udacity.catpoint.data.AlarmStatus;

import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class ImagePanel extends JPanel implements StatusListener {

    private final SecurityService securityService;
    private final JLabel cameraLabel;
    private final JLabel cameraHeader;
    private BufferedImage currentImage;

    private static final int WIDTH = 300;
    private static final int HEIGHT = 200;

    public ImagePanel(SecurityService securityService) {
        super(new MigLayout());
        this.securityService = securityService;

        // Register this panel as a listener
        securityService.addListener(this);

        cameraHeader = new JLabel("Camera Feed");
        cameraHeader.setFont(StyleService.headerFont());

        cameraLabel = new JLabel();
        cameraLabel.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        cameraLabel.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        cameraLabel.setOpaque(true);
        cameraLabel.setBackground(Color.WHITE);

        JButton refreshBtn = new JButton("Refresh Camera");
        refreshBtn.addActionListener(e -> loadDefaultImage());

        JButton openBtn = new JButton("Open Image...");
        openBtn.addActionListener(e -> openImageFromDisk());

        JButton scanBtn = new JButton("Scan Picture");
        scanBtn.addActionListener(e -> {
            if (currentImage != null) {
                securityService.processImage(currentImage);
            } else {
                JOptionPane.showMessageDialog(this, "No image loaded!", "Warning", JOptionPane.WARNING_MESSAGE);
            }
        });

        add(cameraHeader, "span 3, wrap");
        add(cameraLabel, "span 3, wrap");
        add(refreshBtn, "split 3");
        add(openBtn);
        add(scanBtn);

        loadDefaultImage();
    }

    /** Load default image from resources and scale to fit label */
    private void loadDefaultImage() {
        try {
            // Load image from resources folder
            var imageStream = getClass().getClassLoader().getResourceAsStream("sample-cat.jpg");
            if (imageStream != null) {
                currentImage = javax.imageio.ImageIO.read(imageStream);
            } else {
                currentImage = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
                System.err.println("sample-cat.jpg not found in resources. Using blank image.");
            }

            // Scale image to fit label
            int labelWidth = cameraLabel.getWidth() > 0 ? cameraLabel.getWidth() : WIDTH;
            int labelHeight = cameraLabel.getHeight() > 0 ? cameraLabel.getHeight() : HEIGHT;
            Image scaledImage = currentImage.getScaledInstance(labelWidth, labelHeight, Image.SCALE_SMOOTH);
            cameraLabel.setIcon(new ImageIcon(scaledImage));

        } catch (Exception e) {
            e.printStackTrace();
            currentImage = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
            cameraLabel.setIcon(new ImageIcon(currentImage));
        }
    }

    /** Open an image from disk and scale it to fit the camera label */
    private void openImageFromDisk() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                currentImage = javax.imageio.ImageIO.read(chooser.getSelectedFile());

                // Scale the image to fit cameraLabel
                int labelWidth = cameraLabel.getWidth() > 0 ? cameraLabel.getWidth() : WIDTH;
                int labelHeight = cameraLabel.getHeight() > 0 ? cameraLabel.getHeight() : HEIGHT;
                Image scaledImage = currentImage.getScaledInstance(labelWidth, labelHeight, Image.SCALE_SMOOTH);
                cameraLabel.setIcon(new ImageIcon(scaledImage));

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to open image: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /* -------------------- StatusListener Methods -------------------- */
    @Override
    public void notify(AlarmStatus status) {
        // You can update GUI based on alarm status if needed
        System.out.println("Alarm status changed: " + status);
    }

    @Override
    public void catDetected(boolean catDetected) {
        // Example: change border color if cat detected
        cameraLabel.setBorder(BorderFactory.createLineBorder(catDetected ? Color.RED : Color.DARK_GRAY, 2));
    }

    @Override
    public void sensorStatusChanged() {
        // Optionally update something when a sensor changes
    }
}
