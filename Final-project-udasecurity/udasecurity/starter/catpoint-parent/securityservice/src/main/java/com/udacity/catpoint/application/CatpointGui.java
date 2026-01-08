package com.udacity.catpoint.application;

import com.udacity.catpoint.data.PretendDatabaseSecurityRepositoryImpl;
import com.udacity.catpoint.data.SecurityRepository;
import com.udacity.catpoint.service.FakeImageService;
import com.udacity.catpoint.service.SecurityService;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;

public class CatpointGui extends JFrame {

    private SecurityRepository repository = new PretendDatabaseSecurityRepositoryImpl();
    private FakeImageService imageService = new FakeImageService();
    private SecurityService securityService = new SecurityService(repository, imageService);

    private DisplayPanel statusPanel = new DisplayPanel(securityService);
    private ControlPanel controlPanel = new ControlPanel(securityService);
    private SensorPanel sensorsPanel = new SensorPanel(securityService);
    private ImagePanel cameraPanel = new ImagePanel(securityService);

    public CatpointGui() {
        setTitle("Very Secure App");
        setSize(600, 850);
        setLocation(100, 100);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainContainer = new JPanel();
        mainContainer.setLayout(new MigLayout());
        mainContainer.add(statusPanel, "wrap");
        mainContainer.add(cameraPanel, "wrap");
        mainContainer.add(controlPanel, "wrap");
        mainContainer.add(sensorsPanel);

        getContentPane().add(mainContainer);
    }
}
