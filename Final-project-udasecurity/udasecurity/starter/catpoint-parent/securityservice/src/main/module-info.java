module com.udacity.catpoint.securityservice {

    requires java.desktop;
    requires com.udacity.catpoint.imageservice;
    requires com.google.gson;
    requires com.miglayout.swing;

    exports com.udacity.catpoint.service;
    exports com.udacity.catpoint.application;
    exports com.udacity.catpoint.data;

    opens com.udacity.catpoint.data to com.google.gson;
}
